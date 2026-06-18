package com.hjy.lab_project1.common.exception;

// 导入日志接口和工厂类（替代 @Slf4j 注解）
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.hjy.lab_project1.common.result.Result;
import com.hjy.lab_project1.common.result.ResultCode;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 *
 * 作用：统一捕获Controller层抛出的所有异常，包装成统一的Result格式返回。
 *
 * @RestControllerAdvice 注解说明：
 *   这是一个特殊的Controller，专门用来处理其他Controller抛出的异常。
 *   它不会处理正常的HTTP请求，只处理异常。
 *
 * 处理流程：
 *   Controller抛出异常 → GlobalExceptionHandler捕获 → 包装成Result → 返回给前端
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 手动创建日志对象（替代 @Slf4j 注解）
     *
     * 为什么不用 @Slf4j？
     *   因为IDEA的Lombok插件或注解处理配置有问题，导致编译时找不到 log 变量。
     *   手动创建 Logger 功能完全一样，只是多写两行代码。
     *
     * LoggerFactory.getLogger() 参数：
     *   传入当前类的 Class 对象，这样日志里会显示类名，方便定位问题。
     */
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理业务异常（BusinessException）
     *
     * 什么时候触发？
     *   当你在Service或Controller里写了：throw new BusinessException("xxx")
     *   或者：throw new BusinessException(2001, "该时段已被预约")
     *
     * 返回格式：
     *   { "code": 500, "message": "xxx", "data": null, "timestamp": ... }
     *   或
     *   { "code": 2001, "message": "该时段已被预约", "data": null, "timestamp": ... }
     *
     * 注意：这里用了 e.getCode()，所以 BusinessException 必须支持传状态码
     */
    @ExceptionHandler(BusinessException.class)
    public Result<String> handleBusinessException(BusinessException e) {
        // 如果有自定义状态码就返回自定义的，否则返回500
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常（BindException）
     *
     * 什么时候触发？
     *   当DTO里的 @NotBlank、@NotNull、@Min 等校验不通过时触发。
     *   例如：实验室名称为空、容量小于1、预约日期是过去日期等。
     *
     * 返回格式：
     *   { "code": 400, "message": "实验室名称不能为空", "data": null, "timestamp": ... }
     */
    @ExceptionHandler(BindException.class)
    public Result<String> handleBindException(BindException e) {
        // 获取第一个校验错误的信息（通常只有一个错误就够了）
        String message = e.getAllErrors().get(0).getDefaultMessage();

        // 用 log.warn() 记录警告日志（warn级别：不影响系统运行，但需要关注）
        // {} 是占位符，message 的值会填充进去，比字符串拼接更高效
        log.warn("参数校验失败：{}", message);

        return Result.error(ResultCode.PARAM_ERROR.getCode(), message);
    }

    /**
     * 处理权限不足异常（AccessDeniedException）
     *
     * 什么时候触发？
     *   当用户没有权限访问某个接口时，Spring Security 会抛出这个异常。
     *   例如：普通用户访问管理员接口。
     */
    @ExceptionHandler(AccessDeniedException.class)
    public Result<String> handleAccessDeniedException(AccessDeniedException e) {
        // 记录权限不足的日志（warn级别：可能是攻击或配置错误）
        log.warn("权限不足：{}", e.getMessage());

        return Result.error(403, "权限不足，无法访问");
    }

    /**
     * 处理其他所有未知异常
     *
     * 什么时候触发？
     *   上面三个方法都没捕获到的异常，比如空指针、数据库连接失败等。
     *
     * 注意：用 log.error() 记录日志，生产环境可以输出到文件。
     *       第二个参数 e 是异常对象，会打印完整的堆栈信息，方便排查问题。
     */
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        // 记录错误日志（error级别：系统出错，需要立即处理）
        // 第一个参数是日志消息，第二个参数是异常对象（会打印堆栈）
        log.error("系统异常：", e);

        return Result.error("系统异常，请联系管理员");
    }
}