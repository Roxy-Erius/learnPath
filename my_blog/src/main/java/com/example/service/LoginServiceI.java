package com.example.service;

import com.example.model.dto.UserLoginDTO;
import com.example.model.dto.UserRegisterDTO;
import com.example.model.dto.UserResetPasswordDTO;
import com.example.model.entity.User;
import com.example.model.vo.ForgetPasswordVO;

public interface LoginServiceI {

    User login(UserLoginDTO userLoginDTO);

    User register(UserRegisterDTO userRegisterDTO);

    User resetPassword(UserResetPasswordDTO userResetPasswordDTO);

    String sendVerificationCode(String username,String phone);

    ForgetPasswordVO forgetPassword(String username, String phone, String verificationCode);

}
