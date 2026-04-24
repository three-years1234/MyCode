package com.example.easyweibo.web.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("`like`")
public class Like {
    private Long id;
    private Long userId;
    private Long targetId;
    private String targetType;
    private Boolean isLike;
    private Date createTime;
}
