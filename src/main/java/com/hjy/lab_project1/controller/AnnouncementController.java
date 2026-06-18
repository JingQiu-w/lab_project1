package com.hjy.lab_project1.controller;

import com.hjy.lab_project1.common.result.PageResult;
import com.hjy.lab_project1.common.result.Result;
import com.hjy.lab_project1.entity.Announcement;
import com.hjy.lab_project1.service.AnnouncementService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    /**
     * 获取公告列表（分页）
     * 所有认证用户可访问
     */
    @GetMapping("/list")
    @PreAuthorize("isAuthenticated()")
    public Result<PageResult<Announcement>> getAnnouncementList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        return Result.success(announcementService.getAnnouncementPage(pageNum, pageSize, keyword, type, status));
    }

    /**
     * 获取最新公告（用于首页展示）
     */
    @GetMapping("/latest")
    @PreAuthorize("isAuthenticated()")
    public Result<List<Announcement>> getLatestAnnouncements(
            @RequestParam(defaultValue = "5") Integer limit) {
        return Result.success(announcementService.getLatestAnnouncements(limit));
    }

    /**
     * 获取公告详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Result<Announcement> getAnnouncementDetail(@PathVariable Long id) {
        Announcement announcement = announcementService.getAnnouncementById(id);
        if (announcement == null) {
            return Result.error("公告不存在");
        }
        return Result.success(announcement);
    }

    /**
     * 发布公告（管理员/实验室管理员）
     */
    @PostMapping("/publish")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_ADMIN')")
    public Result<String> publishAnnouncement(
            @RequestBody Announcement announcement,
            HttpServletRequest request) {
        Long publisherId = Long.parseLong(request.getAttribute("X-User-Id").toString());
        String publisherName = request.getAttribute("X-User-Name") != null 
            ? request.getAttribute("X-User-Name").toString() 
            : "管理员";
        
        if (announcement.getTitle() == null || announcement.getTitle().trim().isEmpty()) {
            return Result.error("公告标题不能为空");
        }
        if (announcement.getContent() == null || announcement.getContent().trim().isEmpty()) {
            return Result.error("公告内容不能为空");
        }
        
        boolean success = announcementService.publishAnnouncement(announcement, publisherId, publisherName);
        return success ? Result.success("公告发布成功") : Result.error("发布失败");
    }

    /**
     * 更新公告（管理员/实验室管理员）
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_ADMIN')")
    public Result<String> updateAnnouncement(
            @PathVariable Long id,
            @RequestBody Announcement announcement) {
        announcement.setAnnouncementId(id);
        boolean success = announcementService.updateAnnouncement(announcement);
        return success ? Result.success("公告更新成功") : Result.error("更新失败");
    }

    /**
     * 删除公告（管理员）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> deleteAnnouncement(@PathVariable Long id) {
        boolean success = announcementService.deleteAnnouncement(id);
        return success ? Result.success("公告删除成功") : Result.error("删除失败");
    }

    /**
     * 置顶/取消置顶公告
     */
    @PutMapping("/{id}/top")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_ADMIN')")
    public Result<String> toggleTop(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Integer> body) {
        Integer isTop = body.get("isTop");
        if (isTop == null || (isTop != 0 && isTop != 1)) {
            return Result.error("置顶状态值错误");
        }
        boolean success = announcementService.toggleTop(id, isTop);
        return success ? Result.success(isTop == 1 ? "公告已置顶" : "公告已取消置顶") : Result.error("操作失败");
    }

    /**
     * 发布/下架公告
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_ADMIN')")
    public Result<String> toggleStatus(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null || (status != 0 && status != 1 && status != 2)) {
            return Result.error("状态值错误");
        }
        boolean success = announcementService.toggleStatus(id, status);
        String msg = status == 1 ? "公告已发布" : (status == 2 ? "公告已下架" : "状态已更新");
        return success ? Result.success(msg) : Result.error("操作失败");
    }
}
