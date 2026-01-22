package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.VenueMapper;
import com.fxy.service.VenueService;
import com.fxy.vo.VenueVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class VenueServiceImpl implements VenueService {
    @Autowired
    private VenueMapper venueMapper;
    @Override
    public ResponseDTO list(VenueVO venueVO){
        //分页参数
        Integer currentPage = venueVO.getCurrentPage();
        Integer pageSize = venueVO.getPageSize();
        if(currentPage==null||currentPage<1){
            currentPage=1;
        }
        if(pageSize==null||pageSize<1){
            pageSize=10;
        }
        // 2) 计算偏移
        int start = (currentPage - 1) * pageSize;
        venueVO.setCurrentPage(currentPage);
        venueVO.setPageSize(pageSize);
        // 3) 查询总数 + 列表
        Integer total = venueMapper.queryVenueCount(venueVO);
        List<VenueVO> list = venueMapper.list(venueVO, start, pageSize);
        // 4) 封装返回
        VenueVO res = new VenueVO();
        res.setTotal(total);
        res.setList(list);
        return ResponseDTO.success(res);
    }

    @Override
    public ResponseDTO add(VenueVO venueVO){
        // 1) 基本校验
        if (venueVO == null) return ResponseDTO.error("参数不能为空");
        if (!StringUtils.hasText(venueVO.getName())) return ResponseDTO.error("场馆名称不能为空");
        if (venueVO.getType() == null) return ResponseDTO.error("场馆类型不能为空");
        if (!StringUtils.hasText(venueVO.getAddress())) return ResponseDTO.error("场馆地址不能为空");
        if (!StringUtils.hasText(venueVO.getOpenTime())) return ResponseDTO.error("开放时间不能为空");
        if (!StringUtils.hasText(venueVO.getCloseTime())) return ResponseDTO.error("关闭时间不能为空");
        if (!StringUtils.hasText(venueVO.getIntro())) return ResponseDTO.error("场馆介绍不能为空");
        // 2) 名称查重（未删除的同名场馆不允许新增）
        Integer cnt = venueMapper.countByName(venueVO.getName());
        if (cnt != null && cnt > 0) {
            return ResponseDTO.error("场馆名称已存在");
        }
        // 3) 新增
        Integer res = venueMapper.add(venueVO);
        if (res != null && res > 0) {
            return ResponseDTO.success();
        }
        return ResponseDTO.error("添加失败");
    }

    @Override
    public ResponseDTO update(VenueVO venueVO){
        // 1) 参数校验
        if (venueVO == null || venueVO.getId() == null) {
            return ResponseDTO.error("id不能为空");
        }
        // 2) 至少修改一项
        boolean hasAddress = StringUtils.hasText(venueVO.getAddress());
        boolean hasOpen = StringUtils.hasText(venueVO.getOpenTime());
        boolean hasClose = StringUtils.hasText(venueVO.getCloseTime());
        if (!hasAddress && !hasOpen && !hasClose) {
            return ResponseDTO.error("请至少修改一项");
        }
        // 3) 更新
        Integer res = venueMapper.update(venueVO);
        if (res != null && res > 0) {
            return ResponseDTO.success();
        }
        return ResponseDTO.error("修改失败（场馆不存在或已删除）");
    }

    public ResponseDTO delete(Long id) {
        if (id == null) {
            return ResponseDTO.error("id不能为空");
        }
        int rows = venueMapper.delete(id);
        if (rows > 0) {
            return ResponseDTO.success();
        }
        return ResponseDTO.error("删除失败（场馆不存在或已删除）");
    }
}
