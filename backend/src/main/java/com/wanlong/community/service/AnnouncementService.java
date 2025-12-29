package com.wanlong.community.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.entity.Announcement;

import java.util.List;

/**
 * 公告服务接口
 */
public interface AnnouncementService {

    /**
     * 分页获取公告列表
     */
    Page<Announcement> getAnnouncementPage(Integer pageNum, Integer pageSize, Integer status);

    /**
     * 获取公告详情
     */
    Announcement getAnnouncementById(Long id);

    /**
     * 创建公告
     */
    void createAnnouncement(Announcement announcement);

    /**
     * 更新公告
     */
    void updateAnnouncement(Announcement announcement);

    /**
     * 删除公告
     */
    void deleteAnnouncement(Long id);

    /**
     * 获取置顶公告
     */
    List<Announcement> getTopAnnouncements(int limit);

    /**
     * 获取最新公告
     */
    List<Announcement> getLatestAnnouncements(int limit);

    /**
     * 增加浏览次数
     */
    void incrementViewCount(Long id);
}
