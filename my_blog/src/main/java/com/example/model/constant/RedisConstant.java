package com.example.model.constant;

public class RedisConstant {

    //用户token的redis前缀
    public static final String USER_TOKEN_KEY_PREFIX = "user_token:";

    //用户登录锁的redis前缀
    public static final String USER_LOGIN_LOCK_PREFIX = "user_login_lock_";

    //用户找回密码锁的redis前缀
    public static final String USER_FORGET_PASSWORD_LOCK_PREFIX = "user_forget_password_lock_";

    //token的过期时间
    public static final long TOKEN_TTL = 30L;

    //验证码过期时间
    public static final long VERIFICATION_CODE_TTL = 90L;

    //登陆锁的过期时间
    public static final long LOGIN_LOCK_TTL = 10L;
}
