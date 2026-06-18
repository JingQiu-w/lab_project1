package com.hjy.lab_project1.controller;

import com.hjy.lab_project1.common.result.Result;
import com.hjy.lab_project1.entity.SysUser;
import com.hjy.lab_project1.service.SysUserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final SysUserService sysUserService;

    // 合法角色列表
    private static final List<String> VALID_ROLES = Arrays.asList(
            "ADMIN", "LAB_ADMIN", "TEACHER", "STUDENT", "REPAIR"
    );

    public AdminController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    @GetMapping("/users")
    public Result<List<SysUser>> getAllUsers() {
        return Result.success(sysUserService.findAll());
    }

    @PostMapping("/users")
    public Result<String> addUser(@RequestBody SysUser user) {
        // 校验用户名
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (sysUserService.findByUsername(user.getUsername()) != null) {
            return Result.error("用户名已存在");
        }
        // 校验角色
        if (user.getRole() == null || !VALID_ROLES.contains(user.getRole())) {
            return Result.error("角色不合法，可选：ADMIN, LAB_ADMIN, TEACHER, STUDENT, REPAIR");
        }
        // 加密密码
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            return Result.error("密码不能为空");
        }
        user.setStatus(1);

        boolean success = sysUserService.addUser(user);
        return success ? Result.success("添加成功") : Result.error("添加失败");
    }

    @PutMapping("/users/{id}")
    public Result<String> updateUser(@PathVariable Long id, @RequestBody SysUser user) {
        SysUser existing = sysUserService.findById(id);
        if (existing == null) {
            return Result.error("用户不存在");
        }
        // 校验角色
        if (user.getRole() != null && !VALID_ROLES.contains(user.getRole())) {
            return Result.error("角色不合法");
        }
        // 不通过此接口更新密码（密码更新用单独接口）
        user.setPassword(null);
        user.setUserId(id);

        boolean success = sysUserService.updateUser(user);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }

    @DeleteMapping("/users/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        SysUser existing = sysUserService.findById(id);
        if (existing == null) {
            return Result.error("用户不存在");
        }
        // 不能删除自己
        // TODO: 从 SecurityContext 获取当前用户ID比对

        boolean success = sysUserService.deleteUser(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    @GetMapping("/users/search")
    public Result<List<SysUser>> searchUsers(@RequestParam String keyword) {
        return Result.success(sysUserService.findByKeyword(keyword));
    }

    /**
     * 管理员重置任意用户密码
     *
     * POST /api/admin/users/{id}/reset-password
     * Body: { "newPassword": "新密码" }
     *
     * 注意：不能通过此接口重置自己的密码（防止误操作把自己锁出系统）
     */
    @PostMapping("/users/{id}/reset-password")
    public Result<String> resetUserPassword(@PathVariable Long id,
                                            @RequestBody ResetPasswordRequest request) {
        if (request == null || request.getNewPassword() == null
                || request.getNewPassword().trim().isEmpty()) {
            return Result.error("新密码不能为空");
        }
        if (request.getNewPassword().length() < 6) {
            return Result.error("新密码长度不能少于6位");
        }

        SysUser target = sysUserService.findById(id);
        if (target == null) {
            return Result.error("用户不存在");
        }

        // 获取当前登录用户名
        org.springframework.security.core.Authentication auth =
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && target.getUsername().equals(auth.getName())) {
            return Result.error("不能通过此接口重置自己的密码，请使用个人设置中的修改密码功能");
        }

        boolean ok = sysUserService.updatePassword(id, request.getNewPassword());
        return ok ? Result.success("已将用户 [" + target.getUsername() + "] 的密码重置") : Result.error("重置失败");
    }

    /**
     * 内部请求类
     */
    public static class ResetPasswordRequest {
        private String newPassword;
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    }
}