package com.example.service;

import com.example.common.api.ApiResult;
import com.example.model.dto.DocumentDTO;
import com.example.model.dto.PageRequestDTO;
import com.example.model.entity.Document;
import com.example.model.vo.DocumentVO;
import com.example.model.vo.InvitationVO;

import java.util.Map;

public interface DocumentServiceI {

    DocumentVO create(DocumentDTO documentDTO, String username);

    Boolean update(DocumentDTO documentDTO,String username,String documentId);

    Boolean saveSnapshot(String documentId, byte[] snapshot);

    Document getone(String documentId);

    ApiResult<?> getPage(String username, PageRequestDTO pageRequestDTO);

    Boolean delete(String documentId);

}
