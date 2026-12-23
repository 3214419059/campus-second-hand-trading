package com.campus.secondhand.service.impl;

import com.campus.secondhand.dto.IdleItemQueryDTO;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.mapper.IdleItemMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.service.IdleItemService;
import com.campus.secondhand.util.DeepSeekImageClassifier;
import com.campus.secondhand.util.RedisCacheService;
import com.campus.secondhand.vo.PageVo;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class IdleItemServiceImpl implements IdleItemService {

    private static final TypeReference<PageVo<IdleItem>> IDLE_PAGE_TYPE = new TypeReference<>() {};
    private static final TypeReference<List<Map<String, Object>>> CATEGORY_STATS_TYPE = new TypeReference<>() {};

    @Resource
    private IdleItemMapper idleItemMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private RedisCacheService redisCacheService;

    @Override
    public boolean addIdleItem(IdleItem idleItemModel) {
        boolean ok = idleItemMapper.insert(idleItemModel) == 1;
        if (ok) {
            redisCacheService.bumpIdleListVersion();
            redisCacheService.evictUserProfile(idleItemModel.getUserId());
            redisCacheService.evictStatsCategory();
        }
        return ok;
    }

    @Override
    public IdleItem getIdleItem(Long id) {
        if (id == null) {
            return null;
        }
        return redisCacheService.getOrLoad(
                redisCacheService.idleDetailKey(id),
                IdleItem.class,
                600,
                900,
                () -> {
                    IdleItem idleItemModel = idleItemMapper.selectByPrimaryKey(id);
                    if (idleItemModel != null) {
                        User owner = userMapper.selectByPrimaryKey(idleItemModel.getUserId());
                        if (owner != null) {
                            owner.setUserPassword(null);
                        }
                        idleItemModel.setUser(owner);
                    }
                    return idleItemModel;
                }
        );
    }

    @Override
    public List<IdleItem> getAllIdelItem(Long userId) {
        return idleItemMapper.getAllIdleItem(userId);
    }

    @Override
    public PageVo<IdleItem> findIdleItem(String findValue, int page, int nums) {
        String sig = "find|" + Objects.toString(findValue, "") + "|" + page + "|" + nums;
        return redisCacheService.getOrLoad(
                redisCacheService.idleListKey(sig),
                IDLE_PAGE_TYPE,
                180,
                300,
                () -> {
                    List<IdleItem> list = idleItemMapper.findIdleItem(findValue, (page - 1) * nums, nums);
                    attachUsers(list);
                    int count = idleItemMapper.countIdleItem(findValue);
                    return new PageVo<>(list, count);
                }
        );
    }

    @Override
    public PageVo<IdleItem> searchIdleItems(IdleItemQueryDTO queryDTO) {
        int page = queryDTO.getSafePage();
        int nums = queryDTO.getSafeNums();
        String findValue = queryDTO.getFindValue() != null ? queryDTO.getFindValue().trim() : null;
        String sig = String.join("|",
                "search",
                Objects.toString(findValue, ""),
                Objects.toString(queryDTO.getIdleLabel(), ""),
                Objects.toString(queryDTO.getMinPrice(), ""),
                Objects.toString(queryDTO.getMaxPrice(), ""),
                Objects.toString(queryDTO.getItemCondition(), ""),
                Objects.toString(queryDTO.getDays(), ""),
                Objects.toString(queryDTO.getExcludeUserId(), ""),
                Objects.toString(queryDTO.getSortBy(), ""),
                String.valueOf(page),
                String.valueOf(nums)
        );
        return redisCacheService.getOrLoad(
                redisCacheService.idleListKey(sig),
                IDLE_PAGE_TYPE,
                180,
                300,
                () -> {
                    Date startTime = null;
                    if (queryDTO.getDays() != null && queryDTO.getDays() > 0) {
                        Calendar cal = Calendar.getInstance();
                        cal.add(Calendar.DAY_OF_MONTH, -queryDTO.getDays());
                        startTime = cal.getTime();
                    }
                    List<IdleItem> list = idleItemMapper.searchIdleItems(
                            findValue,
                            queryDTO.getIdleLabel(),
                            queryDTO.getMinPrice(),
                            queryDTO.getMaxPrice(),
                            queryDTO.getItemCondition(),
                            startTime,
                            queryDTO.getExcludeUserId(),
                            queryDTO.getSortBy(),
                            (page - 1) * nums,
                            nums
                    );
                    attachUsers(list);
                    int count = idleItemMapper.countSearchIdleItems(
                            findValue,
                            queryDTO.getIdleLabel(),
                            queryDTO.getMinPrice(),
                            queryDTO.getMaxPrice(),
                            queryDTO.getItemCondition(),
                            startTime,
                            queryDTO.getExcludeUserId()
                    );
                    return new PageVo<>(list, count);
                }
        );
    }

    @Override
    public PageVo<IdleItem> findIdleItemByLable(int idleLabel, int page, int nums) {
        String sig = "label|" + idleLabel + "|" + page + "|" + nums;
        return redisCacheService.getOrLoad(
                redisCacheService.idleListKey(sig),
                IDLE_PAGE_TYPE,
                180,
                300,
                () -> {
                    List<IdleItem> list = idleItemMapper.findIdleItemByLable(idleLabel, (page - 1) * nums, nums);
                    attachUsers(list);
                    int count = idleItemMapper.countIdleItemByLable(idleLabel);
                    return new PageVo<>(list, count);
                }
        );
    }

    @Override
    public boolean updateIdleItem(IdleItem idleItemModel) {
        Long ownerId = idleItemModel.getUserId();
        if (ownerId == null && idleItemModel.getId() != null) {
            IdleItem existing = idleItemMapper.selectByPrimaryKey(idleItemModel.getId());
            if (existing != null) {
                ownerId = existing.getUserId();
            }
        }
        boolean ok = idleItemMapper.updateByPrimaryKeySelective(idleItemModel) == 1;
        if (ok) {
            redisCacheService.evictIdleDetail(idleItemModel.getId());
            redisCacheService.bumpIdleListVersion();
            redisCacheService.evictUserProfile(ownerId);
            redisCacheService.evictStatsCategory();
        }
        return ok;
    }

    @Override
    public PageVo<IdleItem> adminGetIdleList(int status, int page, int nums) {
        List<IdleItem> list = idleItemMapper.getIdleItemByStatus(status, (page - 1) * nums, nums);
        attachUsers(list);
        int count = idleItemMapper.countIdleItemByStatus(status);
        return new PageVo<>(list, count);
    }

    @Override
    public PageVo<IdleItem> findIdleItem1(String findValue, int status, int page, int nums) {
        List<IdleItem> list = idleItemMapper.findIdleItem1(findValue, status, (page - 1) * nums, nums);
        attachUsers(list);
        int count = idleItemMapper.countIdleItemByStatus(status);
        return new PageVo<>(list, count);
    }

    @Override
    public List<Map<String, Object>> getCategoryStatistics() {
        return redisCacheService.getOrLoad(
                RedisCacheService.KEY_STATS_CATEGORY,
                CATEGORY_STATS_TYPE,
                600,
                900,
                () -> {
                    List<Map<String, Object>> rawData = idleItemMapper.countItemsByCategory();
                    List<Map<String, Object>> result = new ArrayList<>();
                    for (Map<String, Object> item : rawData) {
                        Number catNum = (Number) item.get("category");
                        int categoryId = catNum != null ? catNum.intValue() : 0;
                        item.put("categoryName", DeepSeekImageClassifier.CAMPUS_CATEGORIES.getOrDefault(categoryId, "其他"));
                        result.add(item);
                    }
                    return result;
                }
        );
    }

    private void attachUsers(List<IdleItem> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> idSet = new LinkedHashSet<>();
        for (IdleItem i : list) {
            if (i.getUserId() != null) {
                idSet.add(i.getUserId());
            }
        }
        if (idSet.isEmpty()) {
            return;
        }
        List<User> userList = userMapper.findUserByList(new ArrayList<>(idSet));
        Map<Long, User> map = new HashMap<>();
        for (User user : userList) {
            user.setUserPassword(null);
            map.put(user.getId(), user);
        }
        for (IdleItem i : list) {
            i.setUser(map.get(i.getUserId()));
        }
    }
}
