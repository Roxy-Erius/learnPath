package com.example.service;

import com.example.model.dto.UserLoginDTO;
import com.example.model.entity.User;

public interface LoginServiceI {

    User login(UserLoginDTO userLoginDTO);

}
