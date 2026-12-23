package com.campus.secondhand.service.impl;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.dto.WantedItemCreateDTO;
import com.campus.secondhand.dto.WantedItemQueryDTO;
import com.campus.secondhand.dto.WantedItemUpdateDTO;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.entity.WantedItem;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.mapper.WantedItemMapper;
import com.campus.secondhand.service.UserService;
import com.campus.secondhand.service.WantedItemService;
import com.campus.secondhand.util.RedisCacheService;
import com.campus.secondhand.util.SensitiveWordFilter;
import com.campus.secondhand.vo.PageVo;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
public class WantedItemServiceImpl implements WantedItemService {

    private static final TypeReference<PageVo<WantedItem>> WANTED_PAGE_TYPE = new TypeReference<>() {};

    @Resource
    private WantedItemMapper wantedItemMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserService userService;

    @Resource
    private SensitiveWordFilter sensitiveWordFilter;

    @Resource
    private RedisCacheService redisCacheService;

    @Override
    public WantedItem createWantedItem(Long userId, WantedItemCreateDTO dto) {
        userService.assertCampusVerified(userId);
        checkSensitive(dto.getTitle(), dto.getDescription());

        Date now = new Date();
        WantedItem item = new WantedItem();
        item.setUserId(userId);
        item.setTitle(dto.getTitle().trim());
        item.setDescription(dto.getDescription().trim());
        item.setCategoryLabel(dto.getCategoryLabel());
        item.setMaxPrice(dto.getMaxPrice());
        item.setItemCondition(StringUtils.hasText(dto.getItemCondition()) ? dto.getItemCondition().trim() : "9成新");
        item.setTradePlace(dto.getTradePlace().trim());
        item.setStatus(WantedItem.STATUS_OPEN);
        item.setCreateTime(now);
        item.setUpdateTime(now);

        wantedItemMapper.insert(item);
        redisCacheService.bumpWantedListVersion();
        attachUsers(List.of(item));
        return item;
    }

    @Override
    public PageVo<WantedItem> searchWantedItems(WantedItemQueryDTO queryDTO) {
        int page = queryDTO.getSafePage();
        int nums = queryDTO.getSafeNums();
        String kw = queryDTO.getKeyword() != null ? queryDTO.getKeyword().trim() : null;
        String sig = String.join("|",
                Objects.toString(kw, ""),
                Objects.toString(queryDTO.getCategoryLabel(), ""),
                Objects.toString(queryDTO.getStatus(), ""),
                String.valueOf(page),
                String.valueOf(nums)
        );
        return redisCacheService.getOrLoad(
                redisCacheService.wantedListKey(sig),
                WANTED_PAGE_TYPE,
                180,
                300,
                () -> {
                    List<WantedItem> list = wantedItemMapper.searchWantedItems(
                            kw, queryDTO.getCategoryLabel(), queryDTO.getStatus(), (page - 1) * nums, nums);
                    attachUsers(list);
                    int count = wantedItemMapper.countSearchWantedItems(
                            kw, queryDTO.getCategoryLabel(), queryDTO.getStatus());
                    return new PageVo<>(list, count);
                }
        );
    }

    @Override
    public List<WantedItem> getMyWantedItems(Long userId) {
        List<WantedItem> list = wantedItemMapper.selectByUserId(userId);
        attachUsers(list);
        return list;
    }

    @Override
    public WantedItem updateWantedItem(Long userId, WantedItemUpdateDTO dto) {
        WantedItem existing = wantedItemMapper.selectByPrimaryKey(dto.getId());
        if (existing == null || Objects.equals(existing.getStatus(), WantedItem.STATUS_DELETED)) {
            throw new BusinessException(ErrorMsg.WANTED_ERROR, "求购信息不存在");
        }
        if (!existing.getUserId().equals(userId)) {
            throw new BusinessException(ErrorMsg.FORBIDDEN, "无权修改他人的求购信息");
        }

        String title = StringUtils.hasText(dto.getTitle()) ? dto.getTitle().trim() : existing.getTitle();
        String desc = StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : existing.getDescription();
        checkSensitive(title, desc);

        WantedItem update = new WantedItem();
        update.setId(dto.getId());
        if (StringUtils.hasText(dto.getTitle())) update.setTitle(dto.getTitle().trim());
        if (StringUtils.hasText(dto.getDescription())) update.setDescription(dto.getDescription().trim());
        if (dto.getCategoryLabel() != null) update.setCategoryLabel(dto.getCategoryLabel());
        if (dto.getMaxPrice() != null) update.setMaxPrice(dto.getMaxPrice());
        if (StringUtils.hasText(dto.getItemCondition())) update.setItemCondition(dto.getItemCondition().trim());
        if (StringUtils.hasText(dto.getTradePlace())) update.setTradePlace(dto.getTradePlace().trim());
        if (dto.getStatus() != null) {
            byte s = dto.getStatus();
            if (s != 0 && s != 1 && s != 2) {
                throw new BusinessException(ErrorMsg.PARAM_ERROR, "非法的求购状态");
            }
            update.setStatus(s);
        }
        update.setUpdateTime(new Date());
        wantedItemMapper.updateByPrimaryKeySelective(update);
        redisCacheService.bumpWantedListVersion();

        WantedItem refreshed = wantedItemMapper.selectByPrimaryKey(dto.getId());
        if (refreshed != null) {
            attachUsers(List.of(refreshed));
        }
        return refreshed;
    }

    @Override
    public boolean deleteWantedItem(Long userId, Long id) {
        WantedItem existing = wantedItemMapper.selectByPrimaryKey(id);
        if (existing == null) {
            throw new BusinessException(ErrorMsg.WANTED_ERROR, "求购信息不存在");
        }
        if (!existing.getUserId().equals(userId)) {
            throw new BusinessException(ErrorMsg.FORBIDDEN, "无权删除他人的求购信息");
        }
        WantedItem update = new WantedItem();
        update.setId(id);
        update.setStatus(WantedItem.STATUS_DELETED);
        update.setUpdateTime(new Date());
        boolean ok = wantedItemMapper.updateByPrimaryKeySelective(update) == 1;
        if (ok) {
            redisCacheService.bumpWantedListVersion();
        }
        return ok;
    }

    private void checkSensitive(String title, String desc) {
        String combined = (title == null ? "" : title) + " " + (desc == null ? "" : desc);
        List<String> hits = sensitiveWordFilter.findSensitiveWords(combined);
        if (!hits.isEmpty()) {
            throw new BusinessException(ErrorMsg.SENSITIVE_WORD_HIT,
                    "求购内容包含违规敏感词：" + String.join("、", hits) + "，请修改后再发布");
        }
    }

    private void attachUsers(List<WantedItem> list) {
        if (list == null || list.isEmpty()) return;
        Set<Long> uids = new LinkedHashSet<>();
        for (WantedItem w : list) {
            if (w.getUserId() != null) uids.add(w.getUserId());
        }
        if (uids.isEmpty()) return;
        Map<Long, User> userMap = new HashMap<>();
        for (User u : userMapper.findUserByList(new ArrayList<>(uids))) {
            User pub = new User();
            pub.setId(u.getId());
            pub.setNickname(u.getNickname());
            pub.setAvatar(u.getAvatar());
            pub.setCollege(u.getCollege());
            pub.setAuthStatus(u.getAuthStatus());
            pub.setCreditScore(u.getCreditScore());
            userMap.put(u.getId(), pub);
        }
        for (WantedItem w : list) {
            w.setUser(userMap.get(w.getUserId()));
        }
    }
}
