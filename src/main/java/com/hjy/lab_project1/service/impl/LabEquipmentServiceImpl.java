package com.hjy.lab_project1.service.impl;

import com.hjy.lab_project1.entity.LabEquipment;
import com.hjy.lab_project1.mapper.LabEquipmentMapper;
import com.hjy.lab_project1.mapper.EquipmentUsageLogMapper;
import com.hjy.lab_project1.service.LabEquipmentService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class LabEquipmentServiceImpl implements LabEquipmentService {

    private final LabEquipmentMapper equipmentMapper;
    private final EquipmentUsageLogMapper usageLogMapper;

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${app.base-url:http://localhost}")
    private String baseUrl;

    public LabEquipmentServiceImpl(LabEquipmentMapper equipmentMapper, EquipmentUsageLogMapper usageLogMapper) {
        this.equipmentMapper = equipmentMapper;
        this.usageLogMapper = usageLogMapper;
    }

    @Override
    public List<LabEquipment> getAllEquipment() {
        return equipmentMapper.selectAll();
    }

    @Override
    public List<LabEquipment> getEquipmentByLabId(Long labId) {
        return equipmentMapper.selectByLabId(labId);
    }

    @Override
    public List<LabEquipment> getEquipmentByStatus(String status) {
        return equipmentMapper.selectByStatus(status);
    }

    @Override
    public LabEquipment getEquipmentById(Long id) {
        return equipmentMapper.selectById(id);
    }

    @Override
    public boolean addEquipment(LabEquipment equipment) {
        return equipmentMapper.insert(equipment) > 0;
    }

    @Override
    public boolean updateEquipment(LabEquipment equipment) {
        return equipmentMapper.updateById(equipment) > 0;
    }

    @Override
    public boolean deleteEquipment(Long id) {
        return equipmentMapper.deleteById(id) > 0;
    }

    @Override
    public List<LabEquipment> getExpiredEquipment() {
        return equipmentMapper.selectExpiredEquipment();
    }

    @Override
    public Map<String, Long> getEquipmentStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", equipmentMapper.selectTotalCount());
        stats.put("normal", equipmentMapper.selectCountByStatus("NORMAL"));
        stats.put("borrowed", equipmentMapper.selectCountByStatus("BORROWED"));
        stats.put("repairing", equipmentMapper.selectCountByStatus("REPAIRING"));
        stats.put("scrapped", equipmentMapper.selectCountByStatus("SCRAPPED"));
        stats.put("expired", (long) equipmentMapper.selectExpiredEquipment().size());
        return stats;
    }

    // ========== 创新功能实现 ==========

    @Override
    public Integer calculateHealthScore(Long equipmentId) {
        LabEquipment equipment = equipmentMapper.selectById(equipmentId);
        if (equipment == null) {
            return 0;
        }

        // 报废设备直接返回0
        if ("SCRAPPED".equals(equipment.getStatus())) {
            return 0;
        }

        int score = 100;
        List<String> deductions = new ArrayList<>();

        // 1. 使用年限扣分
        if (equipment.getPurchaseDate() != null && equipment.getUseYears() != null) {
            LocalDate purchaseDate = equipment.getPurchaseDate();
            LocalDate expectedEnd = purchaseDate.plusYears(equipment.getUseYears());
            LocalDate now = LocalDate.now();

            if (now.isAfter(expectedEnd)) {
                // 已超过使用年限
                long yearsOver = ChronoUnit.YEARS.between(expectedEnd, now);
                int deduction = (int) (yearsOver * 10);
                score -= deduction;
                deductions.add("超期使用" + yearsOver + "年，扣" + deduction + "分");
            } else {
                // 未到期，计算剩余年限比例
                long totalDays = ChronoUnit.DAYS.between(purchaseDate, expectedEnd);
                long remainingDays = ChronoUnit.DAYS.between(now, expectedEnd);
                if (totalDays > 0 && remainingDays < totalDays * 0.2) {
                    // 剩余不到20%年限，扣5分
                    score -= 5;
                    deductions.add("即将到期（剩余" + remainingDays + "天），扣5分");
                }
            }
        }

        // 2. 维修次数扣分
        Integer repairCount = usageLogMapper.countIssueByEquipmentId(equipmentId);
        if (repairCount != null && repairCount > 0) {
            int deduction = repairCount * 5;
            score -= deduction;
            deductions.add("历史故障" + repairCount + "次，扣" + deduction + "分");
        }

        // 3. 状态扣分
        if ("REPAIRING".equals(equipment.getStatus())) {
            score -= 20;
            deductions.add("当前维修中，扣20分");
        } else if ("BORROWED".equals(equipment.getStatus())) {
            score -= 5;
            deductions.add("当前借用中，扣5分");
        }

        // 确保分数在0-100范围内
        score = Math.max(0, Math.min(100, score));

        return score;
    }

    @Override
    public Map<String, Object> getHealthReport(Long equipmentId) {
        LabEquipment equipment = equipmentMapper.selectById(equipmentId);
        if (equipment == null) {
            return null;
        }

        Map<String, Object> report = new HashMap<>();
        report.put("equipmentId", equipmentId);
        report.put("equipmentName", equipment.getEquipmentName());
        report.put("equipmentCode", equipment.getEquipmentCode());
        report.put("status", equipment.getStatus());

        // 健康评分
        int score = calculateHealthScore(equipmentId);
        report.put("healthScore", score);

        // 评分等级
        String grade;
        String gradeColor;
        if (score >= 80) {
            grade = "优秀";
            gradeColor = "green";
        } else if (score >= 60) {
            grade = "良好";
            gradeColor = "blue";
        } else if (score >= 40) {
            grade = "一般";
            gradeColor = "orange";
        } else {
            grade = "较差";
            gradeColor = "red";
        }
        report.put("healthGrade", grade);
        report.put("gradeColor", gradeColor);

        // 扣分详情
        List<String> deductions = new ArrayList<>();
        if ("SCRAPPED".equals(equipment.getStatus())) {
            deductions.add("设备已报废");
        } else {
            // 使用年限分析
            if (equipment.getPurchaseDate() != null && equipment.getUseYears() != null) {
                LocalDate purchaseDate = equipment.getPurchaseDate();
                LocalDate expectedEnd = purchaseDate.plusYears(equipment.getUseYears());
                LocalDate now = LocalDate.now();

                if (now.isAfter(expectedEnd)) {
                    long yearsOver = ChronoUnit.YEARS.between(expectedEnd, now);
                    deductions.add("超期使用" + yearsOver + "年（已超过规定使用年限）");
                } else {
                    long remainingDays = ChronoUnit.DAYS.between(now, expectedEnd);
                    deductions.add("剩余使用年限" + remainingDays + "天");
                }
            }

            // 维修分析
            Integer repairCount = usageLogMapper.countIssueByEquipmentId(equipmentId);
            if (repairCount != null && repairCount > 0) {
                deductions.add("历史故障记录" + repairCount + "次");
            }

            // 状态分析
            if ("REPAIRING".equals(equipment.getStatus())) {
                deductions.add("当前处于维修状态");
            }
        }
        report.put("deductions", deductions);

        // 使用统计
        Map<String, Object> usageStats = new HashMap<>();
        Integer usageCount = usageLogMapper.countByEquipmentId(equipmentId);
        Integer totalDuration = usageLogMapper.sumDurationByEquipmentId(equipmentId);
        usageStats.put("usageCount", usageCount != null ? usageCount : 0);
        usageStats.put("totalDurationHours", totalDuration != null ? Math.round(totalDuration / 60.0 * 10) / 10.0 : 0);
        report.put("usageStats", usageStats);

        // 维护建议
        List<String> suggestions = new ArrayList<>();
        if (score < 40) {
            suggestions.add("建议尽快安排专业检修或考虑更换设备");
        } else if (score < 60) {
            suggestions.add("建议近期进行预防性维护检查");
        } else if (score < 80) {
            suggestions.add("建议定期检查设备运行状态");
        } else {
            suggestions.add("设备状态良好，继续保持规范使用");
        }

        if (equipment.getPurchaseDate() != null && equipment.getUseYears() != null) {
            LocalDate expectedEnd = equipment.getPurchaseDate().plusYears(equipment.getUseYears());
            if (LocalDate.now().isAfter(expectedEnd) || LocalDate.now().plusMonths(3).isAfter(expectedEnd)) {
                suggestions.add("设备即将或已超过使用年限，建议评估是否需要更新");
            }
        }

        report.put("suggestions", suggestions);

        return report;
    }

    @Override
    public String generateQRCodeUrl(Long equipmentId) {
        // 使用第三方二维码API生成二维码
        // 这里使用免费的 QRCode API 服务
        String detailUrl = baseUrl + ":" + serverPort + "/equipment/detail.html?id=" + equipmentId;
        // 使用 goqr.me 或类似服务生成二维码
        return "https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=" + 
                java.net.URLEncoder.encode(detailUrl, java.nio.charset.StandardCharsets.UTF_8);
    }

    @Override
    public List<Map<String, Object>> getMaintenanceAlerts() {
        List<Map<String, Object>> alerts = new ArrayList<>();
        List<LabEquipment> allEquipment = equipmentMapper.selectAll();

        for (LabEquipment equipment : allEquipment) {
            // 排除报废设备
            if ("SCRAPPED".equals(equipment.getStatus())) {
                continue;
            }

            int score = calculateHealthScore(equipment.getEquipmentId());
            boolean needAlert = false;
            String alertReason = "";

            // 健康评分低于60
            if (score < 60) {
                needAlert = true;
                alertReason = "健康评分较低（" + score + "分）";
            }

            // 即将到期（3个月内）
            if (equipment.getPurchaseDate() != null && equipment.getUseYears() != null) {
                LocalDate expectedEnd = equipment.getPurchaseDate().plusYears(equipment.getUseYears());
                LocalDate now = LocalDate.now();
                long remainingDays = ChronoUnit.DAYS.between(now, expectedEnd);

                if (remainingDays > 0 && remainingDays < 90) {
                    needAlert = true;
                    alertReason = "即将到期（剩余" + remainingDays + "天）";
                }
            }

            if (needAlert) {
                Map<String, Object> alert = new HashMap<>();
                alert.put("equipmentId", equipment.getEquipmentId());
                alert.put("equipmentName", equipment.getEquipmentName());
                alert.put("equipmentCode", equipment.getEquipmentCode());
                alert.put("labName", equipment.getLabName());
                alert.put("healthScore", score);
                alert.put("alertReason", alertReason);
                alert.put("status", equipment.getStatus());
                alerts.add(alert);
            }
        }

        // 按健康评分排序，最低的优先
        alerts.sort((a, b) -> {
            int scoreA = (int) a.get("healthScore");
            int scoreB = (int) b.get("healthScore");
            return Integer.compare(scoreA, scoreB);
        });

        return alerts;
    }
}