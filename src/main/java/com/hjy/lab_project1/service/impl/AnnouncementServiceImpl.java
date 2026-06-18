package com.hjy.lab_project1.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjy.lab_project1.common.result.PageResult;
import com.hjy.lab_project1.entity.Announcement;
import com.hjy.lab_project1.mapper.AnnouncementMapper;
import com.hjy.lab_project1.service.AnnouncementService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {

    @Override
    public PageResult<Announcement> getAnnouncementPage(Integer pageNum, Integer pageSize, String keyword, String type, Integer status) {
        Page<Announcement> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Announcement> queryWrapper = new QueryWrapper<>();
        
        // 只查询已发布的公告
        queryWrapper.eq("status", 1);
        
        // 关键词搜索（标题）
        if (StringUtils.hasText(keyword)) {
            queryWrapper.like("title", keyword);
        }
        
        // 类型筛选
        if (StringUtils.hasText(type)) {
            queryWrapper.eq("type", type);
        }
        
        // 状态筛选
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        // 按置顶降序，创建时间降序
        queryWrapper.orderByDesc("is_top").orderByDesc("create_time");
        
        Page<Announcement> result = this.page(page, queryWrapper);
        return new PageResult<>(result.getRecords(), result.getTotal());
    }

    @Override
    public List<Announcement> getLatestAnnouncements(Integer limit) {
        QueryWrapper<Announcement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                    .orderByDesc("is_top")
                    .orderByDesc("create_time")
                    .last("LIMIT " + limit);
        return this.list(queryWrapper);
    }

    @Override
    public Announcement getAnnouncementById(Long id) {
        return this.getById(id);
    }

    @Override
    public boolean publishAnnouncement(Announcement announcement, Long publisherId, String publisherName) {
        announcement.setPublisherId(publisherId);
        announcement.setPublisherName(publisherName);
        announcement.setStatus(1);  // 发布状态
        announcement.setPublishTime(LocalDateTime.now());
        announcement.setCreateTime(LocalDateTime.now());
        announcement.setUpdateTime(LocalDateTime.now());
        if (announcement.getIsTop() == null) {
            announcement.setIsTop(0);
        }
        return this.save(announcement);
    }

    @Override
    public boolean updateAnnouncement(Announcement announcement) {
        announcement.setUpdateTime(LocalDateTime.now());
        return this.updateById(announcement);
    }

    @Override
    public boolean deleteAnnouncement(Long id) {
        return this.removeById(id);
    }

    @Override
    public boolean toggleTop(Long id, Integer isTop) {
        Announcement announcement = this.getById(id);
        if (announcement == null) {
            return false;
        }
        announcement.setIsTop(isTop);
        announcement.setUpdateTime(LocalDateTime.now());
        return this.updateById(announcement);
    }

    @Override
    public boolean toggleStatus(Long id, Integer status) {
        Announcement announcement = this.getById(id);
        if (announcement == null) {
            return false;
        }
        announcement.setStatus(status);
        announcement.setUpdateTime(LocalDateTime.now());
        return this.updateById(announcement);
    }
}
