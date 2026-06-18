package com.hjy.lab_project1.common.result;
/**
 * 统一返回状态码枚举
 *
 * 作用：定义项目中所有接口可能返回的状态码和对应的消息
 *
 * 状态码规则：
 *   200   - 通用成功
 *   400   - 参数错误
 *   401   - 未登录
 *   403   - 权限不足
 *   404   - 资源不存在
 *   500   - 通用错误
 *   1000+ - 实验室相关业务
 *   2000+ - 预约相关业务
 *   3000+ - 设备相关业务
 */
public enum ResultCode {

    // ========== 通用状态码（你原来的）==========
    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权，请重新登录"),
    FORBIDDEN(403, "拒绝访问"),
    NOT_FOUND(404, "资源不存在"),

    // ========== 实验室相关 (1000-1999) ==========
    LAB_NOT_FOUND(1001, "实验室不存在"),
    LAB_NAME_EXISTS(1002, "实验室名称已存在"),
    LAB_CODE_EXISTS(1003, "实验室编号已存在"),
    LAB_CAPACITY_FULL(1004, "实验室容量已满"),
    LAB_NOT_OPEN(1005, "实验室未开放"),

    // ========== 预约相关 (2000-2999) ==========
    RESERVATION_CONFLICT(2001, "该时段已被预约"),
    RESERVATION_NOT_FOUND(2002, "预约记录不存在"),
    RESERVATION_TIME_INVALID(2003, "预约时间无效"),
    RESERVATION_TOO_EARLY(2004, "预约时间需提前至少2小时"),
    RESERVATION_TOO_LONG(2005, "单次预约时长不能超过8小时"),
    RESERVATION_WEEKLY_LIMIT(2006, "本周预约次数已达上限"),
    RESERVATION_BLACKLIST(2007, "您因违规已被限制预约"),

    // ========== 设备相关 (3000-3999) ==========
    EQUIPMENT_NOT_FOUND(3001, "设备不存在"),
    EQUIPMENT_BORROWED(3002, "设备已被借出"),
    EQUIPMENT_REPAIRING(3003, "设备维修中");

    // 状态码数字
    private final int code;
    // 状态码对应的消息文字
    private final String message;

    // 构造方法（枚举的构造方法是私有的，只能内部调用）
    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    // 获取状态码
    public int getCode() {
        return code;
    }

    // 获取消息
    public String getMessage() {
        return message;
    }
}