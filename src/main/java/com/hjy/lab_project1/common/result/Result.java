package com.hjy.lab_project1.common.result;

/**
 * 统一返回结果包装类
 *
 * 作用：所有Controller接口返回的数据都包装成这个格式
 *
 * 返回格式示例：
 * {
 *   "code": 200,
 *   "message": "操作成功",
 *   "data": { ...具体数据... },
 *   "timestamp": 1718456789012
 * }
 *
 * @param <T> 返回数据的类型
 */
// 去掉 @Data，手动写 getter/setter
public class Result<T> {

    private int code;           // 状态码：200成功，500错误，其他见ResultCode枚举
    private String message;     // 消息文字
    private T data;             // 具体数据（泛型，任意类型）
    private Long timestamp;     // 时间戳（毫秒，记录响应时间）

    // ========== 手动添加 getter 和 setter ==========

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    // ========== 成功响应 ==========

    /**
     * 成功响应（带数据）
     * 用法：return Result.success(user);
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    /**
     * 成功响应（不带数据）
     * 用法：return Result.success();
     */
    public static <T> Result<T> success() {
        return success(null);
    }

    /**
     * 成功响应（自定义消息+数据）
     * 用法：return Result.success("添加成功", user);
     */
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    /**
     * 成功响应（只带自定义消息，无数据）
     * 用法：return Result.successMessage("设备添加成功");
     */
    public static <T> Result<T> successMessage(String message) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    // ========== 错误响应 ==========

    /**
     * 错误响应（自定义消息，默认code=500）
     * 用法：return Result.error("系统繁忙");
     */
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    /**
     * 错误响应（自定义状态码和消息）
     * 用法：return Result.error(1001, "实验室不存在");
     */
    public static <T> Result<T> error(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    /**
     * 错误响应（使用ResultCode枚举）
     * 用法：return Result.error(ResultCode.LAB_NOT_FOUND);
     */
    public static <T> Result<T> error(ResultCode resultCode) {
        Result<T> result = new Result<>();
        result.setCode(resultCode.getCode());
        result.setMessage(resultCode.getMessage());
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
}