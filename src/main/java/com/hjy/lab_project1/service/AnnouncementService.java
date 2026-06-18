package com.hjy.lab_project1.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjy.lab_project1.common.result.PageResult;
import com.hjy.lab_project1.entity.Announcement;
import java.util.List;

public interface AnnouncementService extends IService<Announcement> {
    
    /**
     * 分页查询公告列表
     */
    PageResult<Announcement> getAnnouncementPage(Integer pageNum, Integer pageSize, String keyword, String type, Integer status);
    
    /**
     * 获取最新公告（用于首页展示）
     */
    List<Announcement> getLatestAnnouncements(Integer limit);
    
    /**
     * 获取公告详情
     */
    Announcement getAnnouncementById(Long id);
    
    /**
     * 发布公告
     */
    boolean publishAnnouncement(Announcement announcement, Long publisherId, String publisherName);
    
    /**
     * 更新公告
     */
    boolean updateAnnouncement(Announcement announcement);
    
    /**
     * 删除公告
     */
    boolean deleteAnnouncement(Long id);
    
    /**
     * 置顶/取消置顶公告
     */
    boolean toggleTop(Long id, Integer isTop);
    
    /**
     * 发布/下架公告
     */
    boolean toggleStatus(Long id, Integer status);
}
