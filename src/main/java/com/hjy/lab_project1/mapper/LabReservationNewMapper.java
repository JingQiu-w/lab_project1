package com.hjy.lab_project1.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjy.lab_project1.entity.LabReservationNew;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 实验室预约（新版）Mapper接口
 * 对应数据库表：lab_reservation_new
 *
 * 继承 BaseMapper<LabReservationNew> 即可获得常用 CRUD 方法：
 * - insert(T entity)          插入
 * - deleteById(Serializable id) 根据ID删除
 * - updateById(T entity)      根据ID更新
 * - selectById(Serializable id) 根据ID查询
 * - selectList(Wrapper<T> queryWrapper) 条件查询列表
 * - selectCount(Wrapper<T> queryWrapper) 条件查询数量
 */
@Mapper
public interface LabReservationNewMapper extends BaseMapper<LabReservationNew> {
    // 如有复杂 SQL，可在此定义自定义方法，并在 XML 中实现
    /**
     * 统计待审核的预约数量
     */
    @Select("SELECT COUNT(*) FROM lab_reservation_new WHERE status = 'PENDING'")
    int countPending();
}