package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import com.fxy.vo.AdminVO;

public interface AdminService {
    //登录
    ResponseDTO login(String account, String pwd);
    //修改密码
    ResponseDTO updatePwd(AdminVO adminVO);
}
