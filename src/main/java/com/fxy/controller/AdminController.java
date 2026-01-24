package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.AdminMapper;
import com.fxy.service.AdminService;
import com.fxy.service.ReservationService;
import com.fxy.util.Md5;
import com.fxy.vo.AdminVO;
import com.fxy.vo.ReservationVO;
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
    @Autowired
    private ReservationService reservationService;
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

    // 管理端预约管理
    @RequestMapping("/reservation/page")
    public ResponseDTO reservationPage(ReservationVO vo){
        return reservationService.adminPage(vo);
    }

    @RequestMapping("/reservation/detail")
    public ResponseDTO reservationDetail(Long id){
        return reservationService.adminDetail(id);
    }

    @RequestMapping("/reservation/forceCancel")
    public ResponseDTO reservationForceCancel(Long id, String reason){
        return reservationService.adminCancel(id, reason);
    }

}