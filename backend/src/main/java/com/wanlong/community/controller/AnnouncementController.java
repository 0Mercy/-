package com.wanlong.community.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.common.result.Result;
import com.wanlong.community.entity.Announcement;
import com.wanlong.community.service.AnnouncementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import com.wanlong.community.utils.JwtUtil;

/**
 * 公告控制器
 */
@Tag(name = "公告管理")
@RestController
@RequestMapping("/api/v1/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "获取公告列表")
    @GetMapping
    public Result<Page<Announcement>> getAnnouncementList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {

        Page<Announcement> page = announcementService.getAnnouncementPage(pageNum, pageSize, status);
        return Result.success(page);
    }

    @Operation(summary = "获取公告详情")
    @GetMapping("/{id}")
    public Result<Announcement> getAnnouncementDetail(@PathVariable Long id) {
        Announcement announcement = announcementService.getAnnouncementById(id);
        if (announcement == null) {
            return Result.error("公告不存在");
        }

        // 增加浏览次数
        announcementService.incrementViewCount(id);

        return Result.success(announcement);
    }

    @Operation(summary = "获取最新公告")
    @GetMapping("/latest")
    public Result<List<Announcement>> getLatestAnnouncements(
            @RequestParam(defaultValue = "5") Integer limit) {

        List<Announcement> list = announcementService.getLatestAnnouncements(limit);
        return Result.success(list);
    }

    @Operation(summary = "获取置顶公告")
    @GetMapping("/top")
    public Result<List<Announcement>> getTopAnnouncements(
            @RequestParam(defaultValue = "3") Integer limit) {

        List<Announcement> list = announcementService.getTopAnnouncements(limit);
        return Result.success(list);
    }

    @Operation(summary = "创建公告（管理员）")
    @PostMapping
    public Result<?> createAnnouncement(@RequestBody Announcement announcement, HttpServletRequest request) {
        // TODO: 从token获取创建者ID
        Long creatorId = getUserIdFromToken(request);
        announcement.setCreatorId(creatorId);

        announcementService.createAnnouncement(announcement);
        return Result.success("发布成功");
    }

    @Operation(summary = "更新公告（管理员）")
    @PutMapping("/{id}")
    public Result<?> updateAnnouncement(@PathVariable Long id, @RequestBody Announcement announcement) {
        announcement.setId(id);
        announcementService.updateAnnouncement(announcement);
        return Result.success("更新成功");
    }

    @Operation(summary = "删除公告（管理员）")
    @DeleteMapping("/{id}")
    public Result<?> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return Result.success("删除成功");
    }

    /**
     * 从Token中获取用户ID
     */
    private Long getUserIdFromToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserIdFromToken(token);
    }
}
