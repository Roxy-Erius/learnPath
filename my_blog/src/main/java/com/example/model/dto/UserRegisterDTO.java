package com.example.model.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRegisterDTO {

    @NotEmpty(message = "用户名不能为空")
    private String username;

    @NotEmpty(message = "密码不能为空")
    @Length(min = 6 , message = "密码长度至少为六位")
    private String password;

    @NotEmpty(message = "权限不能为空")
    private Integer permission;

    @NotEmpty(message = "手机号不能为空")
    @Length(min = 11 , message = "手机号长度至少为11位")
    private String phone;
}
