package com.hjy.lab_project1.controller;

import com.hjy.lab_project1.common.result.Result;
import com.hjy.lab_project1.entity.EquipmentUsageLog;
import com.hjy.lab_project1.service.EquipmentUsageLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/equipment/usage")
public class EquipmentUsageController {

    private final EquipmentUsageLogService usageLogService;

    public EquipmentUsageController(EquipmentUsageLogService usageLogService) {
        this.usageLogService = usageLogService;
    }

    /**
     * 开始使用设备（记录使用）
     */
    @PostMapping("/start")
    @PreAuthorize("isAuthenticated()")
    public Result<String> startUsage(
            @RequestBody Map<String, Object> body,
            HttpServletRequest request) {
        Long equipmentId = Long.parseLong(body.get("equipmentId").toString());
        String purpose = body.get("purpose") != null ? body.get("purpose").toString() : "";
        String labName = body.get("labName") != null ? body.get("labName").toString() : null;

        Long userId = Long.parseLong(request.getAttribute("X-User-Id").toString());
        String userName = request.getAttribute("X-User-Name") != null 
            ? request.getAttribute("X-User-Name").toString() 
            : "用户";
        String userRole = request.getAttribute("X-User-Role") != null 
            ? request.getAttribute("X-User-Role").toString() 
            : "STUDENT";

        boolean success = usageLogService.startUsage(equipmentId, userId, userName, userRole, purpose, labName);
        return success ? Result.success("使用记录已创建") : Result.error("创建失败，设备不存在");
    }

    /**
     * 结束使用设备（归还）
     */
    @PostMapping("/end")
    @PreAuthorize("isAuthenticated()")
    public Result<String> endUsage(
            @RequestBody Map<String, Object> body) {
        Long logId = Long.parseLong(body.get("logId").toString());
        Integer returnCondition = body.get("returnCondition") != null 
            ? Integer.parseInt(body.get("returnCondition").toString()) 
            : 1;
        String usageNotes = body.get("usageNotes") != null ? body.get("usageNotes").toString() : null;

        boolean success = usageLogService.endUsage(logId, returnCondition, usageNotes);
        return success ? Result.success("归还成功") : Result.error("归还失败，记录不存在或已归还");
    }

    /**
     * 获取设备使用记录
     */
    @GetMapping("/logs/{equipmentId}")
    @PreAuthorize("isAuthenticated()")
    public Result<List<EquipmentUsageLog>> getEquipmentUsageLogs(
            @PathVariable Long equipmentId,
            @RequestParam(defaultValue = "20") Integer limit) {
        return Result.success(usageLogService.getEquipmentUsageLogs(equipmentId, limit));
    }

    /**
     * 获取用户自己的使用记录
     */
    @GetMapping("/my-logs")
    @PreAuthorize("isAuthenticated()")
    public Result<List<EquipmentUsageLog>> getMyUsageLogs(HttpServletRequest request) {
        Long userId = Long.parseLong(request.getAttribute("X-User-Id").toString());
        return Result.success(usageLogService.getUserUsageLogs(userId));
    }

    /**
     * 获取设备使用统计
     */
    @GetMapping("/stats/{equipmentId}")
    @PreAuthorize("isAuthenticated()")
    public Result<Map<String, Object>> getEquipmentUsageStats(@PathVariable Long equipmentId) {
        return Result.success(usageLogService.getEquipmentUsageStats(equipmentId));
    }

    /**
     * 获取设备异常记录
     */
    @GetMapping("/issues/{equipmentId}")
    @PreAuthorize("isAuthenticated()")
    public Result<List<EquipmentUsageLog>> getEquipmentIssueLogs(
            @PathVariable Long equipmentId,
            @RequestParam(defaultValue = "5") Integer limit) {
        return Result.success(usageLogService.getEquipmentIssueLogs(equipmentId, limit));
    }
}