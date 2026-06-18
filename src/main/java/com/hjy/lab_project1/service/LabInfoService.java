package com.hjy.lab_project1.service;

import com.hjy.lab_project1.common.result.PageResult;
import com.hjy.lab_project1.entity.LabInfo;

import java.util.List;
import java.util.Map;

public interface LabInfoService {
    List<LabInfo> getAllLabs();
    List<LabInfo> getAllOpenLabs();
    LabInfo getLabById(Long id);
    boolean addLab(LabInfo lab);
    boolean updateLab(LabInfo lab);
    boolean deleteLab(Long id);
    List<LabInfo> searchLabs(String keyword, Integer status);

    // ========== 新增方法 ==========
    PageResult<LabInfo> getLabPage(Integer pageNum, Integer pageSize, String keyword, Integer status);
    List<Map<String, Object>> getTodayStatus();  // 今日实时状态看板
    Long countAll();
    Long countOpen();

    // ========== 动态统计（用于详情页）==========
    Integer getTodayReservationCount(Long labId);
    Integer getCurrentPeopleCount(Long labId);
    Double getUsageRate(Long labId, Integer days);
}