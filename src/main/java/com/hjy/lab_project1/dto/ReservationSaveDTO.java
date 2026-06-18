package com.hjy.lab_project1.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 预约提交 DTO
 */
public class ReservationSaveDTO {

    private Long reservationId;

    @NotNull(message = "实验室不能为空")
    private Long labId;

    // ✅ 新增：实验室名称（用于保存到预约记录）
    private String labName;

    @NotNull(message = "预约日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @FutureOrPresent(message = "预约日期不能是过去日期")
    private LocalDate reservationDate;

    @NotNull(message = "开始时间不能为空")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @NotNull(message = "结束时间不能为空")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;

    @NotBlank(message = "使用目的不能为空")
    @Size(max = 500, message = "使用目的最多500字")
    private String purpose;

    @NotNull(message = "人数不能为空")
    @Min(value = 1, message = "人数至少为1")
    @Max(value = 200, message = "人数不能超过200")
    private Integer peopleCount;

    @Size(max = 200, message = "课程名称最多200字")
    private String courseName;

    @Size(max = 500, message = "备注最多500字")
    private String remark;

    // ========== Getters and Setters ==========

    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public Long getLabId() {
        return labId;
    }

    public void setLabId(Long labId) {
        this.labId = labId;
    }

    // ✅ 新增 getter/setter
    public String getLabName() {
        return labName;
    }

    public void setLabName(String labName) {
        this.labName = labName;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public Integer getPeopleCount() {
        return peopleCount;
    }

    public void setPeopleCount(Integer peopleCount) {
        this.peopleCount = peopleCount;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}