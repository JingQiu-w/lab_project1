// src/main/java/com/hjy/lab_project1/service/impl/SysUserServiceImpl.java
package com.hjy.lab_project1.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hjy.lab_project1.entity.SysUser;
import com.hjy.lab_project1.mapper.SysUserMapper;
import com.hjy.lab_project1.service.SysUserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    public SysUserServiceImpl(SysUserMapper sysUserMapper, PasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public SysUser findByUsername(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        return sysUserMapper.selectOne(wrapper);
    }

    @Override
    public SysUser findById(Long id) {
        return sysUserMapper.selectById(id);
    }

    @Override
    public List<SysUser> findAll() {
        return sysUserMapper.selectList(null);
    }

    @Override
    public List<SysUser> findByKeyword(String keyword) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(SysUser::getUsername, keyword)
                .or()
                .like(SysUser::getRealName, keyword);
        return sysUserMapper.selectList(wrapper);
    }

    @Override
    public boolean addUser(SysUser user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return sysUserMapper.insert(user) > 0;
    }

    @Override
    public boolean updateUser(SysUser user) {
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null); // 不更新密码
        }
        return sysUserMapper.updateById(user) > 0;
    }

    @Override
    public boolean deleteUser(Long id) {
        return sysUserMapper.deleteById(id) > 0;
    }

    @Override
    public boolean updatePassword(Long userId, String newPassword) {
        SysUser user = new SysUser();
        user.setUserId(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        return sysUserMapper.updateById(user) > 0;
    }
}