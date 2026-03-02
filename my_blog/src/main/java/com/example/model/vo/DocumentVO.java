package com.example.model.vo;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class DocumentVO {

    public String id;

    public String title;

    public String content;

    public String creator;

    public String createdTime;

    public String updatedTime;
}
