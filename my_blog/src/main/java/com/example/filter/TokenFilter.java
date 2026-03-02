package com.example.filter;

import com.example.model.constant.RedisConstant;
import com.example.model.dto.UserDTO;
import com.example.service.impl.TokenBlacklistService;
import com.example.utils.JWTUtils;
import com.example.utils.LuaScriptConstants;
import com.example.utils.UserHolder;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@WebFilter(urlPatterns = "/*")
public class TokenFilter implements Filter {

    @Autowired
    StringRedisTemplate redisTemplate;

    @Autowired
    TokenBlacklistService tokenBlacklistService;

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {

        //浏览器请求和回复
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        try {
            //获取请求路径
            String RequestUrl = request.getRequestURI();

            log.info("请求路径：{}",RequestUrl);

            //添加白名单
            if(RequestUrl.contains("/login") ||
                RequestUrl.contains("/upload")||
                RequestUrl.contains("/register")||
                RequestUrl.contains("/resetPassword")||
                RequestUrl.contains("/forgetPassword")||
                RequestUrl.contains("/sendVerificationCode")||
                RequestUrl.contains("/exec")||
                RequestUrl.contains("/file")){
                log.info("放行请求：{}",request.getRequestURI());
                filterChain.doFilter(request, response);
                return;
            }

            //获取请求头的token
            String token = request.getHeader("Authorization");

            // 1. 跳过 WebSocket 请求（避免 401 拦截）
            if (RequestUrl.startsWith("/collab/")) {
                filterChain.doFilter(request, response); // 直接放行 WebSocket
                return;
            }
            //检查token是否存在
            if(token == null || token.isEmpty()) {
                log.info("令牌为空 ，响应401");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            if (token.startsWith("Bearer ")) {
                token = token.substring(7); // 移除 "Bearer "
            }

            //TODO 检查token是否在黑名单
            if(tokenBlacklistService.isBlacklisted(token)){
                log.info("token在黑名单中，拒绝访问");
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("Token in Blacklist");
                return;
            }

            // token存在则校验 否则返回错误信息
            try{
                log.info("获取到的token:{}",token);

                //从 token 解析获取用户信息
                Claims claims = JWTUtils.parseToken(token);

                //从claims获取用户信息存储在ThreadLocal
                int userId = claims.get("userid", Integer.class);
                String userName = claims.get("username", String.class);

                UserDTO userDTO = new UserDTO();
                userDTO.setId(userId);
                userDTO.setUsername(userName);
                //原子性验证token有效性并刷新过期时间
                boolean isValid = validateAndRefreshToken(userName,token);
                if(!isValid){
                    log.info("Token验证失败或已过期，响应401");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("Token invalid or expired");
                    return;
                }

                UserHolder.setUser(userDTO);
            } catch (Exception e) {
                log.info("令牌非法，响应401");
                log.info(e.getMessage());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            log.info("令牌合法，放行");
            filterChain.doFilter(request, response);
        } finally {
            UserHolder.removeUser();
        }
    }

    private boolean validateAndRefreshToken(String username,String token) {
        String tokenKey = RedisConstant.USER_TOKEN_KEY_PREFIX + username + ":token";
        try{
            DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
            redisScript.setScriptText(LuaScriptConstants.VALIDATE_AND_REFRESH_TOKEN_SCRIPT);
            redisScript.setResultType(Long.class);

            Long result = redisTemplate.execute(
                    redisScript,
                    Arrays.asList(tokenKey),
                    token,
                    String.valueOf(RedisConstant.TOKEN_TTL)
            );
            boolean isValid = result != null && result == 1;
            if(isValid){
                log.debug("Token验证成功并刷新时间：{}",username);
            }else{
                log.warn("Token验证失败：{} - token可能已过期或者被其他设备替换",username);
            }
            return isValid;
        } catch (Exception e) {
            log.error("Token验证过程中发生异常:{}",username,e);
            return false;
        }
    }

}
