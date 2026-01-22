package com.fxy.mapper;

import com.fxy.vo.VenueVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VenueMapper {
    List<VenueVO> list(@Param("vo") VenueVO vo,
                       @Param("start") Integer start,
                       @Param("pageSize") Integer pageSize);
    Integer queryVenueCount(@Param("vo") VenueVO vo);
    Integer countByName(@Param("name") String name);
    Integer add(@Param("vo") VenueVO vo);
    Integer update(@Param("vo") VenueVO vo);
    Integer delete(@Param("id") Long id);
}
