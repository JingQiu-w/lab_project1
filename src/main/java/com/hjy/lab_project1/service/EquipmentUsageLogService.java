package com.hjy.lab_project1.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjy.lab_project1.entity.EquipmentUsageLog;

import java.util.List;
import java.util.Map;

public interface EquipmentUsageLogService extends IService<EquipmentUsageLog> {

    /**
     * 记录设备使用（开始使用）
     */
    boolean startUsage(Long equipmentId, Long userId, String userName, String userRole, String purpose, String labName);

    /**
     * 结束设备使用（归还）
     */
    boolean endUsage(Long logId, Integer returnCondition, String usageNotes);

    /**
     * 获取设备使用记录列表
     */
    List<EquipmentUsageLog> getEquipmentUsageLogs(Long equipmentId, Integer limit);

    /**
     * 获取用户使用记录列表
     */
    List<EquipmentUsageLog> getUserUsageLogs(Long userId);

    /**
     * 获取设备使用统计
     */
    Map<String, Object> getEquipmentUsageStats(Long equipmentId);

    /**
     * 获取设备最近异常记录
     */
    List<EquipmentUsageLog> getEquipmentIssueLogs(Long equipmentId, Integer limit);
}