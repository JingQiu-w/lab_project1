package com.hjy.lab_project1.mapper;

import com.hjy.lab_project1.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysUserMapper extends com.baomidou.mybatisplus.core.mapper.BaseMapper<SysUser> {

    // 如果已经有这个方法就不需要加
    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    SysUser selectByUsername(@Param("username") String username);
}