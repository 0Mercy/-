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
 * 报名实体类
 * 
 * @author Wanlong Community
 */
@Data
@TableName("registration")
public class Registration implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 报名ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动ID */
    private Long activityId;

    /** 用户ID */
    private Long userId;

    /** 报名信息 */
    private String registrationInfo;

    /** 状态：PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝 CANCELLED-已取消 */
    private String status;

    /** 审核原因 */
    private String auditReason;

    /** 报名二维码 */
    private String qrCode;

    /** 报名时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime registrationTime;

    /** 审核时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    /** 活动标题（非数据库字段） */
    @TableField(exist = false)
    private String activityTitle;
}
