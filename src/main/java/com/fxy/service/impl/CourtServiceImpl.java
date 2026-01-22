package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.CourtMapper;
import com.fxy.service.CourtService;
import com.fxy.vo.CourtVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourtServiceImpl implements CourtService {
    @Autowired
    private CourtMapper courtMapper;

    public ResponseDTO list(CourtVO vo) {
        // 默认分页
        Integer currentPage = vo.getCurrentPage();
        Integer pageSize = vo.getPageSize();
        if (currentPage == null || currentPage < 1) currentPage = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        int start = (currentPage - 1) * pageSize;
        // 总数 + 列表
        Integer total = courtMapper.queryCourtCount(vo);
        List<CourtVO> list = courtMapper.list(vo, start, pageSize);
        // 封装
        CourtVO res = new CourtVO();
        res.setTotal(total);
        res.setList(list);
        return ResponseDTO.success(res);
    }

    public ResponseDTO add(CourtVO vo) {
        if(vo == null) return ResponseDTO.error("参数不能为空");
        if (vo.getVenueId() == null) return ResponseDTO.error("所属场馆不能为空");
        if (vo.getCode() == null || vo.getCode().trim().isEmpty())
            return ResponseDTO.error("场地编号不能为空");
        if (vo.getName() == null || vo.getName().trim().isEmpty())
            return ResponseDTO.error("场地名称不能为空");
        if (vo.getPricePerSlot() == null || vo.getPricePerSlot() <= 0)
            return ResponseDTO.error("单价必须大于 0");
        int cnt = courtMapper.countByCodeOrName(
                vo.getVenueId(), vo.getCode(), vo.getName());
        if (cnt > 0) {
            return ResponseDTO.error("该场馆下已存在相同编号或名称的场地");
        }
        if (vo.getStatus() == null) {
            vo.setStatus(1); // 1 = 可用
        }
        int rows = courtMapper.add(vo);
        if (rows > 0) {
            return ResponseDTO.success();
        }
        return ResponseDTO.error("添加失败");
    }

    public ResponseDTO update(CourtVO vo){
        if (vo == null || vo.getId() == null) {
            return ResponseDTO.error("id不能为空");
        }
        if (vo.getPricePerSlot() == null && vo.getStatus() == null) {
            return ResponseDTO.error("请至少传入pricePerSlot或status");
        }
        if (vo.getPricePerSlot() != null && vo.getPricePerSlot() <= 0) {
            return ResponseDTO.error("单价必须大于0");
        }
        if (vo.getStatus() != null) {
            int s = vo.getStatus();
            if (s != 1 && s != 2 && s != 3) {
                return ResponseDTO.error("status只能是1/2/3");
            }
        }
        int rows = courtMapper.update(vo);
        if (rows > 0) {
            return ResponseDTO.success();
        }
        return ResponseDTO.error("修改失败（场地不存在或已删除）");
    }

    public ResponseDTO delete(Long id) {
        if (id == null) {
            return ResponseDTO.error("id不能为空");
        }
        int rows = courtMapper.delete(id);
        if (rows > 0) {
            return ResponseDTO.success();
        }
        return ResponseDTO.error("删除失败（场地不存在或已删除）");
    }
}
