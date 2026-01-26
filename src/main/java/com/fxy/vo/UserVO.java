package com.fxy.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserVO {

    /* ========= 基础字段（表字段） ========= */
    private Integer id;
    private String account;
    private String phone;
    private String realName;
    private String nickname;
    private String avatarUrl;
    private Integer status;

    private LocalDateTime lastLoginTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /* ========= 登录 / 注册使用 ========= */
    private String pwd;
    private String confirmPwd;
    private String oldPwd;
    private String code;

    /* ========= 分页参数（后台列表） ========= */
    private Integer currentPage;
    private Integer pageSize;
}
