package com.example.model.vo;

import lombok.Data;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
public class PageVO<T> {
    private Integer pageNum;

    private Integer pageSize;

    private Long total;

    private Integer totalPages;

    private List<T> records;

    public static <T> PageVO<T> build(List<T> records,long total,Integer pageNum,Integer pageSize){
        PageVO<T> pageVO = new PageVO<>();
        pageVO.setPageNum(pageNum);
        pageVO.setPageSize(pageSize);
        pageVO.setTotal(total);
        pageVO.setTotalPages((int) Math.ceil((double) total / pageSize));
        pageVO.setRecords(records);
        return pageVO;
    }
}
