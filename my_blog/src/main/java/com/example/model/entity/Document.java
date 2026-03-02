package com.example.model.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.boot.autoconfigure.web.ConditionalOnEnabledResourceChain;

import java.time.LocalDateTime;

@Data
@TableName(value = "document")
@Accessors(chain = true)
public class Document {

    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;

    private String title;

    private byte[] snapshot;

    private String content;

    private String creator;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;

}