package com.example.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 文件元数据
 */
@Data
@Accessors(chain = true)
public class FileMetaVO {
    /**
     * 文件唯一标识
     */
    private Integer id;
    /**
     * 文件名
     */
    private String fileName;
    /**
     * 文件大小lo
     */
    private String fileSize;
    /**
     * 文件最后更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime uploadTime;
}
