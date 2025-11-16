package com.example.service.impl;

import com.example.model.constant.RedisConstant;
import com.example.model.dto.UserLoginDTO;
import com.example.model.entity.User;
import com.example.model.vo.LoginVO;
import com.example.service.AuthServiceI;
import com.example.service.LoginServiceI;
import com.example.utils.DistributedLockUtil;
import com.example.utils.JWTUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class AuthServiceImpl implements AuthServiceI {

    @Autowired
    private LoginServiceI loginService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private DistributedLockUtil distributedLockUtil;

    @Autowired
    private TokenBlacklistService tokenBlacklistService;

    @Override
    public LoginVO login(UserLoginDTO userLoginDTO) {
        String username = userLoginDTO.getUsername();
        String lockKey = RedisConstant.USER_LOGIN_LOCK_PREFIX+username;

        //使用分布式锁执行登陆操作
        return distributedLockUtil.executeWithLock(
                lockKey,
                RedisConstant.LOGIN_LOCK_TTL,
                TimeUnit.SECONDS,
                ()->executeLoginLogic(userLoginDTO)
        );
    }

    private LoginVO executeLoginLogic(UserLoginDTO userLoginDTO) {
        String username = userLoginDTO.getUsername();
        // 验证用户凭证
        User user = loginService.login(userLoginDTO);
        if(user == null) {
            return null;
        }
        // 检查是否已有会话登录（不同设备）
        String existringTokenKey = RedisConstant.USER_TOKEN_KEY_PREFIX + username + ":token";
        String existringToken = stringRedisTemplate.opsForValue().get(existringTokenKey);
        if(existringToken != null) {
            log.info("用户{}已有会话登录，将旧设备踢出",username);
            //加入黑名单
            tokenBlacklistService.KickOutDevice(existringToken,"new_device_login");
        }
        // 生成新的Token
        Map<String,Object> claims = new HashMap<>();
        claims.put("userid",user.getUserId());
        claims.put("username",user.getUsername());
        String jwtToken = JWTUtils.generateToken(claims);
        // 原子性更新redis中的token（覆盖旧的）
        stringRedisTemplate.opsForValue().set(
                existringTokenKey,
                jwtToken,
                RedisConstant.LOGIN_LOCK_TTL,
                TimeUnit.MILLISECONDS
        );

        log.info("用户{}登录成功，生成新的token{}",username,jwtToken);
        // 构建响应对象
        return LoginVO.builder()
                .userid(user.getUserId())
                .username(username)
                .token(jwtToken)
                .phone(user.getPhone())
                .build();
    }
}
