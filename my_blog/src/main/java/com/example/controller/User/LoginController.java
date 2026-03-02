package com.example.controller.User;

import com.example.common.api.ApiResult;
import com.example.model.dto.UserLoginDTO;
import com.example.model.dto.UserRegisterDTO;
import com.example.model.dto.UserResetPasswordDTO;
import com.example.model.entity.User;
import com.example.model.vo.ForgetPasswordVO;
import com.example.model.vo.LoginVO;
import com.example.service.AuthServiceI;
import com.example.service.LoginServiceI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@Slf4j
@RestController
@RequestMapping("/user")
public class LoginController {

    @Autowired
    private AuthServiceI authService;

    @Autowired
    private LoginServiceI loginService;

    @PostMapping("/login")
    public ApiResult<LoginVO> login(@RequestBody UserLoginDTO userLoginDTO) {
        log.info("用户登录，name：{}",userLoginDTO.getUsername());
        try{
            LoginVO loginVO = authService.login(userLoginDTO);
            if(loginVO == null){
                return ApiResult.failed("用户名或密码错误");
            }
            return ApiResult.success(loginVO);
        } catch (RuntimeException e){
            String message = e.getMessage();
            if(message!=null && message.contains("分布式锁")){
                log.info("用户{}并发登录被拒绝",userLoginDTO.getUsername(),message);
                return ApiResult.failed("登陆操作正在运行中，请稍后再试");
            } else {
                log.error("用户{}登录失败，错误信息{}",userLoginDTO.getUsername(),message);
                return ApiResult.failed(message!=null?message:"登陆失败");
            }
        } catch (Exception e){
            log.error("用户{}登录失败，错误信息{}",userLoginDTO.getUsername(),e.getMessage());
            return ApiResult.failed("登陆失败");
        }
    }

    @PostMapping("/register")
    public ApiResult<Object> register(@RequestBody UserRegisterDTO userRegisterDTO){
        log.info("用户注册, name:{}",userRegisterDTO.getUsername());

        User user = loginService.register(userRegisterDTO);
        if(user == null){
            return ApiResult.failed("用户名已存在");
        }

        HashMap<String,Object> map = new HashMap<>();
        map.put("user",user);

        return ApiResult.success(map);
    }

    //重置密码
    @PostMapping("/resetPassword")
    public ApiResult<Object> resetPassword(@RequestBody UserResetPasswordDTO userResetPasswordDTO){
        log.info("重置密码, name:{}",userResetPasswordDTO.getUsername());

        User user = loginService.resetPassword(userResetPasswordDTO);
        if(user == null){
            return ApiResult.failed("旧密码错误");
        }

        HashMap<String,Object> map = new HashMap<>();
        map.put("user",user);

        return ApiResult.success(map);
    }

    //根据用户名和手机号发送验证码
    @PostMapping("/sendVerificationCode")
    public ApiResult<Object> sendVerificationCode(@RequestParam String username,
                                                  @RequestParam String phone){
        log.info("发送验证码, name:{}",username);

        String verificationCode = loginService.sendVerificationCode(username,phone);

        if(verificationCode == null){
            return ApiResult.failed("手机号错误");
        }

        return ApiResult.success("验证码已发送",verificationCode);
    }

    //找回密码
    @PostMapping("/forgetPassword")
    public ApiResult<Object> forgetPassword(@RequestParam String username,
                                            @RequestParam String phone,
                                            @RequestParam String verificationCode){

        log.info("找回密码, name:{}",username);

        ForgetPasswordVO user = loginService.forgetPassword(username,phone,verificationCode);

        if(user == null){
            return ApiResult.failed("验证码错误");
        }

        return ApiResult.success(user);
    }

}
