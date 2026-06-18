package com.hjy.lab_project1.controller;

import com.hjy.lab_project1.common.result.Result;
import com.hjy.lab_project1.service.LabInfoService;
import com.hjy.lab_project1.mapper.LabEquipmentMapper;
import com.hjy.lab_project1.mapper.LabReservationNewMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final LabInfoService labInfoService;
    private final LabEquipmentMapper equipmentMapper;
    private final LabReservationNewMapper reservationNewMapper;

    public StatisticsController(LabInfoService labInfoService,
                                LabEquipmentMapper equipmentMapper,
                                LabReservationNewMapper reservationNewMapper) {
        this.labInfoService = labInfoService;
        this.equipmentMapper = equipmentMapper;
        this.reservationNewMapper = reservationNewMapper;
    }

    /**
     * 获取控制台统计数据 - 所有认证用户可访问
     * 根据角色返回不同的统计数据
     */
    @GetMapping("/dashboard")
    @PreAuthorize("isAuthenticated()")
    public Result<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // 获取当前用户角色
        String role = getCurrentRole();

        switch (role) {
            case "ADMIN":
                // 系统管理员：实验室总数、开放数、待审核预约、用户总数
                stats.put("labCount", labInfoService.countAll());
                stats.put("openLabCount", labInfoService.countOpen());
                stats.put("pendingReservationCount", reservationNewMapper.countPending());
                stats.put("repairCount", getRepairCount());
                break;

            case "LAB_ADMIN":
                // 实验室管理员：实验室总数、开放数、今日预约、待审核、待处理报修、设备总数
                stats.put("labCount", labInfoService.countAll());
                stats.put("openLabCount", labInfoService.countOpen());
                stats.put("pendingReservationCount", reservationNewMapper.countPending());
                stats.put("repairCount", getRepairCount());
                break;

            case "TEACHER":
            case "STUDENT":
                // 教师/学生：实验室总数、开放数、我的预约数、今日预约
                stats.put("labCount", labInfoService.countAll());
                stats.put("openLabCount", labInfoService.countOpen());
                break;

            case "REPAIR":
                // 维修人员：待处理报修、维修中、今日已完成、累计完成
                stats.put("pendingRepairCount", getRepairCount());
                break;

            default:
                // 默认返回基础数据
                stats.put("labCount", labInfoService.countAll());
                stats.put("openLabCount", labInfoService.countOpen());
        }

        return Result.success(stats);
    }

    /**
     * 获取当前用户角色（去掉 ROLE_ 前缀）
     */
    private String getCurrentRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return "STUDENT";

        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.replace("ROLE_", ""))
                .findFirst()
                .orElse("STUDENT");
    }

    /**
     * 获取待处理报修数量（临时方法，后续替换为真实接口）
     */
    private int getRepairCount() {
        // TODO: 替换为真实的设备报修统计接口
        // return equipmentMapper.countRepairing();
        return 0;
    }
}