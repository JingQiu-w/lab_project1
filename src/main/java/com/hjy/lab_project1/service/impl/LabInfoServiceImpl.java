package com.hjy.lab_project1.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjy.lab_project1.common.result.PageResult;
import com.hjy.lab_project1.entity.LabInfo;
import com.hjy.lab_project1.mapper.LabInfoMapper;
import com.hjy.lab_project1.mapper.LabReservationMapper;
import com.hjy.lab_project1.service.LabInfoService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LabInfoServiceImpl implements LabInfoService {

    private final LabInfoMapper labInfoMapper;
    private final LabReservationMapper reservationMapper;

    public LabInfoServiceImpl(LabInfoMapper labInfoMapper,
                              LabReservationMapper reservationMapper) {
        this.labInfoMapper = labInfoMapper;
        this.reservationMapper = reservationMapper;
    }

    @Override
    public List<LabInfo> getAllLabs() {
        return labInfoMapper.selectList(null);
    }

    @Override
    public List<LabInfo> getAllOpenLabs() {
        return labInfoMapper.selectOpenLabs();
    }

    @Override
    public LabInfo getLabById(Long id) {
        return labInfoMapper.selectById(id);
    }

    @Override
    public boolean addLab(LabInfo lab) {
        return labInfoMapper.insert(lab) > 0;
    }

    @Override
    public boolean updateLab(LabInfo lab) {
        return labInfoMapper.updateById(lab) > 0;
    }

    @Override
    public boolean deleteLab(Long id) {
        return labInfoMapper.deleteById(id) > 0;
    }

    @Override
    public List<LabInfo> searchLabs(String keyword, Integer status) {
        LambdaQueryWrapper<LabInfo> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(LabInfo::getLabName, keyword)
                    .or()
                    .like(LabInfo::getLabCode, keyword)
                    .or()
                    .like(LabInfo::getLocation, keyword));
        }
        if (status != null) {
            wrapper.eq(LabInfo::getStatus, status);
        }
        return labInfoMapper.selectList(wrapper);
    }

    // ========== 新增：分页查询 ==========
    @Override
    public PageResult<LabInfo> getLabPage(Integer pageNum, Integer pageSize,
                                           String keyword, Integer status) {
        Page<LabInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<LabInfo> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(LabInfo::getLabName, keyword)
                    .or()
                    .like(LabInfo::getLabCode, keyword)
                    .or()
                    .like(LabInfo::getLocation, keyword));
        }
        if (status != null) {
            wrapper.eq(LabInfo::getStatus, status);
        }

        Page<LabInfo> result = labInfoMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(),
                (int) result.getCurrent(), (int) result.getSize());
    }

    // ========== 新增：今日实时状态看板 ==========
    @Override
    public List<Map<String, Object>> getTodayStatus() {
        List<LabInfo> labs = getAllLabs();
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        for (LabInfo lab : labs) {
            Map<String, Object> map = new HashMap<>();
            map.put("labId", lab.getLabId());
            map.put("labName", lab.getLabName());
            map.put("labCode", lab.getLabCode());
            map.put("status", lab.getStatus());

            // 查询今日预约
            int todayCount = getTodayReservationCount(lab.getLabId());
            map.put("todayReservationCount", todayCount);

            // 判断当前是否在使用中
            boolean isInUse = reservationMapper.isLabInUseNow(lab.getLabId(), today, now);
            map.put("isInUse", isInUse);

            // 判断今日是否约满（简单逻辑：预约数 >= 5 认为约满）
            map.put("isFull", todayCount >= 5);

            // 实时状态标签
            String realTimeStatus;
            if (lab.getStatus() == 0) {
                realTimeStatus = "STOPPED";  // 停用
            } else if (isInUse) {
                realTimeStatus = "IN_USE";   // 使用中
            } else if (todayCount >= 5) {
                realTimeStatus = "FULL";     // 已约满
            } else {
                realTimeStatus = "FREE";     // 空闲
            }
            map.put("realTimeStatus", realTimeStatus);

            result.add(map);
        }
        return result;
    }

    // ========== 动态统计方法 ==========
    @Override
    public Integer getTodayReservationCount(Long labId) {
        return reservationMapper.countTodayReservations(labId, LocalDate.now());
    }

    @Override
    public Integer getCurrentPeopleCount(Long labId) {
        // 查询当前时间在该实验室的进行中预约人数
        return reservationMapper.countCurrentPeople(labId, LocalDate.now(), LocalTime.now());
    }

    @Override
    public Double getUsageRate(Long labId, Integer days) {
        // 计算近N天的使用率
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        Double usedHours = reservationMapper.sumUsedHours(labId, startDate, endDate);
        if (usedHours == null) usedHours = 0.0;

        // 假设每天开放14小时（8:00-22:00）
        double totalHours = days * 14.0;
        return Math.round((usedHours / totalHours) * 10000) / 100.0;  // 保留两位小数
    }

    @Override
    public Long countAll() {
        return labInfoMapper.selectCount(null);
    }

    @Override
    public Long countOpen() {
        return labInfoMapper.countOpenLabs();
    }
}