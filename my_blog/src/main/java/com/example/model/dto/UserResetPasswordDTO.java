package com.example.model.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResetPasswordDTO {
    private String username;

    @NotEmpty(message = "旧密码不能为空")
    private String oldpassword;

    @NotEmpty(message = "新密码不能为空")
    private String newpassword;
}
