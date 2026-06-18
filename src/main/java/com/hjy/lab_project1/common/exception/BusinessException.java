package com.hjy.lab_project1.common.exception;

import com.hjy.lab_project1.common.result.ResultCode;  // 导入ResultCode枚举

/**
 * 业务异常类
 *
 * 什么是业务异常？
 *   不是系统bug，而是业务规则不允许的操作。
 *   例如：预约时间冲突、实验室已满、权限不足等。
 *
 * 用法示例：
 *   throw new BusinessException("实验室不存在");           // 你原来的用法
 *   throw new BusinessException(2001, "该时段已被预约");    // 传状态码
 *   throw new BusinessException(ResultCode.LAB_NOT_FOUND);  // 传枚举（最方便）
 */
public class BusinessException extends RuntimeException {

    // 状态码（默认500，兼容你原来的用法）
    private Integer code;

    /**
     * 构造方法1：只传消息，状态码默认500
     * 例如：throw new BusinessException("操作失败");
     */
    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    /**
     * 构造方法2：传状态码和消息
     * 例如：throw new BusinessException(2001, "该时段已被预约");
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 构造方法3：直接传ResultCode枚举（最方便）
     * 例如：throw new BusinessException(ResultCode.RESERVATION_CONFLICT);
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    // 获取状态码
    public Integer getCode() {
        return code;
    }
}