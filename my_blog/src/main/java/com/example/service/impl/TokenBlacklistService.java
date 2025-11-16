package com.example.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

import static com.example.model.constant.RedisConstant.TOKEN_TTL;

@Slf4j
@Service
public class TokenBlacklistService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    //redis中黑名单的前缀
    private static final String BLACKLIST_KEY_PREFIX = "token_blacklist:";

    /**
     * 将token加入黑名单
     * @param token 要加入黑名单的token
     */
    public void addBlacklist(String token) {
        if(token == null || token.isEmpty()){
            log.warn("尝试将空的token加入黑名单");
            return;
        }
        try{
            stringRedisTemplate.opsForValue().set(BLACKLIST_KEY_PREFIX + token,"blacklisted",TOKEN_TTL, TimeUnit.MINUTES);
            log.debug("Token已加入黑名单：{}",token.substring(0,token.length()-8));//只记录八位
        } catch (Exception e) {
            log.error("将token加入黑名单时异常",e);
        }
    }

    /**
     * 将旧设备的token提下线（加入黑名单）
     * @param token 旧设备token
     * @param reason 踢下线原因
     */
    public void KickOutDevice(String token,String reason) {
        if(token == null || token.isEmpty()){
            log.warn("尝试将空的token加入黑名单");
            return;
        }

        try{
            String value = reason != null ? reason : "kick_out_by_new_device";
            stringRedisTemplate.opsForValue().set(BLACKLIST_KEY_PREFIX + token,value,TOKEN_TTL, TimeUnit.MINUTES);
            log.info("设备已被踢下线：{}",reason);
        } catch (Exception e) {
            log.error("设备踢下线时发生异常",e);
        }
    }

    /**
     * 检查该token是否在黑名单中
     * @param token 要检查的token
     * @return 返回是否在黑名单中
     */
    public boolean isBlacklisted(String token) {
        if(token == null || token.isEmpty()){
            return false;
        }

        try{
            return stringRedisTemplate.hasKey(BLACKLIST_KEY_PREFIX + token);
        } catch (Exception e) {
            log.error("检查黑名单时发生异常",e);
            return false;
        }
    }

    /**
     * 将token移出黑名单
     * @param token 要移出黑名单的token
     */
    public void removeBlacklist(String token) {
        if(token == null || token.isEmpty()){
            return;
        }

        try{
            stringRedisTemplate.delete(BLACKLIST_KEY_PREFIX + token);
            log.info("token已移出黑名单：{}",token);
        } catch (Exception e) {
            log.error("移出黑名单发生异常",e);
        }
    }
}
