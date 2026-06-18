package com.hjy.lab_project1.service.impl;

import com.hjy.lab_project1.common.result.PageResult;
import com.hjy.lab_project1.dto.ReservationQueryDTO;
import com.hjy.lab_project1.dto.ReservationReviewDTO;
import com.hjy.lab_project1.dto.ReservationSaveDTO;
import com.hjy.lab_project1.entity.LabInfo;
import com.hjy.lab_project1.entity.LabReservationNew;
import com.hjy.lab_project1.mapper.LabInfoMapper;
import com.hjy.lab_project1.mapper.LabReservationMapper;
import com.hjy.lab_project1.mapper.SysUserMapper;  // ✅ 新增：用于查询用户名
import com.hjy.lab_project1.service.LabReservationService;
import com.hjy.lab_project1.vo.ReservationRemindVO;
import com.hjy.lab_project1.vo.TimeSlotVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class LabReservationServiceImpl implements LabReservationService {

    private final LabReservationMapper reservationMapper;
    private final LabInfoMapper labInfoMapper;
    private final SysUserMapper sysUserMapper;  // ✅ 新增：查询用户信息

    public LabReservationServiceImpl(LabReservationMapper reservationMapper,
                                     LabInfoMapper labInfoMapper,
                                     SysUserMapper sysUserMapper) {  // ✅ 新增参数
        this.reservationMapper = reservationMapper;
        this.labInfoMapper = labInfoMapper;
        this.sysUserMapper = sysUserMapper;  // ✅ 新增
    }

    /**
     * 【修复说明】
     * 原问题：如果 userName 为null，数据库中 user_name 字段为空，导致前端显示"未知"
     * 修复：如果 userName 为null，根据 userId 查询数据库获取真实姓名
     */
    private String resolveUserName(Long userId, String userName) {
        if (userName != null && !userName.trim().isEmpty()) {
            return userName;
        }
        // 根据userId查询真实姓名
        var user = sysUserMapper.selectById(userId);
        if (user != null) {
            return user.getRealName() != null ? user.getRealName() : user.getUsername();
        }
        return "用户" + userId;  // 最后兜底，不再显示"未知"
    }

    @Override
    @Transactional
    public void createReservation(ReservationSaveDTO dto, Long userId, String userName) {
        // 1. 检查实验室是否存在且开放
        LabInfo lab = labInfoMapper.selectById(dto.getLabId());
        if (lab == null) {
            throw new RuntimeException("实验室不存在");
        }
        if (lab.getStatus() != 1) {
            throw new RuntimeException("该实验室已停用，无法预约");
        }

        // 2. 检查时间合法性
        if (dto.getEndTime().isBefore(dto.getStartTime()) ||
                dto.getEndTime().equals(dto.getStartTime())) {
            throw new RuntimeException("结束时间必须晚于开始时间");
        }

        // 3. 计算时长
        Duration duration = Duration.between(dto.getStartTime(), dto.getEndTime());
        double hours = duration.toMinutes() / 60.0;

        // 4. 检查冲突（核心创新点：冲突检测）
        List<LabReservationNew> conflicts = reservationMapper.selectConflictReservations(
                dto.getLabId(), dto.getReservationDate());

        for (LabReservationNew exist : conflicts) {
            // 时间重叠判断
            if (isTimeOverlap(dto.getStartTime(), dto.getEndTime(),
                    exist.getStartTime(), exist.getEndTime())) {
                throw new RuntimeException("该时段已被预约（" + exist.getStartTime() + "-" +
                        exist.getEndTime() + "），请选择其他时间");
            }
        }

        // 5. 创建预约
        LabReservationNew reservation = new LabReservationNew();
        reservation.setLabId(dto.getLabId());
        reservation.setLabName(lab.getLabName());
        reservation.setReservationDate(dto.getReservationDate());
        reservation.setStartTime(dto.getStartTime());
        reservation.setEndTime(dto.getEndTime());
        // ✅ durationHours 标记为 @TableField(exist = false)，不写入数据库，仅业务使用
        reservation.setDurationHours(hours);
        reservation.setPurpose(dto.getPurpose());
        reservation.setPeopleCount(dto.getPeopleCount());
        reservation.setCourseName(dto.getCourseName());
        reservation.setRemark(dto.getRemark());
        reservation.setUserId(userId);
        // ✅ 修复：确保 userName 不为空
        reservation.setUserName(resolveUserName(userId, userName));
        reservation.setStatus("PENDING");
        // ✅ conflict 标记为 @TableField(exist = false)，不写入数据库
        reservation.setConflict(false);

        reservationMapper.insertNew(reservation);
    }

    @Override
    @Transactional
    public void updateReservation(ReservationSaveDTO dto, Long userId) {
        LabReservationNew reservation = reservationMapper.selectNewById(dto.getReservationId());
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new RuntimeException("无权修改此预约");
        }
        // 只能修改待审核或已驳回的预约
        if (!"PENDING".equals(reservation.getStatus()) && !"REJECTED".equals(reservation.getStatus())) {
            throw new RuntimeException("该预约状态不允许修改");
        }

        // 重新检查冲突（排除自己）
        List<LabReservationNew> conflicts = reservationMapper.selectConflictReservations(
                dto.getLabId(), dto.getReservationDate());
        for (LabReservationNew exist : conflicts) {
            if (!exist.getReservationId().equals(dto.getReservationId()) &&
                    isTimeOverlap(dto.getStartTime(), dto.getEndTime(),
                            exist.getStartTime(), exist.getEndTime())) {
                throw new RuntimeException("该时段已被预约，请选择其他时间");
            }
        }

        reservation.setLabId(dto.getLabId());
        reservation.setLabName(dto.getLabName());
        reservation.setReservationDate(dto.getReservationDate());
        reservation.setStartTime(dto.getStartTime());
        reservation.setEndTime(dto.getEndTime());
        Duration duration = Duration.between(dto.getStartTime(), dto.getEndTime());
        reservation.setDurationHours(duration.toMinutes() / 60.0);
        reservation.setPurpose(dto.getPurpose());
        reservation.setPeopleCount(dto.getPeopleCount());
        reservation.setCourseName(dto.getCourseName());
        reservation.setRemark(dto.getRemark());
        reservation.setStatus("PENDING"); // 修改后重新审核

        reservationMapper.updateNewById(reservation);
    }

    @Override
    @Transactional
    public void cancelReservation(Long reservationId, Long userId) {
        LabReservationNew reservation = reservationMapper.selectNewById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new RuntimeException("无权取消此预约");
        }
        // 创新点：距离开始不足2小时取消记为违规（简单实现）
        LocalDateTime reservationStart = LocalDateTime.of(
                reservation.getReservationDate(), reservation.getStartTime());
        if (LocalDateTime.now().isAfter(reservationStart.minusHours(2))) {
            // 可以记录违规次数，这里简单处理
            System.out.println("警告：用户 " + userId + " 在预约开始前2小时内取消预约");
        }

        reservationMapper.updateStatusNew(reservationId, "CANCELLED");
    }

    /**
     * 【修复说明】
     * 原问题：审核时只更新 status，但 updateNewById 使用动态<set>，如果 reviewerId/reviewerName 为null可能不更新
     * 修复：确保 reviewer 信息正确设置，并添加日志
     */
    @Override
    @Transactional
    public void reviewReservation(ReservationReviewDTO dto, Long reviewerId, String reviewerName) {
        LabReservationNew reservation = reservationMapper.selectNewById(dto.getReservationId());
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        if (!"PENDING".equals(reservation.getStatus())) {
            throw new RuntimeException("该预约已审核，无需重复操作");
        }

        // ✅ 修复：确保 reviewerName 不为空
        String finalReviewerName = resolveUserName(reviewerId, reviewerName);

        reservation.setStatus(dto.getStatus());
        reservation.setReviewRemark(dto.getReviewRemark());
        reservation.setReviewerId(reviewerId);
        reservation.setReviewerName(finalReviewerName);
        reservation.setReviewTime(LocalDateTime.now());

        reservationMapper.updateNewById(reservation);
    }

    @Override
    public LabReservationNew getReservationById(Long id) {
        return reservationMapper.selectNewById(id);
    }

    @Override
    public PageResult<LabReservationNew> getReservationList(ReservationQueryDTO query) {
        List<LabReservationNew> list = reservationMapper.selectNewList(query);
        Long total = reservationMapper.selectNewCount(query);
        return PageResult.of(list, total, query.getPageNum(), query.getPageSize());
    }

    @Override
    public List<ReservationRemindVO> getTodayReminders(Long userId) {
        return reservationMapper.selectTodayReminders(userId);
    }

    @Override
    public List<LabReservationNew> getConflictReservations(Long labId, LocalDate date) {
        return reservationMapper.selectConflictReservations(labId, date);
    }

    // ========== 创新功能：时间段占用情况 ==========
    @Override
    public List<TimeSlotVO> getTimeLine(Long labId, LocalDate date) {
        List<LabReservationNew> reservations = reservationMapper.selectConflictReservations(labId, date);
        List<TimeSlotVO> timeSlots = new ArrayList<>();

        // 生成8:00-22:00的时间段，每30分钟一个
        LocalTime start = LocalTime.of(8, 0);
        LocalTime end = LocalTime.of(22, 0);

        while (start.isBefore(end)) {
            TimeSlotVO slot = new TimeSlotVO();
            slot.setStartTime(start);
            slot.setEndTime(start.plusMinutes(30));

            // 检查该时段是否被占用
            boolean occupied = false;
            String occupiedBy = null;
            for (LabReservationNew r : reservations) {
                if (isTimeOverlap(start, start.plusMinutes(30), r.getStartTime(), r.getEndTime())) {
                    occupied = true;
                    occupiedBy = r.getUserName();
                    break;
                }
            }
            slot.setOccupied(occupied);
            slot.setOccupiedBy(occupiedBy);

            timeSlots.add(slot);
            start = start.plusMinutes(30);
        }
        return timeSlots;
    }

    // ========== 创新功能：智能推荐时间段 ==========
    @Override
    public List<String> recommendTimeSlots(Long labId, LocalDate date, Integer durationHours) {
        List<LabReservationNew> reservations = reservationMapper.selectConflictReservations(labId, date);
        List<String> recommendations = new ArrayList<>();

        // 推荐策略：找连续空闲的时段
        LocalTime start = LocalTime.of(8, 0);
        LocalTime end = LocalTime.of(22, 0);
        int requiredMinutes = durationHours * 60;

        while (start.isBefore(end.minusMinutes(requiredMinutes))) {
            LocalTime slotEnd = start.plusMinutes(requiredMinutes);
            boolean isFree = true;

            for (LabReservationNew r : reservations) {
                if (isTimeOverlap(start, slotEnd, r.getStartTime(), r.getEndTime())) {
                    isFree = false;
                    break;
                }
            }

            if (isFree) {
                recommendations.add(start + " - " + slotEnd);
                // 只推荐前3个
                if (recommendations.size() >= 3) break;
            }
            start = start.plusMinutes(30); // 步进30分钟
        }

        return recommendations;
    }

    // ========== 创新功能：确认使用完成 ==========
    @Override
    @Transactional
    public void completeReservation(Long reservationId, Long userId) {
        LabReservationNew reservation = reservationMapper.selectNewById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此预约");
        }
        if (!"APPROVED".equals(reservation.getStatus())) {
            throw new RuntimeException("只有已通过的预约可以确认完成");
        }
        // 检查时间是否已过
        LocalDateTime endTime = LocalDateTime.of(reservation.getReservationDate(), reservation.getEndTime());
        if (LocalDateTime.now().isBefore(endTime)) {
            throw new RuntimeException("预约尚未结束，无法确认完成");
        }

        reservationMapper.updateStatusNew(reservationId, "COMPLETED");
    }

    // ========== 工具方法：时间重叠判断 ==========
    private boolean isTimeOverlap(LocalTime start1, LocalTime end1,
                                  LocalTime start2, LocalTime end2) {
        return start1.isBefore(end2) && end1.isAfter(start2);
    }
}