package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.AdminMapper;
import com.fxy.pojo.Admin;
import com.fxy.service.AdminService;
import com.fxy.util.Md5;
import com.fxy.vo.AdminVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {
    @Autowired
    private AdminMapper adminMapper;
    //登录
    public ResponseDTO login(String account, String pwd) {
        Admin admin = adminMapper.login(account, pwd);
        if(admin != null) {
            return ResponseDTO.success(admin);
        }
        return ResponseDTO.error("账号或密码错误");
    }

    //修改密码
    public ResponseDTO updatePwd(AdminVO adminVO) {
        String pwdMd5= Md5.getString(adminVO.getPwd());
        adminVO.setPwd(pwdMd5);
        Integer res=adminMapper.updatePwd(adminVO);
        if(res>0){
            return ResponseDTO.success();
        }
        return ResponseDTO.error();
    }

}
