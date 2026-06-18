package com.hjy.lab_project1.vo;

import java.util.List;

/**
 * 实验室每日排班 VO
 */
public class DailyScheduleVO {

    private Long labId;
    private String labName;
    private String date;
    private Integer totalSlots;
    private Integer occupiedSlots;
    private List<TimeSlotVO> timeSlots;  // 修正：去掉多余的 <

    public Long getLabId() {
        return labId;
    }

    public void setLabId(Long labId) {
        this.labId = labId;
    }

    public String getLabName() {
        return labName;
    }

    public void setLabName(String labName) {
        this.labName = labName;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Integer getTotalSlots() {
        return totalSlots;
    }

    public void setTotalSlots(Integer totalSlots) {
        this.totalSlots = totalSlots;
    }

    public Integer getOccupiedSlots() {
        return occupiedSlots;
    }

    public void setOccupiedSlots(Integer occupiedSlots) {
        this.occupiedSlots = occupiedSlots;
    }

    public List<TimeSlotVO> getTimeSlots() {  // 修正：去掉多余的 <
        return timeSlots;
    }

    public void setTimeSlots(List<TimeSlotVO> timeSlots) {  // 修正：去掉多余的 <
        this.timeSlots = timeSlots;
    }
}