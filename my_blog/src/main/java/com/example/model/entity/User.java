package com.example.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

@Slf4j
@Data
@TableName(value = "user")
@Builder
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "userid")
    private Integer userId;

    private String username;

    private String password;

    /**
     * 0-管理员
     * 1-编辑者
     * 2-查看者
     */
    private Integer permission;

    private String phone;
}
