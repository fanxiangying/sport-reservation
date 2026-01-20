package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.AdminMapper;
import com.fxy.service.AdminService;
import com.fxy.util.Md5;
import com.fxy.vo.AdminVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private AdminMapper adminMapper;
    @Autowired
    private AdminService adminService;
    //管理员登录
    @RequestMapping("/login")
    public ResponseDTO login(String account, String pwd){
        //将pwd进行md5加密完再传递给service去查询
        String password= Md5.getString(pwd);
        return adminService.login(account,password);
    }

    //修改密码
    @RequestMapping("/updatePwd")
    public ResponseDTO updatePwd(AdminVO adminVO){
        return adminService.updatePwd(adminVO);
    }
}