package com.wanlong.community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 活动评价实体类
 * 
 * @author Wanlong Community
 */
@Data
@TableName("activity_review")
public class Review implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 评价ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动ID */
    private Long activityId;

    /** 用户ID */
    private Long userId;

    /** 评分(1-5) */
    private Integer rating;

    /** 评价内容 */
    private String content;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 用户姓名（非数据库字段，用于前端显示）
     */
    @TableField(exist = false)
    private String userName;

    /**
     * 用户头像（非数据库字段，用于前端显示）
     */
    @TableField(exist = false)
    private String userAvatar;
}
