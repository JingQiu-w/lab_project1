package com.hjy.lab_project1.service;

import com.hjy.lab_project1.entity.SysUser;
import java.util.List;

public interface SysUserService {
    SysUser findByUsername(String username);
    SysUser findById(Long id);
    List<SysUser> findAll();
    List<SysUser> findByKeyword(String keyword);
    boolean addUser(SysUser user);
    boolean updateUser(SysUser user);
    boolean deleteUser(Long id);
    boolean updatePassword(Long userId, String newPassword);
}