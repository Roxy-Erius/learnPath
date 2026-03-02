package com.example.controller.Document;


import com.example.common.api.ApiResult;
import com.example.model.dto.PageRequestDTO;
import com.example.model.entity.Document;
import com.example.service.ConDocumentServiceI;
import com.example.service.impl.ConDocumentServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/conDocument")
public class ConDocumentController {

    @Autowired
    private ConDocumentServiceI conDocumentServiceI;

    @PostMapping("/invite/{inviter}/{invitee}/{documentId}")
    public ApiResult<Object> invite(@PathVariable String inviter,
                                    @PathVariable String invitee,
                                    @PathVariable String documentId){
        log.info("用户{}正在邀请用户{}加入文档", inviter, invitee);
        Boolean result = conDocumentServiceI.invite(inviter, invitee, documentId);
        if(!result){
            return ApiResult.failed("邀请失败");
        }
        return ApiResult.success("邀请成功");
    }

    @GetMapping("/getAllInvitation/{username}")
    public ApiResult<?> getAllInvitation(@PathVariable String username,
                                         PageRequestDTO pageRequestDTO){
        log.info("用户{}正在获取所有邀请", username);
        return conDocumentServiceI.getAllInvitation(username, pageRequestDTO);
    }

    @GetMapping("/acceptInvitation/{invitationId}")
    public ApiResult<Object> acceptInvitation(@PathVariable String invitationId){
        log.info("用户正在接受邀请");
        Boolean result = conDocumentServiceI.AcceptInvitation(invitationId);

        if(!result){
            return ApiResult.failed("接受邀请失败");
        }else{
            return ApiResult.success("接受邀请成功");
        }
    }
}
