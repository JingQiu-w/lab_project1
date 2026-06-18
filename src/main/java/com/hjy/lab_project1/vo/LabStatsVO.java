package com.hjy.lab_project1.vo;

/**
 * 实验室统计信息 VO
 */
public class LabStatsVO {

    private Long totalLabs;
    private Long openLabs;
    private Long totalCapacity;
    private Long todayReservations;
    private Long pendingReviews;
    private Long totalEquipment;
    private Long expiredEquipment;
    private Double avgUsageRate;

    public Long getTotalLabs() {
        return totalLabs;
    }

    public void setTotalLabs(Long totalLabs) {
        this.totalLabs = totalLabs;
    }

    public Long getOpenLabs() {
        return openLabs;
    }

    public void setOpenLabs(Long openLabs) {
        this.openLabs = openLabs;
    }

    public Long getTotalCapacity() {
        return totalCapacity;
    }

    public void setTotalCapacity(Long totalCapacity) {
        this.totalCapacity = totalCapacity;
    }

    public Long getTodayReservations() {
        return todayReservations;
    }

    public void setTodayReservations(Long todayReservations) {
        this.todayReservations = todayReservations;
    }

    public Long getPendingReviews() {
        return pendingReviews;
    }

    public void setPendingReviews(Long pendingReviews) {
        this.pendingReviews = pendingReviews;
    }

    public Long getTotalEquipment() {
        return totalEquipment;
    }

    public void setTotalEquipment(Long totalEquipment) {
        this.totalEquipment = totalEquipment;
    }

    public Long getExpiredEquipment() {
        return expiredEquipment;
    }

    public void setExpiredEquipment(Long expiredEquipment) {
        this.expiredEquipment = expiredEquipment;
    }

    public Double getAvgUsageRate() {
        return avgUsageRate;
    }

    public void setAvgUsageRate(Double avgUsageRate) {
        this.avgUsageRate = avgUsageRate;
    }
}