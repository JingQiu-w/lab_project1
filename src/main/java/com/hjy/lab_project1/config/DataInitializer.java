package com.hjy.lab_project1.config;

import com.hjy.lab_project1.entity.SysUser;
import com.hjy.lab_project1.service.SysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 启动时数据初始化器
 *
 * 用途：
 * 1. 重置 5 个测试账号的密码为 123456（BCrypt 是单向加密，无法解密明文）
 * 2. 可通过配置 application.yml 中的 lab.init.reset-passwords=false 关闭
 * 3. 可通过配置 lab.init.target-users 自定义要重置的用户名列表
 *
 * 设计原因：
 * 数据库里 5 个测试用户的密码是 BCrypt 加密的，无法反向解密。
 * 该类在项目首次启动时把这些用户的密码统一重置为 123456，方便测试登录。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final SysUserService sysUserService;

    @Value("${lab.init.reset-passwords:true}")
    private boolean resetPasswords;

    @Value("${lab.init.default-password:123456}")
    private String defaultPassword;

    public DataInitializer(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    @Override
    public void run(String... args) {
        if (!resetPasswords) {
            log.info("[DataInitializer] 已关闭密码重置功能（lab.init.reset-passwords=false）");
            return;
        }

        // 默认重置这5个测试用户
        List<String> targetUsers = Arrays.asList("admin", "lab_admin", "teacher", "student", "repair");

        log.info("============================================================");
        log.info("[DataInitializer] 开始重置测试账号密码 -> {}", defaultPassword);
        log.info("============================================================");

        int successCount = 0, skipCount = 0;
        for (String username : targetUsers) {
            SysUser user = sysUserService.findByUsername(username);
            if (user == null) {
                log.warn("  [跳过] 用户 {} 不存在", username);
                skipCount++;
                continue;
            }
            try {
                // updatePassword 内部已经会加密，直接传明文即可
                boolean ok = sysUserService.updatePassword(user.getUserId(), defaultPassword);
                if (ok) {
                    log.info("  [成功] 用户 {} ({} {}) 的密码已重置",
                            user.getUsername(), user.getRealName(), user.getRole());
                    successCount++;
                } else {
                    log.error("  [失败] 用户 {} 密码重置失败", username);
                }
            } catch (Exception e) {
                log.error("  [异常] 重置用户 {} 密码时出错: {}", username, e.getMessage());
            }
        }

        log.info("============================================================");
        log.info("[DataInitializer] 完成 - 成功: {}, 跳过: {}, 默认密码: {}",
                successCount, skipCount, defaultPassword);
        log.info("[DataInitializer] 登录地址: http://localhost:8081/login.html");
        log.info("============================================================");
    }
}
