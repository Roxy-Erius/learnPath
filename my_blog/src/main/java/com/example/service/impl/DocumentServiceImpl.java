package com.example.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.api.ApiResult;
import com.example.mapper.DocumentMapper;
import com.example.mapper.InvitationMapper;
import com.example.model.dto.DocumentDTO;
import com.example.model.dto.PageRequestDTO;
import com.example.model.entity.Document;
import com.example.model.entity.Invitation;
import com.example.model.vo.DocumentVO;
import com.example.model.vo.InvitationVO;
import com.example.service.DocumentServiceI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class DocumentServiceImpl extends ServiceImpl<DocumentMapper, Document> implements DocumentServiceI {

    @Autowired
    private DocumentMapper documentMapper;

    public DocumentVO create(DocumentDTO documentDTO,String username){
        Document document = new Document()
                .setTitle(documentDTO.getTitle())
                .setContent(documentDTO.getContent())
                .setCreator(username)
                .setCreatedTime(LocalDateTime.now())
                .setUpdatedTime(LocalDateTime.now());

        int result=documentMapper.insert(document);

        if(result>0){
            int id = documentMapper.selectMaxId();
            document.setId(id);
            log.info("创建文档成功，文档id为{}", document.getId());
        }else{
            throw new RuntimeException("创建文档失败");
        }

        String id = document.getId().toString();
        DocumentVO documentVO = new DocumentVO()
                .setId(id)
                .setTitle(document.getTitle())
                .setContent(document.getContent())
                .setCreator(document.getCreator())
                .setCreatedTime(document.getCreatedTime().toString())
                .setUpdatedTime(document.getUpdatedTime().toString());

        return documentVO;
    }

    public Boolean update(DocumentDTO documentDTO,String username,String documentId){

        Integer id = Integer.parseInt(documentId);

        Document document = documentMapper.selectById(id);
        if(document == null){
            log.info("文件不存在");
            return false;
        }
        document.setTitle(documentDTO.getTitle())
                .setContent(documentDTO.getContent())
                .setUpdatedTime(LocalDateTime.now());

        return documentMapper.updateById(document) > 0;
    }

    public Boolean saveSnapshot(String documentId, byte[] snapshot){
        if(snapshot == null ||  snapshot.length == 0){
            log.info("快照为空");
            return false;
        }

        Document document = documentMapper.selectById(Integer.parseInt(documentId));

        if(document == null){
            log.info("文件不存在");
            return false;
        }
        document.setSnapshot(snapshot);
        return documentMapper.updateById(document) > 0;
    }

    public Document getone(String documentId){
        Integer id = Integer.parseInt(documentId);
        Document document =documentMapper.selectById(id);
        log.info("成功获取文档，文档id为{}",document.getId());
        return document;
    }

    public ApiResult<?> getPage(String username, PageRequestDTO pageRequestDTO){

        Page<Document> page = new Page<>(pageRequestDTO.getPageNum(),pageRequestDTO.getPageSize());
        IPage<Document> pageResult = documentMapper.selectPage(page,pageRequestDTO.getKeyword(), username);

        List<DocumentVO> documentVO = pageResult.getRecords().stream().map(item -> new DocumentVO()
                .setId(item.getId().toString())
                .setTitle(item.getTitle())
                .setContent(item.getContent())
                .setCreator(item.getCreator())
                .setCreatedTime(item.getCreatedTime().toString())
                .setUpdatedTime(item.getUpdatedTime().toString())
        ).toList();

        Map<String, Object> result = new HashMap<>();
        result.put("records",documentVO);
        result.put("total",pageResult.getTotal());
        result.put("pages",pageResult.getPages());
        result.put("current",pageResult.getCurrent());

        log.info("查询结果{}", result);

        return ApiResult.success(result);
    }

    public Boolean delete(String documentId){
        Integer id = Integer.parseInt(documentId);
        return documentMapper.deleteById(id) > 0;
    }

}
