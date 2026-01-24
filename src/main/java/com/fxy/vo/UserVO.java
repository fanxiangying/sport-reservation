package com.fxy.vo;

import lombok.Data;

@Data
public class UserVO {
    private Integer id;
    private String account;         //注册的账号名
    private String pwd;            //注册登录都需要
    private String phone;         //注册登录都需要
    private String confirmPwd;   // 仅注册使用
    private String oldPwd;
    private String name;
    private String realName;
    private String nickname;     //昵称
    private String avatarUrl;
    private String code;         // 注册/登录（用户）验证码
    private Integer status;
}
