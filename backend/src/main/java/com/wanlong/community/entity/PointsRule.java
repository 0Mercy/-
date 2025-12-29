package com.wanlong.community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 积分规则实体类
 */
@Data
@TableName("points_rule")
public class PointsRule implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 规则代码 */
    private String ruleCode;

    /** 规则名称 */
    private String ruleName;

    /** 积分数 */
    private Integer points;

    /** 描述 */
    private String description;

    /** 状态：0-禁用 1-启用 */
    private Integer status;
}
