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
    //改密码
    ResponseDTO changePassword(Integer id, String oldPwd, String newPwd);
    //改资料
    ResponseDTO updateProfile(UserVO vo);
    //传头像
    ResponseDTO uploadAvatar(org.springframework.web.multipart.MultipartFile file);
}
