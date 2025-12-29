package com.wanlong.community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 活动实体类
 * 
 * @author Wanlong Community
 */
@Data
@TableName("activity")
public class Activity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 活动ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动标题 */
    private String title;

    /** 分类ID */
    private Long categoryId;

    /** 封面图片 */
    private String coverImage;

    /** 活动详情 */
    private String content;

    /** 活动地点 */
    private String location;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /** 报名开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime registrationStart;

    /** 报名结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime registrationEnd;

    /** 最大参与人数 */
    private Integer maxParticipants;

    /** 是否需要审核：0-否 1-是 */
    private Integer needAudit;

    /** 费用 */
    private BigDecimal fee;

    /** 状态：DRAFT-草稿 PUBLISHED-已发布 ONGOING-进行中 COMPLETED-已结束 CANCELLED-已取消 */
    private String status;

    /** 审核状态：PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝 */
    private String auditStatus;

    /** 审核意见 */
    private String auditRemark;

    /** 审核时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    /** 是否置顶：0-否 1-是 */
    private Integer isTop;

    /** 是否推荐：0-否 1-是 */
    private Integer isRecommend;

    /** 标签（逗号分隔） */
    private String tags;

    /** 创建者ID */
    private Long creatorId;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 创建者姓名（非数据库字段，用于前端显示）
     */
    @TableField(exist = false)
    private String creatorName;
}
