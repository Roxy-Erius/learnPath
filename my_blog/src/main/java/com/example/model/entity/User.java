package com.example.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Data
@TableName(value = "user")
public class User {

    @TableId(value = "userid")
    private Integer userId;

    private String username;

    private String password;

    private String phone;
}
