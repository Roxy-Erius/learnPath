package com.example.model.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;


@Data
//提供GetSet等方法
@AllArgsConstructor
//提供全参构造函数
@NoArgsConstructor
//提供无参构造函数
public class UserLoginDTO {

    @NotEmpty(message = "用户名不能为空")
    private String username;

    @NotEmpty(message = "密码不能为空")
    @Length(min = 6 , message = "密码长度至少为六位")
    private String password;
}
