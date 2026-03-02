package com.example.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.api.ApiResult;
import com.example.mapper.UserMapper;
import com.example.model.constant.RedisConstant;
import com.example.model.dto.UserLoginDTO;
import com.example.model.dto.UserRegisterDTO;
import com.example.model.dto.UserResetPasswordDTO;
import com.example.model.entity.User;
import com.example.model.vo.ForgetPasswordVO;
import com.example.service.LoginServiceI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class LoginServiceImpl extends ServiceImpl<UserMapper,User> implements LoginServiceI {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private static final SecureRandom secureRadom = new SecureRandom();

    public User login(UserLoginDTO userLoginDTO) {
        //1.根据用户名查询用户（假设用户名唯一）
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>();
        queryWrapper.eq(User::getUsername, userLoginDTO.getUsername());
        User user = userMapper.selectOne(queryWrapper);

        //2.用户不存在或密码不匹配返回null
        if(user == null || !user.getPassword().equals(userLoginDTO.getPassword())) {
            log.info("用户名不存在");
            return null;
        }
        return user;
    }

    public User register(UserRegisterDTO userRegisterDTO) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>();
        queryWrapper.eq(User::getUsername, userRegisterDTO.getUsername());
        User user = userMapper.selectOne(queryWrapper);
        if(!ObjectUtil.isEmpty(user)){
            log.info("用户名已存在");
            return null;
        }

        User newUser = User.builder()
                .username(userRegisterDTO.getUsername())
                .password(userRegisterDTO.getPassword())
                .permission(userRegisterDTO.getPermission())
                .phone(userRegisterDTO.getPhone())
                .build();
        baseMapper.insert(newUser);
        return newUser;
    }

    public User resetPassword(UserResetPasswordDTO userResetPasswordDTO) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>();
        queryWrapper.eq(User::getUsername, userResetPasswordDTO.getUsername());
        User user = userMapper.selectOne(queryWrapper);

        if(!Objects.equals(user.getPassword(), userResetPasswordDTO.getOldpassword())){
            log.info("旧密码错误");
            return null;
        }

        User newUser = User.builder()
                .username(userResetPasswordDTO.getUsername())
                .password(userResetPasswordDTO.getNewpassword())
                .permission(user.getPermission())
                .phone(user.getPhone())
                .build();

        //根据用户名修改用户密码
        baseMapper.update(newUser,queryWrapper);
        return newUser;
    }

    //用redis存储验证码，验证码有效期90秒
    public String sendVerificationCode(String username,String phone) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>();
        queryWrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(queryWrapper);

        if(!ObjectUtil.equals(user.getPhone(), phone)){
            log.info("手机号错误");
            return null;
        }

        String TokenKey = RedisConstant.USER_FORGET_PASSWORD_LOCK_PREFIX + username + ":token";
        //生成随机六位数验证码
        int iverificationCode = secureRadom.nextInt(1000000);
        String verificationCode = String.format("%06d", iverificationCode);

        stringRedisTemplate.opsForValue().set(
                TokenKey,
                verificationCode,
                RedisConstant.VERIFICATION_CODE_TTL,
                TimeUnit.SECONDS
        );

        log.info("验证码发送成功，验证码：{}", verificationCode);
        return verificationCode;
    }

    public ForgetPasswordVO forgetPassword(String username, String phone, String verificationCode) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>();
        queryWrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(queryWrapper);

        if(!ObjectUtil.equals(user.getPhone(), phone)){
            log.info("手机号错误");
            return null;
        }

        String TokenKey = RedisConstant.USER_FORGET_PASSWORD_LOCK_PREFIX + username + ":token";
        String redisVerificationCode = stringRedisTemplate.opsForValue().get(TokenKey);
        if(!ObjectUtil.equals(redisVerificationCode, verificationCode)){
            log.info("验证码错误");
            return null;
        }

        return ForgetPasswordVO.builder()
                .username(username)
                .password(user.getPassword())
                .build();
    }
}
