package com.example.controller.User;

import com.example.common.api.ApiResult;
import com.example.model.dto.UserLoginDTO;
import com.example.model.vo.LoginVO;
import com.example.service.AuthServiceI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class LoginController {

    @Autowired
    private AuthServiceI authService;

    @PostMapping("/login")
    public ApiResult<LoginVO> login(@RequestBody UserLoginDTO userLoginDTO) {
        log.info("用户登录，name：{}",userLoginDTO.getUsername());
        return (authService.login(userLoginDTO)) != null ? ApiResult.success(authService.login(userLoginDTO)) : ApiResult.failed();
    }

}
