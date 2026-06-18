package com.hjy.lab_project1.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalTime;

/**
 * 时间槽 VO - 用于展示实验室某日的时间段占用情况
 * 与 LabReservationNew 实体类时间类型保持一致（LocalTime）
 * JSON 序列化时自动格式化为 HH:mm 字符串
 */
public class TimeSlotVO {

    /** 时间段开始时间（JSON 输出格式：08:00） */
    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    /** 时间段结束时间（JSON 输出格式：08:30） */
    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;

    /** 状态：FREE-空闲 / OCCUPIED-已占用 / PENDING-待审核 */
    private String status;

    /** 关联的预约ID（占用时才有值） */
    private String reservationId;

    /** 占用者姓名（占用时才有值） */
    private String userName;

    /** 使用目的（占用时才有值） */
    private String purpose;

    /** 使用人数（占用时才有值） */
    private Integer peopleCount;

    /** 是否被占用 */
    private Boolean occupied;

    /** 被谁占用 */
    private String occupiedBy;

    // ========== 构造方法 ==========

    public TimeSlotVO() {}

    public TimeSlotVO(LocalTime startTime, LocalTime endTime, String status) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    // ========== Getters and Setters ==========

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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

    public Boolean getOccupied() {
        return occupied;
    }

    public void setOccupied(Boolean occupied) {
        this.occupied = occupied;
    }

    public String getOccupiedBy() {
        return occupiedBy;
    }

    public void setOccupiedBy(String occupiedBy) {
        this.occupiedBy = occupiedBy;
    }

    // ========== 便捷方法：获取状态中文描述 ==========

    public String getStatusText() {
        if (Boolean.TRUE.equals(occupied)) return "已占用";
        if ("PENDING".equals(status)) return "待审核";
        return "空闲";
    }
}