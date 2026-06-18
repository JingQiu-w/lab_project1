package com.hjy.lab_project1.controller;

import com.hjy.lab_project1.common.result.Result;
import com.hjy.lab_project1.entity.LabEquipment;
import com.hjy.lab_project1.service.LabEquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 设备管理 Controller
 * 提供设备的增删改查、统计等接口
 *
 * 基础路径：/api/equipment
 */
@RestController
@RequestMapping("/api/equipment")
public class LabEquipmentController {

    @Autowired
    private LabEquipmentService equipmentService;

    // ========== 查询接口（所有已认证用户）==========

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN','TEACHER','STUDENT','REPAIR')")
    public Result<List<LabEquipment>> getAllEquipment() {
        return Result.success(equipmentService.getAllEquipment());
    }

    @GetMapping("/detail/{equipmentId}")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN','TEACHER','STUDENT','REPAIR')")
    public Result<LabEquipment> getEquipmentById(@PathVariable Long equipmentId) {
        return Result.success(equipmentService.getEquipmentById(equipmentId));
    }

    @GetMapping("/lab/{labId}")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN','TEACHER','STUDENT')")
    public Result<List<LabEquipment>> getEquipmentByLabId(@PathVariable Long labId) {
        return Result.success(equipmentService.getEquipmentByLabId(labId));
    }

    @GetMapping("/expired")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN')")
    public Result<List<LabEquipment>> getExpiredEquipment() {
        return Result.success(equipmentService.getExpiredEquipment());
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN')")
    public Result<Map<String, Long>> getEquipmentStats() {
        return Result.success(equipmentService.getEquipmentStats());
    }

    // ========== 管理接口（仅管理员）==========

    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN')")
    public Result<Void> addEquipment(@RequestBody LabEquipment equipment) {
        if (equipment.getEquipmentName() == null || equipment.getEquipmentName().trim().isEmpty()) {
            return Result.error("设备名称不能为空");
        }
        equipmentService.addEquipment(equipment);
        return Result.successMessage("设备添加成功");
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN')")
    public Result<Void> updateEquipment(@RequestBody LabEquipment equipment) {
        if (equipment.getEquipmentId() == null) {
            return Result.error("设备ID不能为空");
        }
        equipmentService.updateEquipment(equipment);
        return Result.successMessage("设备更新成功");
    }

    @DeleteMapping("/delete/{equipmentId}")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN')")
    public Result<Void> deleteEquipment(@PathVariable Long equipmentId) {
        equipmentService.deleteEquipment(equipmentId);
        return Result.successMessage("设备删除成功");
    }

    // ========== 创新功能接口 ==========

    /**
     * 获取设备健康评分
     */
    @GetMapping("/health-score/{equipmentId}")
    @PreAuthorize("isAuthenticated()")
    public Result<Integer> getHealthScore(@PathVariable Long equipmentId) {
        return Result.success(equipmentService.calculateHealthScore(equipmentId));
    }

    /**
     * 获取设备健康报告（详细）
     */
    @GetMapping("/health-report/{equipmentId}")
    @PreAuthorize("isAuthenticated()")
    public Result<Map<String, Object>> getHealthReport(@PathVariable Long equipmentId) {
        Map<String, Object> report = equipmentService.getHealthReport(equipmentId);
        if (report == null) {
            return Result.error("设备不存在");
        }
        return Result.success(report);
    }

    /**
     * 获取设备二维码URL
     */
    @GetMapping("/qrcode/{equipmentId}")
    @PreAuthorize("isAuthenticated()")
    public Result<String> getQRCodeUrl(@PathVariable Long equipmentId) {
        return Result.success(equipmentService.generateQRCodeUrl(equipmentId));
    }

    /**
     * 获取设备维护提醒列表
     */
    @GetMapping("/maintenance-alerts")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN')")
    public Result<List<Map<String, Object>>> getMaintenanceAlerts() {
        return Result.success(equipmentService.getMaintenanceAlerts());
    }
}