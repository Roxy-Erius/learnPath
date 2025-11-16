package com.example.service;

import com.example.model.dto.UserLoginDTO;
import com.example.model.vo.LoginVO;

public interface AuthServiceI {
    LoginVO login(UserLoginDTO userLoginDTO);
}
