package com.hjy.lab_project1.service;

import com.hjy.lab_project1.entity.LabEquipment;
import java.util.List;
import java.util.Map;

public interface LabEquipmentService {

    /**
     * 查询所有设备
     */
    List<LabEquipment> getAllEquipment();

    /**
     * 根据实验室ID查询设备
     */
    List<LabEquipment> getEquipmentByLabId(Long labId);

    /**
     * 根据状态查询设备
     */
    List<LabEquipment> getEquipmentByStatus(String status);

    /**
     * 根据ID查询设备
     */
    LabEquipment getEquipmentById(Long id);

    /**
     * 新增设备
     */
    boolean addEquipment(LabEquipment equipment);

    /**
     * 更新设备
     */
    boolean updateEquipment(LabEquipment equipment);

    /**
     * 删除设备
     */
    boolean deleteEquipment(Long id);

    /**
     * 查询过期设备（保修期已过）
     */
    List<LabEquipment> getExpiredEquipment();

    /**
     * 获取设备统计信息
     */
    Map<String, Long> getEquipmentStats();

    // ========== 创新功能 ==========

    /**
     * 计算设备健康评分
     * 评分规则：
     * - 基础分100分
     * - 使用年限扣分：超过年限每年扣10分
     * - 维修次数扣分：每次维修扣5分
     * - 状态扣分：维修中扣20分，报废0分
     * @param equipmentId 设备ID
     * @return 健康评分（0-100）
     */
    Integer calculateHealthScore(Long equipmentId);

    /**
     * 获取设备健康报告
     * 包含评分、各项扣分详情、建议
     */
    Map<String, Object> getHealthReport(Long equipmentId);

    /**
     * 生成设备二维码URL
     * 用于扫码查看设备详情
     */
    String generateQRCodeUrl(Long equipmentId);

    /**
     * 获取需要维护提醒的设备列表
     * 条件：健康评分低于60或即将到期
     */
    List<Map<String, Object>> getMaintenanceAlerts();
}