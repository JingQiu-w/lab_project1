package com.hjy.lab_project1.controller;

import com.hjy.lab_project1.common.result.PageResult;
import com.hjy.lab_project1.common.result.Result;
import com.hjy.lab_project1.dto.ReservationQueryDTO;
import com.hjy.lab_project1.dto.ReservationReviewDTO;
import com.hjy.lab_project1.dto.ReservationSaveDTO;
import com.hjy.lab_project1.entity.LabReservationNew;
import com.hjy.lab_project1.service.LabReservationService;
import com.hjy.lab_project1.vo.ReservationRemindVO;
import com.hjy.lab_project1.vo.TimeSlotVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservation")
public class LabReservationController {

    @Autowired
    private LabReservationService reservationService;

    private Long getCurrentUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("X-User-Id");
        if (userId == null) {
            throw new RuntimeException("用户未登录或登录已过期");
        }
        return Long.parseLong(userId.toString());
    }

    private String getCurrentUserName(HttpServletRequest request) {
        Object userName = request.getAttribute("X-User-Name");
        if (userName != null && !userName.toString().trim().isEmpty()) {
            return userName.toString();
        }
        Object userId = request.getAttribute("X-User-Id");
        if (userId != null) {
            return null;
        }
        throw new RuntimeException("无法获取用户信息");
    }

    // ========== 预约创建/修改/取消（教师和学生）==========

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('TEACHER','STUDENT')")
    public Result<Void> createReservation(
            @Valid @RequestBody ReservationSaveDTO dto,
            HttpServletRequest request) {
        reservationService.createReservation(dto,
                getCurrentUserId(request), getCurrentUserName(request));
        return Result.successMessage("预约提交成功，等待审核");
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('TEACHER','STUDENT')")
    public Result<Void> updateReservation(
            @Valid @RequestBody ReservationSaveDTO dto,
            HttpServletRequest request) {
        reservationService.updateReservation(dto, getCurrentUserId(request));
        return Result.successMessage("预约更新成功");
    }

    @PutMapping("/cancel/{reservationId}")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN','TEACHER','STUDENT')")
    public Result<Void> cancelReservation(
            @PathVariable Long reservationId,
            HttpServletRequest request) {
        reservationService.cancelReservation(reservationId, getCurrentUserId(request));
        return Result.successMessage("预约已取消");
    }

    // ========== 审核功能（管理员和实验室管理员）==========

    @PutMapping("/{reservationId}/review")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN')")
    public Result<Void> reviewReservation(
            @PathVariable Long reservationId,
            @Valid @RequestBody ReservationReviewDTO dto,
            HttpServletRequest request) {
        dto.setReservationId(reservationId);
        reservationService.reviewReservation(dto,
                getCurrentUserId(request), getCurrentUserName(request));
        return Result.successMessage("审核完成");
    }

    // ========== 查询功能（所有已认证用户）==========

    @GetMapping("/detail/{reservationId}")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN','TEACHER','STUDENT')")
    public Result<LabReservationNew> getReservationById(@PathVariable Long reservationId) {
        return Result.success(reservationService.getReservationById(reservationId));
    }

    @PostMapping("/list")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN','TEACHER','STUDENT')")
    public Result<PageResult<LabReservationNew>> getReservationList(
            @RequestBody ReservationQueryDTO queryDTO) {
        return Result.success(reservationService.getReservationList(queryDTO));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN','TEACHER','STUDENT')")
    public Result<PageResult<LabReservationNew>> getMyReservations(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        ReservationQueryDTO query = new ReservationQueryDTO();
        query.setUserId(getCurrentUserId(request));
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        return Result.success(reservationService.getReservationList(query));
    }

    // ========== 其他功能 ==========

    @GetMapping("/timeline")
    @PreAuthorize("hasAnyRole('TEACHER','STUDENT')")
    public Result<List<TimeSlotVO>> getTimeLine(
            @RequestParam Long labId,
            @RequestParam String date) {
        return Result.success(reservationService.getTimeLine(labId, LocalDate.parse(date)));
    }

    @GetMapping("/conflicts")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN','TEACHER','STUDENT')")
    public Result<List<LabReservationNew>> getConflictReservations(
            @RequestParam Long labId,
            @RequestParam String date) {
        return Result.success(reservationService.getConflictReservations(
                labId, LocalDate.parse(date)));
    }

    @GetMapping("/recommend")
    @PreAuthorize("hasAnyRole('TEACHER','STUDENT')")
    public Result<List<String>> recommendTimeSlots(
            @RequestParam Long labId,
            @RequestParam String date,
            @RequestParam Integer duration) {
        return Result.success(reservationService.recommendTimeSlots(
                labId, LocalDate.parse(date), duration));
    }

    @GetMapping("/todayReminders")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN','TEACHER','STUDENT')")
    public Result<List<ReservationRemindVO>> getTodayReminders(HttpServletRequest request) {
        return Result.success(reservationService.getTodayReminders(getCurrentUserId(request)));
    }

    @PutMapping("/complete/{reservationId}")
    @PreAuthorize("hasAnyRole('ADMIN','LAB_ADMIN','TEACHER','STUDENT')")
    public Result<Void> completeReservation(
            @PathVariable Long reservationId,
            HttpServletRequest request) {
        reservationService.completeReservation(reservationId, getCurrentUserId(request));
        return Result.successMessage("已确认使用完成");
    }
}