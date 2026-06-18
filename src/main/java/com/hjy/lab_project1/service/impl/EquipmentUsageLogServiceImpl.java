package com.hjy.lab_project1.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjy.lab_project1.entity.EquipmentUsageLog;
import com.hjy.lab_project1.entity.LabEquipment;
import com.hjy.lab_project1.mapper.EquipmentUsageLogMapper;
import com.hjy.lab_project1.mapper.LabEquipmentMapper;
import com.hjy.lab_project1.service.EquipmentUsageLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EquipmentUsageLogServiceImpl extends ServiceImpl<EquipmentUsageLogMapper, EquipmentUsageLog> implements EquipmentUsageLogService {

    private final EquipmentUsageLogMapper logMapper;
    private final LabEquipmentMapper equipmentMapper;

    public EquipmentUsageLogServiceImpl(EquipmentUsageLogMapper logMapper, LabEquipmentMapper equipmentMapper) {
        this.logMapper = logMapper;
        this.equipmentMapper = equipmentMapper;
    }

    @Override
    public boolean startUsage(Long equipmentId, Long userId, String userName, String userRole, String purpose, String labName) {
        LabEquipment equipment = equipmentMapper.selectById(equipmentId);
        if (equipment == null) {
            return false;
        }

        EquipmentUsageLog log = new EquipmentUsageLog();
        log.setEquipmentId(equipmentId);
        log.setEquipmentName(equipment.getEquipmentName());
        log.setEquipmentCode(equipment.getEquipmentCode());
        log.setUserId(userId);
        log.setUserName(userName);
        log.setUserRole(userRole);
        log.setUsagePurpose(purpose);
        log.setLabName(labName != null ? labName : equipment.getLabName());
        log.setStartTime(LocalDateTime.now());
        log.setUsageStatus("NORMAL");
        log.setCreateTime(LocalDateTime.now());

        return this.save(log);
    }

    @Override
    public boolean endUsage(Long logId, Integer returnCondition, String usageNotes) {
        EquipmentUsageLog log = this.getById(logId);
        if (log == null || log.getEndTime() != null) {
            return false;
        }

        log.setEndTime(LocalDateTime.now());
        
        // 计算使用时长
        if (log.getStartTime() != null) {
            LocalDateTime start = log.getStartTime();
            LocalDateTime end = log.getEndTime();
            long minutes = java.time.Duration.between(start, end).toMinutes();
            log.setDurationMinutes((int) minutes);
        }

        log.setReturnCondition(returnCondition);
        log.setUsageNotes(usageNotes);

        // 根据归还状态设置使用状态
        if (returnCondition != null) {
            if (returnCondition == 1) {
                log.setUsageStatus("NORMAL");
            } else if (returnCondition == 2) {
                log.setUsageStatus("NORMAL");
            } else if (returnCondition == 3) {
                log.setUsageStatus("ISSUE");
            } else if (returnCondition == 4) {
                log.setUsageStatus("DAMAGE");
            }
        }

        return this.updateById(log);
    }

    @Override
    public List<EquipmentUsageLog> getEquipmentUsageLogs(Long equipmentId, Integer limit) {
        return logMapper.selectByEquipmentId(equipmentId, limit != null ? limit : 20);
    }

    @Override
    public List<EquipmentUsageLog> getUserUsageLogs(Long userId) {
        return logMapper.selectByUserId(userId);
    }

    @Override
    public Map<String, Object> getEquipmentUsageStats(Long equipmentId) {
        Map<String, Object> stats = new HashMap<>();
        
        Integer usageCount = logMapper.countByEquipmentId(equipmentId);
        Integer totalDuration = logMapper.sumDurationByEquipmentId(equipmentId);
        Integer issueCount = logMapper.countIssueByEquipmentId(equipmentId);

        stats.put("usageCount", usageCount != null ? usageCount : 0);
        stats.put("totalDurationMinutes", totalDuration != null ? totalDuration : 0);
        stats.put("totalDurationHours", totalDuration != null ? Math.round(totalDuration / 60.0 * 10) / 10.0 : 0);
        stats.put("issueCount", issueCount != null ? issueCount : 0);
        
        // 计算平均使用时长
        if (usageCount != null && usageCount > 0 && totalDuration != null) {
            stats.put("avgDurationMinutes", Math.round(totalDuration * 1.0 / usageCount));
        } else {
            stats.put("avgDurationMinutes", 0);
        }

        return stats;
    }

    @Override
    public List<EquipmentUsageLog> getEquipmentIssueLogs(Long equipmentId, Integer limit) {
        return logMapper.selectIssueLogs(equipmentId, limit != null ? limit : 5);
    }
}