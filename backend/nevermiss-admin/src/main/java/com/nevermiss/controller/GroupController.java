package com.nevermiss.controller;

import com.nevermiss.object.Group;
import com.nevermiss.object.Message;
import com.nevermiss.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
public class GroupController {
    private  SimpMessagingTemplate simpMessagingTemplate;
    private Map<String, Group> groups = new HashMap<>(); // 存储群组信息
    @Autowired
    public GroupController(SimpMessagingTemplate simpMessagingTemplate) {
        this.simpMessagingTemplate = simpMessagingTemplate;
        //暂时只有一个群组，存到缓存中，也就是groups的变量中，后续有需求会存储到数据库中
        List<String> users = new ArrayList<>();
        users.add("系统");
        Group group = new Group("1", "NeverMiss项目组群","https://cdn-icons-png.flaticon.com/512/295/295128.png", users, 0, null);
        groups.put("1", group);
    }


    @PostMapping("/group/{roomId}/join")
    public Result joinGroup(
            @PathVariable("roomId") String roomId,
            @RequestBody Map<String, String> request){
        //是否有该群聊
        if (groups.containsKey(roomId)){
            Group group = groups.get(roomId);
            String username = request.get("username"); //获取用户名
            group.getUser().add(username); //添加用户
            Message message = new Message();
            message.set_id(UUID.randomUUID().toString().replaceAll("-", "").substring(0, 16)); //生成随机id
            message.setSenderId("1");//系统id统一都为1
            message.setContent("欢迎" + username + "加入群聊");
            group.setLastMessage(message);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
            message.setTimestamp(ZonedDateTime.now(ZoneId.systemDefault()).format(formatter));
            message.setSystem(true);
            message.setSaved(true);
            message.setDistributed(true);


            //模拟Json数据
            Map<String, Object> broadcast = new HashMap<>();
            broadcast.put("type", "JOIN");
            broadcast.put("username", username);
            broadcast.put("success", true);
            broadcast.put("roomId", roomId);
            broadcast.put("message", message);
            this.simpMessagingTemplate.convertAndSend("/topic/group/" + roomId, broadcast);
            return Result.success(groups.get(roomId)); //后面可能要改
        } else {
            return Result.error("群组不存在");
        }

    }
    @PostMapping("/group/{roomId}/leave")
    public Result leaveGroup( @PathVariable String roomId, @RequestBody Map<String, String> request){
        String username = request.get("username");
        if (groups.containsKey(roomId)){
            Group group = groups.get(roomId);
            List<String> users = group.getUser();
            users.remove(username); //移除用户

            Message message = new Message();
            message.set_id(UUID.randomUUID().toString().replaceAll("-", "").substring(0, 16)); //生成随机id
            message.setSenderId("1");//系统id统一都为1
            message.setContent( username + "退出群聊");
            group.setLastMessage(message);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
            message.setTimestamp(ZonedDateTime.now(ZoneId.systemDefault()).format(formatter));
            message.setSystem(true);
            message.setSaved(true);
            message.setDistributed(true);

            Map<String, Object> broadcast = new HashMap<>();
            broadcast.put("type", "EXIT");
            broadcast.put("username", username);
            broadcast.put("success", true);
            broadcast.put("roomId", roomId);
            broadcast.put("message", message);
            this.simpMessagingTemplate.convertAndSend("/topic/group/" + roomId, broadcast);
            System.out.println(broadcast);
            return Result.success(username + "退出群聊成功");
        }
        return Result.error("群组不存在");
    }
}
