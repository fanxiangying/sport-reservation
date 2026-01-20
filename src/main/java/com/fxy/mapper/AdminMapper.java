package com.fxy.mapper;

import com.fxy.pojo.Admin;
import com.fxy.vo.AdminVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdminMapper {
    Admin login(@Param("account") String account,@Param("pwd") String pwd);

    Integer updatePwd(AdminVO adminVO);
}
