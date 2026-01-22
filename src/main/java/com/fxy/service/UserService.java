package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import com.fxy.vo.UserVO;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    //登录
    ResponseDTO login(String loginKey, String pwd);
    //注册
    ResponseDTO register(UserVO userVO);
}
