package com.nevermiss.object;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Group {
    private String _id;
    private String name;
    private String avatar;
    private List<String> user;
    private int unreadCount;
    private Message lastMessage;
}
