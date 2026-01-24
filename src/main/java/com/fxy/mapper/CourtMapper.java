package com.fxy.mapper;

import com.fxy.dto.ResponseDTO;
import com.fxy.vo.CourtVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.HashMap;
import java.util.List;

@Mapper
public interface CourtMapper {
    List<CourtVO> list(@Param("vo") CourtVO vo,
                       @Param("start") Integer start,
                       @Param("pageSize") Integer pageSize);
    Integer queryCourtCount(@Param("vo") CourtVO vo);
    //查重
    Integer countByCodeOrName(@Param("venueId") Long venueId,
                              @Param("code") String code,
                              @Param("name") String name);
    //新增
    Integer add(@Param("vo") CourtVO vo);
    //修改
    Integer update(@Param("vo") CourtVO vo);
    //删除
    Integer delete(@Param("id") Long id);
    HashMap<String, Object> getById(@Param("id") Long id);

    java.math.BigDecimal selectPricePerSlot(@Param("id") Long id);

}
