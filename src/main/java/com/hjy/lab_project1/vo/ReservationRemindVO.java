package com.hjy.lab_project1.vo;

import java.time.LocalTime;

/**
 * 预约提醒 VO
 */
public class ReservationRemindVO {

    private Long reservationId;
    private String labName;
    private String reservationDate;
    private LocalTime startTime;   // ✅ 修改：String → LocalTime
    private LocalTime endTime;     // ✅ 修改：String → LocalTime
    private String purpose;
    private Integer minutesBefore;
    private String message;

    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public String getLabName() {
        return labName;
    }

    public void setLabName(String labName) {
        this.labName = labName;
    }

    public String getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(String reservationDate) {
        this.reservationDate = reservationDate;
    }

    public LocalTime getStartTime() {           // ✅ 返回类型改为 LocalTime
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {  // ✅ 参数类型改为 LocalTime
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {             // ✅ 返回类型改为 LocalTime
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {  // ✅ 参数类型改为 LocalTime
        this.endTime = endTime;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public Integer getMinutesBefore() {
        return minutesBefore;
    }

    public void setMinutesBefore(Integer minutesBefore) {
        this.minutesBefore = minutesBefore;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}