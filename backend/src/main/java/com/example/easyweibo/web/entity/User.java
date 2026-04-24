package com.example.easyweibo.web.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`user`")
public class User {
    private Long id;
    private String username;
    private String nickname;
    private String password;
    private String avatar;
    private String phone;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
