package com.example.controller.Document;

import com.example.common.api.ApiResult;
import com.example.model.dto.DocumentDTO;
import com.example.model.dto.PageRequestDTO;
import com.example.model.entity.Document;
import com.example.model.vo.DocumentVO;
import com.example.model.vo.InvitationVO;
import com.example.service.DocumentServiceI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/document")
public class DocumentController {

    @Autowired
    private DocumentServiceI documentServiceI;

    //创建文档
    @PostMapping("/create/{username}")
    public ApiResult<DocumentVO> create(@PathVariable String username,
                                        @RequestBody DocumentDTO documentDTO){
        try{
            log.info("用户{}正在创建文档", username);
            DocumentVO documentVO = documentServiceI.create(documentDTO, username);
            if(documentVO == null){
                return ApiResult.failed("创建文档失败");
            }
            return ApiResult.success(documentVO);
        } catch (Exception e){
            log.info("创建文档失败"+e.getMessage());
            return ApiResult.failed("创建文档失败"+e.getMessage());
        }
    }

    //更新文档
    @PostMapping("/update/{username}/{documentId}")
    public ApiResult<Object> update(@PathVariable String username,
                                    @PathVariable String documentId,
                                    @RequestBody DocumentDTO documentDTO){
        log.info("用户{}正在更新文档", username);
        Boolean update = documentServiceI.update(documentDTO,username,documentId);
        if(!update){
            return ApiResult.failed("更新文档失败");
        }
        return ApiResult.success("文档更新成功");
    }

    //保存快照
    @PostMapping("/save/snapshot/{documentId}")
    public ApiResult<String> saveSnapshot(@PathVariable String documentId,
                                          @RequestBody byte[] snapshot){
        log.info("用户正在保存快照,文档Id为{}",documentId);
        Boolean result = documentServiceI.saveSnapshot(documentId,snapshot);
        if(!result){
            return ApiResult.failed("保存快照失败");
        }
        return ApiResult.success("保存快照成功");
    }

    //获取单个文档
    @GetMapping("/getOne/{documentId}")
    public ApiResult<Document> getOne(@PathVariable String documentId) {
        log.info("用户正在获取文档,文档Id为{}",documentId);
        Document document = documentServiceI.getone(documentId);
        return ApiResult.success(document);
    }

    //分页当前用户文档
    @GetMapping("/getPage/{username}")
    public ApiResult<?> getPage(@PathVariable String username,
                                PageRequestDTO pageRequestDTO){
        log.info("用户{}正在获取所有文档", username);
        return documentServiceI.getPage(username,pageRequestDTO);
    }

    //删除文档
    @DeleteMapping("/delete/{documentId}")
    public ApiResult<String> delete(@PathVariable String documentId){
        log.info("用户正在删除文档,文档Id为{}",documentId);
        boolean result = documentServiceI.delete(documentId);
        if(!result){
            return ApiResult.failed("删除文档失败");
        } else{
            return ApiResult.success("删除文档成功");
        }
    }

    @GetMapping("/test")
    public String test() {
        return "Hello, World!";
    }
}
