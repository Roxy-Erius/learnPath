package com.example.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.api.ApiResult;
import com.example.mapper.InvitationMapper;
import com.example.model.dto.PageRequestDTO;
import com.example.model.entity.Document;
import com.example.model.entity.Invitation;
import com.example.model.vo.InvitationVO;
import com.example.service.ConDocumentServiceI;
import com.example.service.DocumentServiceI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ConDocumentServiceImpl extends ServiceImpl<InvitationMapper, Invitation> implements ConDocumentServiceI {

    @Autowired
    private InvitationMapper invitationMapper;

    public Boolean invite(String inviter, String invitee, String documentId){
        log.info("用户正在邀请用户{}加入文档", invitee);
        Invitation invitation = new Invitation()
                .setInviter(inviter)
                .setDocumentId(documentId)
                .setInvitee(invitee);

        int result = invitationMapper.insert(invitation);

        if(result > 0){
            log.info("用户{}邀请成功", invitee);
            return true;
        }else{
            log.info("用户{}邀请失败", invitee);
            return false;
        }
    }

    public ApiResult<?> getAllInvitation(String invitee, PageRequestDTO pageRequestDTO){

        Page<Invitation> page = new Page<>(pageRequestDTO.getPageNum(),pageRequestDTO.getPageSize());
        IPage<Invitation> pageResult = invitationMapper.selectPage(page,invitee);

        List<InvitationVO> invitationVO = pageResult.getRecords().stream().map(item -> new InvitationVO()
                .setInvitationId(item.getId().toString())
                .setInviter(item.getInviter())
                .setDocumentId(item.getDocumentId())
        ).toList();

        Map<String, Object> result = new HashMap<>();
        result.put("records",invitationVO);
        result.put("total",pageResult.getTotal());
        result.put("pages",pageResult.getPages());
        result.put("current",pageResult.getCurrent());

        log.info("查询结果{}", result);

        return ApiResult.success(result);

    }

    @Transactional
    public Boolean AcceptInvitation(String invitationId){
        try{
            log.info("用户正在接受邀请");

            int id = Integer.parseInt(invitationId);
            int result = invitationMapper.deleteById(id);

            if(result > 0){
                log.info("用户接受邀请成功");
                return true;
            } else{
                log.info("用户接受邀请失败");
                return false;
            }
        } catch (Exception e){
            log.info("用户接受邀请失败"+e.getMessage());
            return false;
        }
    }

}
