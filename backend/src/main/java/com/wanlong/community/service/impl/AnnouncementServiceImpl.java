package com.wanlong.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.entity.Announcement;
import com.wanlong.community.mapper.AnnouncementMapper;
import com.wanlong.community.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 公告服务实现类
 */
@Service
@RequiredArgsConstructor
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementMapper announcementMapper;

    @Override
    public Page<Announcement> getAnnouncementPage(Integer pageNum, Integer pageSize, Integer status) {
        Page<Announcement> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(Announcement::getStatus, status);
        }

        // 置顶优先，然后按发布时间倒序
        wrapper.orderByDesc(Announcement::getIsTop)
                .orderByDesc(Announcement::getPublishTime);

        return announcementMapper.selectPage(page, wrapper);
    }

    @Override
    public Announcement getAnnouncementById(Long id) {
        return announcementMapper.selectById(id);
    }

    @Override
    public void createAnnouncement(Announcement announcement) {
        announcement.setViewCount(0);
        announcement.setCreateTime(LocalDateTime.now());
        announcement.setUpdateTime(LocalDateTime.now());

        if (announcement.getStatus() == 1) {
            announcement.setPublishTime(LocalDateTime.now());
        }

        announcementMapper.insert(announcement);
    }

    @Override
    public void updateAnnouncement(Announcement announcement) {
        Announcement existing = announcementMapper.selectById(announcement.getId());

        // 如果从草稿变为发布，设置发布时间
        if (existing.getStatus() == 0 && announcement.getStatus() == 1) {
            announcement.setPublishTime(LocalDateTime.now());
        }

        announcement.setUpdateTime(LocalDateTime.now());
        announcementMapper.updateById(announcement);
    }

    @Override
    public void deleteAnnouncement(Long id) {
        announcementMapper.deleteById(id);
    }

    @Override
    public List<Announcement> getTopAnnouncements(int limit) {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getStatus, 1)
                .eq(Announcement::getIsTop, 1)
                .orderByDesc(Announcement::getPublishTime)
                .last("LIMIT " + limit);

        return announcementMapper.selectList(wrapper);
    }

    @Override
    public List<Announcement> getLatestAnnouncements(int limit) {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getStatus, 1)
                .orderByDesc(Announcement::getIsTop)
                .orderByDesc(Announcement::getPublishTime)
                .last("LIMIT " + limit);

        return announcementMapper.selectList(wrapper);
    }

    @Override
    public void incrementViewCount(Long id) {
        LambdaUpdateWrapper<Announcement> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Announcement::getId, id)
                .setSql("view_count = view_count + 1");
        announcementMapper.update(null, wrapper);
    }
}
