package com.hjy.lab_project1.mapper;

import com.hjy.lab_project1.entity.LabEquipment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LabEquipmentMapper {

    // ========== 已有方法 ==========
    List<LabEquipment> selectAll();
    List<LabEquipment> selectByLabId(Long labId);
    List<LabEquipment> selectByStatus(@Param("status") String status);
    LabEquipment selectById(Long id);
    int insert(LabEquipment equipment);
    int updateById(LabEquipment equipment);
    int deleteById(Long id);
    List<LabEquipment> selectExpiredEquipment();
    Long selectTotalCount();
    Long selectCountByStatus(@Param("status") String status);

    // ========== 新增：统计维修中设备数量 ==========
    @Select("SELECT COUNT(*) FROM lab_equipment WHERE status = 'REPAIRING'")
    Long countRepairing();
}