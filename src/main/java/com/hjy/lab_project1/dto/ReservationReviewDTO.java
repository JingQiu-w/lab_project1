package com.hjy.lab_project1.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 预约审核 DTO
 *
 * 【修复说明】
 * 原问题：Controller中 @Valid 先校验DTO，此时 reservationId 为null，触发 @NotNull 报错"预约ID不能为空"
 * 修复：reservationId 从 URL PathVariable 获取，不在DTO中做@NotNull校验
 *      Controller会在 @Valid 之后手动 setReservationId()
 */
public class ReservationReviewDTO {

    // ❌ 原代码：@NotNull(message = "预约ID不能为空") — 导致校验失败
    // ✅ 修复：去掉 @NotNull，reservationId 由 Controller 从 URL 设置
    private Long reservationId;

    @NotBlank(message = "审核结果不能为空")
    private String status;

    private String reviewRemark;

    // ========== Getters and Setters ==========

    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReviewRemark() {
        return reviewRemark;
    }

    public void setReviewRemark(String reviewRemark) {
        this.reviewRemark = reviewRemark;
    }
}