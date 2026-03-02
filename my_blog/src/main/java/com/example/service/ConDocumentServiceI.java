package com.example.service;

import com.example.common.api.ApiResult;
import com.example.model.dto.PageRequestDTO;
import com.example.model.entity.Document;
import com.example.model.vo.InvitationVO;

public interface ConDocumentServiceI {

    Boolean invite(String inviter,String invitee ,String documentId);

    ApiResult<?> getAllInvitation(String invitee, PageRequestDTO pageRequestDTO);

    Boolean AcceptInvitation(String invitationId);

}
