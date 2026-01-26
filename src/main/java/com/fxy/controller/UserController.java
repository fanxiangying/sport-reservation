package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.service.ReviewService;
import com.fxy.service.UserService;
import com.fxy.util.ImageCodeUtils;
import com.fxy.util.Md5;
import com.fxy.vo.ReviewVO;
import com.fxy.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private ReviewService reviewService;

    @RequestMapping("/login")
    public ResponseDTO login(String loginKey, String pwd, String code, HttpSession session){
        String checkCode = (String) session.getAttribute("checkCode");
        // 1. 取 Session 中的验证码
        if (checkCode == null) {
            return ResponseDTO.error("验证码已过期，请刷新");
        }
        // 2. 校验验证码
        if (code == null || !code.equalsIgnoreCase(checkCode)) {
            return ResponseDTO.error("验证码有误，请重新输入");
        }
        // 3. 校验通过后，立即删除验证码（防重复）
        session.removeAttribute("checkCode");
        /// 4. 校验账号/手机号 + 密码
        String password = Md5.getString(pwd);
        ResponseDTO res = userService.login(loginKey, password);
        // 5. 登录成功：写入 Session（非常关键）
        if (res.getCode() == 1) {
            session.setAttribute("loginUser", res.getData());
        }
        return res;
    }

    @RequestMapping("/getCode")
    public void getCode(HttpServletResponse response, HttpSession session){
        // 1. 创建工具类实例
        ImageCodeUtils imageCodeUtils = new ImageCodeUtils(120,40);
        // 2. 获取生成的验证码字符串并存入 Session
        String code = imageCodeUtils.getCode();
        session.setAttribute("checkCode", code);
        System.out.println("生成验证码为: " + code); // 调试用
        try{
            imageCodeUtils.write(response.getOutputStream());
        }catch (IOException e){
            throw new RuntimeException(e);
        }
    }

    //注册
    @RequestMapping("/register")
    public ResponseDTO register(UserVO userVO){
        return userService.register(userVO);
    }

    //改密码
    @RequestMapping("/updatePwd")
    public ResponseDTO updatePwd(Integer id, String oldPwd, String newPwd) {
        return userService.changePassword(id, oldPwd, newPwd);
    }

    // 修改个人资料（昵称/真实姓名/头像）
    @RequestMapping("/updateProfile")
    public ResponseDTO updateProfile(@RequestBody UserVO vo) {
        return userService.updateProfile(vo);
    }
    //上传头像
    @RequestMapping("/uploadAvatar")
    public ResponseDTO uploadAvatar(MultipartFile file) {
        return userService.uploadAvatar(file);
    }

    @RequestMapping("/page")
    public ResponseDTO page(UserVO vo) {
        return userService.page(vo);
    }

    @RequestMapping("/updateStatus")
    public ResponseDTO updateStatus(Long id, Integer status) {
        return userService.updateStatus(id, status);
    }

    @RequestMapping("/delete")
    public ResponseDTO delete(Long id) {
        return userService.delete(id);
    }

    @RequestMapping("/updateByAdmin")
    public ResponseDTO updateByAdmin(@RequestBody UserVO vo) {
        return userService.updateByAdmin(vo);
    }

}