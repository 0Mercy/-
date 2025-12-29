package com.wanlong.community.dto;

import lombok.Data;

/**
 * 活动审核DTO
 * 
 * @author Wanlong Community
 */
@Data
public class AuditDTO {

    /** 审核状态 */
    private String auditStatus; // APPROVED 或 REJECTED

    /** 审核意见 */
    private String auditRemark;
}
