package com.fxy.mapper;

import com.fxy.pojo.User;
import com.fxy.vo.UserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.HashMap;
import java.util.List;

@Mapper
public interface UserMapper {
    User login(@Param("loginKey") String loginKey, @Param("pwd") String pwd);
    //号码查重
    User selectByPhone(@Param("phone") String phone);
    //账号查重
    User selectByAccount(@Param("account") String account);
    //插入一条用户信息(注册)
    int insert(@Param("account") String account,
               @Param("phone") String phone,
               @Param("password") String password,
               @Param("realName") String realName,
               @Param("nickname") String nickname);

    //改密码,改资料
    HashMap<String, Object> getById(@Param("id") Integer id);
    Integer checkOldPassword(@Param("id") Integer id, @Param("password") String password);
    Integer updatePassword(@Param("id") Integer id, @Param("password") String password);

    Integer updateProfile(@Param("vo") UserVO vo);
    // 查询资料（返回给前端刷新 localStorage）
    UserVO getProfileById(@Param("id") Integer id);

    //管理员管理用户
    List<com.fxy.vo.UserVO> list(@Param("vo") com.fxy.vo.UserVO vo,
                                 @Param("start") Integer start,
                                 @Param("pageSize") Integer pageSize);

    Integer queryUserCount(@Param("vo") com.fxy.vo.UserVO vo);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int delete(@Param("id") Long id);

    // 可选：管理员编辑用户（昵称/真实姓名/手机号/账号/状态等）
    int updateByAdmin(@Param("vo") com.fxy.vo.UserVO vo);

}
