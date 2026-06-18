// src/main/java/com/hjy/lab_project1/mapper/EquipmentRepairMapper.java
package com.hjy.lab_project1.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjy.lab_project1.entity.EquipmentRepair;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 设备报修 Mapper 接口
 */
@Mapper
public interface EquipmentRepairMapper extends BaseMapper<EquipmentRepair> {

    /**
     * 根据状态查询报修列表
     *
     * @param status 状态：PENDING/PROCESSING/COMPLETED/CLOSED
     * @return 报修列表
     */
    @Select("SELECT * FROM equipment_repair WHERE status = #{status} ORDER BY create_time DESC")
    List<EquipmentRepair> selectByStatus(@Param("status") String status);

    /**
     * 统计待处理报修数量
     *
     * @return 待处理数量
     */
    @Select("SELECT COUNT(*) FROM equipment_repair WHERE status = 'PENDING'")
    Long countPending();

    /**
     * 查询某设备的所有报修记录
     *
     * @param equipmentId 设备ID
     * @return 报修记录列表
     */
    @Select("SELECT * FROM equipment_repair WHERE equipment_id = #{equipmentId} ORDER BY create_time DESC")
    List<EquipmentRepair> selectByEquipmentId(@Param("equipmentId") Long equipmentId);
}