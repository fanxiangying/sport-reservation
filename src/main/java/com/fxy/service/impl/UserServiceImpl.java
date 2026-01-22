package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.UserMapper;
import com.fxy.pojo.Admin;
import com.fxy.pojo.User;
import com.fxy.service.UserService;
import com.fxy.util.Md5;
import com.fxy.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;

//用户的业务层
@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    //登录
    public ResponseDTO login(String loginKey, String pwd) {
        User user = userMapper.login(loginKey, pwd);
        if(user != null) {
            return ResponseDTO.success(user);
        }
        return ResponseDTO.error("账号或密码错误");
    }

    //注册
    public ResponseDTO register(UserVO userVO) {
        if(userVO==null){
            return ResponseDTO.error("参数不能为空");
        }
        if (!StringUtils.hasText(userVO.getPhone())) {
            return ResponseDTO.error("手机号不能为空");
        }
        if (!StringUtils.hasText(userVO.getPwd())) {
            return ResponseDTO.error("密码不能为空");
        }
        if (!StringUtils.hasText(userVO.getConfirmPwd())) {
            return ResponseDTO.error("请确认密码");
        }
        // 2. 密码一致性校验
        if (!userVO.getPwd().equals(userVO.getConfirmPwd())) {
            return ResponseDTO.error("两次密码不一致");
        }
        // 3. 手机号唯一性校验
        User existByPhone = userMapper.selectByPhone(userVO.getPhone());
        if (existByPhone != null) {
            return ResponseDTO.error("手机号已注册");
        }
        //4. 账号唯一性校验（如果填写了账号）
        if (StringUtils.hasText(userVO.getAccount())) {
            User existByAccount = userMapper.selectByAccount(userVO.getAccount());
            if (existByAccount != null) {
                return ResponseDTO.error("账号已存在");
            }
        }
        // 5. 密码加密（与你登录逻辑一致）
        String pwdMd5 = Md5.getString(userVO.getPwd());
        // 6. 写入数据库
        int res = userMapper.insert(
                userVO.getAccount(),
                userVO.getPhone(),
                pwdMd5,
                userVO.getName(),
                userVO.getNickname()
        );
        if (res > 0) {
            return ResponseDTO.success();
        }
        return ResponseDTO.error("注册失败");
    }
}
