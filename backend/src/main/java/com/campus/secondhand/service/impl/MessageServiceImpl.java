package com.campus.secondhand.service.impl;

import com.campus.secondhand.mapper.IdleItemMapper;
import com.campus.secondhand.mapper.MessageMapper;
import com.campus.secondhand.mapper.UserMapper;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.entity.Message;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.service.MessageService;
import com.campus.secondhand.util.RedisCacheService;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MessageServiceImpl implements MessageService {

    private static final TypeReference<List<Message>> MESSAGE_LIST_TYPE = new TypeReference<>() {};

    @Resource
    private MessageMapper messageMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private IdleItemMapper idleItemMapper;

    @Resource
    private RedisCacheService redisCacheService;

    /**
     * 增加一条留言
     * @param messageModel
     * @return
     */
    public boolean addMessage(Message messageModel){
        boolean ok = messageMapper.insert(messageModel)==1;
        if (ok && messageModel.getIdleId() != null) {
            redisCacheService.evictIdleMessages(messageModel.getIdleId());
        }
        return ok;
    }

    /**
     * 删除一条留言，未做用户身份验证
     * @param id
     * @return
     */
    public boolean deleteMessage(Long id){
        Message existing = messageMapper.selectByPrimaryKey(id);
        boolean ok = messageMapper.deleteByPrimaryKey(id)==1;
        if (ok && existing != null && existing.getIdleId() != null) {
            redisCacheService.evictIdleMessages(existing.getIdleId());
        }
        return ok;
    }

    /**
     * 获取一条留言
     * @param id
     * @return
     */
    public Message getMessage(Long id){
        return messageMapper.selectByPrimaryKey(id);
    }

    /**
     * 获取一个用户收到的所有留言，未做分页查询
     * 同时查询出用户的信息和闲置的信息
     * userId建索引
     * @param userId
     * @return
     */
    public List<Message> getAllMyMessage(Long userId){
        List<Message> list=messageMapper.getMyMessage(userId);
        if(list.size()>0){
            List<Long> idList=new ArrayList<>();
            for(Message i:list){
                idList.add(i.getUserId());
            }
            List<User> userList=userMapper.findUserByList(idList);
            Map<Long,User> map=new HashMap<>();
            for(User user:userList){
                map.put(user.getId(),user);
            }
            for(Message i:list){
                i.setFromU(map.get(i.getUserId()));
            }

            List<Long> idleIdList=new ArrayList<>();
            for(Message i:list){
                idleIdList.add(i.getIdleId());
            }
            List<IdleItem> idleList=idleItemMapper.findIdleByList(idleIdList);
            Map<Long,IdleItem> idleMap=new HashMap<>();
            for(IdleItem idle:idleList){
                idleMap.put(idle.getId(),idle);
            }
            for(Message i:list){
                i.setIdle(idleMap.get(i.getIdleId()));
            }
        }
        return list;
    }

    /**
     * 查询一个闲置下的所有留言，未做分页
     * 同时查出发送者和接收者的信息
     * idleId建索引
     * @param idleId
     * @return
     */
    public List<Message> getAllIdleMessage(Long idleId){
        if (idleId == null) {
            return new ArrayList<>();
        }
        return redisCacheService.getOrLoad(
                redisCacheService.idleMessageKey(idleId),
                MESSAGE_LIST_TYPE,
                300,
                480,
                () -> loadIdleMessagesFromDb(idleId)
        );
    }

    private List<Message> loadIdleMessagesFromDb(Long idleId){
        List<Message> list=messageMapper.getIdleMessage(idleId);
        if(list.size()>0){
            List<Long> idList=new ArrayList<>();
            for(Message i:list){
                idList.add(i.getUserId());
            }
            List<User> userList=userMapper.findUserByList(idList);
            Map<Long,User> map=new HashMap<>();
            for(User user:userList){
                map.put(user.getId(),user);
            }
            for(Message i:list){
                i.setFromU(map.get(i.getUserId()));
            }
            Map<Long,Message> mesMap=new HashMap<>();
            for(Message i:list){
                mesMap.put(i.getId(),i);
            }
            for(Message i:list){
                Message toM=new Message();
                User toU=new User();
                if(i.getToMessage()!=null){
                    toM.setContent(mesMap.get(i.getToMessage()).getContent());
                    toU.setNickname(map.get(i.getToUser()).getNickname());
                }
                i.setToM(toM);
                i.setToU(toU);
            }
        }
        return list;
    }
}
