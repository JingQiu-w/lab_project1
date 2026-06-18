package com.hjy.lab_project1.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjy.lab_project1.entity.EquipmentUsageLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface EquipmentUsageLogMapper extends BaseMapper<EquipmentUsageLog> {

    /**
     * 根据设备ID查询使用记录
     */
    @Select("SELECT * FROM equipment_usage_log WHERE equipment_id = #{equipmentId} ORDER BY create_time DESC LIMIT #{limit}")
    List<EquipmentUsageLog> selectByEquipmentId(@Param("equipmentId") Long equipmentId, @Param("limit") Integer limit);

    /**
     * 根据用户ID查询使用记录
     */
    @Select("SELECT * FROM equipment_usage_log WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<EquipmentUsageLog> selectByUserId(@Param("userId") Long userId);

    /**
     * 统计设备使用次数
     */
    @Select("SELECT COUNT(*) FROM equipment_usage_log WHERE equipment_id = #{equipmentId}")
    Integer countByEquipmentId(@Param("equipmentId") Long equipmentId);

    /**
     * 统计设备使用总时长（分钟）
     */
    @Select("SELECT SUM(duration_minutes) FROM equipment_usage_log WHERE equipment_id = #{equipmentId}")
    Integer sumDurationByEquipmentId(@Param("equipmentId") Long equipmentId);

    /**
     * 统计设备异常使用次数（有问题或损坏）
     */
    @Select("SELECT COUNT(*) FROM equipment_usage_log WHERE equipment_id = #{equipmentId} AND usage_status IN ('ISSUE', 'DAMAGE')")
    Integer countIssueByEquipmentId(@Param("equipmentId") Long equipmentId);

    /**
     * 查询最近有问题的使用记录
     */
    @Select("SELECT * FROM equipment_usage_log WHERE equipment_id = #{equipmentId} AND usage_status IN ('ISSUE', 'DAMAGE') ORDER BY create_time DESC LIMIT #{limit}")
    List<EquipmentUsageLog> selectIssueLogs(@Param("equipmentId") Long equipmentId, @Param("limit") Integer limit);
}