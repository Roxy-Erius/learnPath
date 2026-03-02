package com.example.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class Invitation {

    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;

    private String inviter;

    private String invitee;

    private String documentId;
}
