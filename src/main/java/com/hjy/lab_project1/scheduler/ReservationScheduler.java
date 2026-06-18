package com.hjy.lab_project1.scheduler;

import com.hjy.lab_project1.entity.LabInfo;
import com.hjy.lab_project1.entity.LabReservationNew;
import com.hjy.lab_project1.mapper.LabInfoMapper;
import com.hjy.lab_project1.mapper.LabReservationNewMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 实验室预约定时任务调度器
 *
 * 功能说明：
 * 1. 每天凌晨2点自动刷新所有实验室的统计字段（currentPeople、todayReservationCount、usageRate）
 * 2. 每小时刷新一次当前人数（实时性要求较高）
 * 3. 每天凌晨3点自动取消过期未审核的预约
 *
 * 注意：本类不使用 Lombok，使用原生 SLF4J Logger
 *
 * @author hjy
 */
@Component
public class ReservationScheduler {

    // 手动创建 Logger，替代 Lombok 的 @Slf4j
    private static final Logger log = LoggerFactory.getLogger(ReservationScheduler.class);

    @Autowired
    private LabInfoMapper labInfoMapper;

    @Autowired
    private LabReservationNewMapper labReservationNewMapper;

    // ==================== 定时任务1：每天凌晨2点刷新全部统计 ====================

    /**
     * 每天凌晨2:00执行，刷新所有实验室的统计信息
     * cron = "秒 分 时 日 月 周"
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void refreshLabStatistics() {
        log.info("===== [定时任务] 开始刷新实验室统计信息 =====");

        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        LocalTime currentTime = now.toLocalTime();

        // 查询所有实验室
        List<LabInfo> labList = labInfoMapper.selectList(null);

        if (labList == null || labList.isEmpty()) {
            log.warn("未找到实验室数据，跳过统计刷新");
            return;
        }

        int updatedCount = 0;

        for (LabInfo lab : labList) {
            try {
                Long labId = lab.getLabId();

                // 1. 计算今日预约数量（PENDING + APPROVED）
                Integer todayCount = calculateTodayReservationCount(labId, today);

                // 2. 计算当前实验室内人数（进行中且已通过的预约人数总和）
                Integer currentPeople = calculateCurrentPeople(labId, today, currentTime);

                // 3. 计算近30天利用率
                Double usageRate = calculateUsageRate(labId, today);

                // 4. 更新 lab_info 表（只更新这3个字段，其他字段不变）
                LabInfo updateLab = new LabInfo();
                updateLab.setLabId(labId);
                updateLab.setTodayReservationCount(todayCount);
                updateLab.setCurrentPeople(currentPeople);
                updateLab.setUsageRate(usageRate);

                labInfoMapper.updateById(updateLab);
                updatedCount++;

                log.debug("实验室 [{}] 统计更新: 今日预约={}, 当前人数={}, 利用率={}%",
                        lab.getLabName(), todayCount, currentPeople,
                        usageRate != null ? String.format("%.2f", usageRate * 100) : "0.00");

            } catch (Exception e) {
                log.error("刷新实验室 [{}] 统计失败: {}", lab.getLabName(), e.getMessage(), e);
                // 单个实验室失败不影响其他实验室
            }
        }

        log.info("===== [定时任务] 实验室统计刷新完成，共更新 {} / {} 个实验室 =====",
                updatedCount, labList.size());
    }

    // ==================== 定时任务2：每小时刷新当前人数 ====================

    /**
     * 每小时的整点执行，刷新当前人数（实时性要求较高）
     * 如需更高实时性，可改为每5分钟："0 0/5 * * * ?"
     */
    @Scheduled(cron = "0 0 * * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void refreshCurrentPeople() {
        log.debug("[定时任务] 开始刷新实验室当前人数...");

        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        LocalTime currentTime = now.toLocalTime();

        List<LabInfo> labList = labInfoMapper.selectList(null);
        if (labList == null) return;

        for (LabInfo lab : labList) {
            try {
                Integer currentPeople = calculateCurrentPeople(lab.getLabId(), today, currentTime);

                LabInfo updateLab = new LabInfo();
                updateLab.setLabId(lab.getLabId());
                updateLab.setCurrentPeople(currentPeople);

                labInfoMapper.updateById(updateLab);

            } catch (Exception e) {
                log.error("刷新实验室 [{}] 当前人数失败", lab.getLabName(), e);
            }
        }

        log.debug("[定时任务] 实验室当前人数刷新完成");
    }

    // ==================== 定时任务3：自动取消过期预约 ====================

    /**
     * 每天凌晨3:00执行，自动取消过期未审核的预约
     * 过期定义：预约日期 < 今天，且状态仍为 PENDING
     */
    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void autoCancelExpiredReservations() {
        log.info("===== [定时任务] 开始清理过期未审核的预约 =====");

        LocalDate today = LocalDate.now();

        // 查询预约日期 < 今天，且状态为 PENDING 的预约
        QueryWrapper<LabReservationNew> wrapper = new QueryWrapper<>();
        wrapper.eq("status", "PENDING")
                .lt("reservation_date", today);

        List<LabReservationNew> expiredList = labReservationNewMapper.selectList(wrapper);

        if (expiredList == null || expiredList.isEmpty()) {
            log.info("没有过期待审核的预约");
            return;
        }

        int cancelledCount = 0;
        for (LabReservationNew reservation : expiredList) {
            try {
                reservation.setStatus("CANCELLED");
                reservation.setReviewRemark("系统自动取消：预约时间已过期");
                reservation.setUpdateTime(LocalDateTime.now());
                // 注意：reviewTime 字段数据库中不存在，不设置，避免报错

                labReservationNewMapper.updateById(reservation);
                cancelledCount++;

                log.debug("自动取消预约 [ID={}]，实验室: {}",
                        reservation.getReservationId(), reservation.getLabName());

            } catch (Exception e) {
                log.error("自动取消预约 [ID={}] 失败", reservation.getReservationId(), e);
            }
        }

        log.info("===== [定时任务] 自动取消过期预约完成，共取消 {} 条 =====", cancelledCount);
    }

    // ==================== 私有计算方法 ====================

    /**
     * 计算指定实验室今日的预约数量
     *
     * 统计范围：今天 + 状态为 PENDING 或 APPROVED
     * 不统计：REJECTED（已拒绝）、CANCELLED（已取消）、COMPLETED（已完成）
     *
     * @param labId 实验室ID
     * @param today 今日日期
     * @return 今日有效预约数量
     */
    private Integer calculateTodayReservationCount(Long labId, LocalDate today) {
        QueryWrapper<LabReservationNew> wrapper = new QueryWrapper<>();
        wrapper.eq("lab_id", labId)
                .eq("reservation_date", today)
                .in("status", "PENDING", "APPROVED");

        Long count = labReservationNewMapper.selectCount(wrapper);
        return count != null ? count.intValue() : 0;
    }

    /**
     * 计算指定实验室当前进行中的人数
     *
     * 判断条件（同时满足）：
     * 1. 预约日期 = 今天
     * 2. 状态 = APPROVED（已通过）
     * 3. 当前时间在 [start_time, end_time] 区间内
     * 4. 将所有满足条件的预约的 people_count 求和
     *
     * 注意：peopleCount 可能为 null，此时按 1 人计算
     *
     * @param labId 实验室ID
     * @param today 今日日期
     * @param currentTime 当前时间
     * @return 当前实验室内总人数
     */
    private Integer calculateCurrentPeople(Long labId, LocalDate today, LocalTime currentTime) {
        QueryWrapper<LabReservationNew> wrapper = new QueryWrapper<>();
        wrapper.eq("lab_id", labId)
                .eq("reservation_date", today)
                .eq("status", "APPROVED")
                .le("start_time", currentTime)   // 已经开始
                .ge("end_time", currentTime);     // 尚未结束

        List<LabReservationNew> activeList = labReservationNewMapper.selectList(wrapper);

        if (activeList == null || activeList.isEmpty()) {
            return 0;
        }

        // peopleCount 为 null 时默认按 1 人计算
        return activeList.stream()
                .mapToInt(r -> r.getPeopleCount() != null ? r.getPeopleCount() : 1)
                .sum();
    }

    /**
     * 计算指定实验室近30天的利用率
     *
     * 公式：
     *   usageRate = 近30天已预约总时长 / 近30天可预约总时长
     *
     * 参数说明：
     * - 近30天：从今天往前推29天，共30天（含今天）
     * - 已预约总时长：所有 APPROVED 状态的预约的 (end_time - start_time) 之和
     * - 可预约总时长：30天 × 每天12小时（8:00-20:00）
     *   如需精确计算，可从 lab_info.open_time 解析实际开放时间
     *
     * @param labId 实验室ID
     * @param today 今日日期
     * @return 利用率（0.0 ~ 1.0），超过1.0按1.0计算
     */
    private Double calculateUsageRate(Long labId, LocalDate today) {
        // 近30天日期范围：[today-29, today]
        LocalDate startDate = today.minusDays(29);

        // 查询近30天内所有已通过的预约
        QueryWrapper<LabReservationNew> wrapper = new QueryWrapper<>();
        wrapper.eq("lab_id", labId)
                .eq("status", "APPROVED")
                .ge("reservation_date", startDate)
                .le("reservation_date", today);

        List<LabReservationNew> reservations = labReservationNewMapper.selectList(wrapper);

        if (reservations == null || reservations.isEmpty()) {
            return 0.0;
        }

        // 计算已预约总分钟数
        long reservedMinutes = 0;
        for (LabReservationNew r : reservations) {
            LocalTime start = r.getStartTime();
            LocalTime end = r.getEndTime();

            if (start != null && end != null && end.isAfter(start)) {
                long minutes = java.time.Duration.between(start, end).toMinutes();
                reservedMinutes += minutes;
            }
        }

        // 可预约总时长：30天 × 12小时/天 = 21600分钟
        // 注：每天按12小时计算，可根据 lab_info.open_time 调整
        long totalAvailableMinutes = 30L * 12 * 60;

        if (totalAvailableMinutes <= 0) {
            return 0.0;
        }

        double rate = (double) reservedMinutes / totalAvailableMinutes;

        // 利用率上限为 100%
        return Math.min(rate, 1.0);
    }
}