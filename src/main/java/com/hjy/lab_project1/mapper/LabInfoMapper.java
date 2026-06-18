package com.hjy.lab_project1.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjy.lab_project1.entity.LabInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LabInfoMapper extends BaseMapper<LabInfo> {

    /**
     * 查询所有开放状态的实验室
     */
    @Select("SELECT * FROM lab_info WHERE status = 1")
    List<LabInfo> selectOpenLabs();

    /**
     * 统计开放状态的实验室数量
     */
    @Select("SELECT COUNT(*) FROM lab_info WHERE status = 1")
    Long countOpenLabs();
}