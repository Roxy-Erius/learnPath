package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mapper.UserMapper;
import com.example.model.dto.UserLoginDTO;
import com.example.model.entity.User;
import com.example.service.LoginServiceI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class LoginServiceImpl implements LoginServiceI {

    @Autowired
    private UserMapper userMapper;

    @Override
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


}
