package com.example.model.vo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class InvitationVO {

    String invitationId;

    String documentId;

    String inviter;
}
