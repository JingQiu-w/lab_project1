package com.hjy.lab_project1.service;

import com.hjy.lab_project1.common.result.PageResult;
import com.hjy.lab_project1.dto.ReservationQueryDTO;
import com.hjy.lab_project1.dto.ReservationReviewDTO;
import com.hjy.lab_project1.dto.ReservationSaveDTO;
import com.hjy.lab_project1.entity.LabReservationNew;
import com.hjy.lab_project1.vo.ReservationRemindVO;
import com.hjy.lab_project1.vo.TimeSlotVO;

import java.time.LocalDate;
import java.util.List;

public interface LabReservationService {
    void createReservation(ReservationSaveDTO dto, Long userId, String userName);
    void updateReservation(ReservationSaveDTO dto, Long userId);
    void cancelReservation(Long reservationId, Long userId);
    void reviewReservation(ReservationReviewDTO dto, Long reviewerId, String reviewerName);
    LabReservationNew getReservationById(Long id);
    PageResult<LabReservationNew> getReservationList(ReservationQueryDTO query);
    List<ReservationRemindVO> getTodayReminders(Long userId);
    List<LabReservationNew> getConflictReservations(Long labId, LocalDate date);

    // ========== 新增创新功能 ==========
    List<TimeSlotVO> getTimeLine(Long labId, LocalDate date);  // 时间段占用情况
    List<String> recommendTimeSlots(Long labId, LocalDate date, Integer durationHours);  // 智能推荐
    void completeReservation(Long reservationId, Long userId);  // 确认使用完成
}