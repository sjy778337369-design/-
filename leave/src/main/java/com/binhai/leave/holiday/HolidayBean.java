package com.binhai.leave.holiday;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;
import java.io.Serializable;
import lombok.Data;

/**
 * 请假表实体类
 * @TableName t_holiday
 */
@TableName(value = "t_holiday")
@Data
public class HolidayBean implements Serializable {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 申请人ID
     */
    @TableField(value = "userid")
    private Integer userid;

    /**
     * 开始时间 - 使用String接收，避免格式解析问题
     */
    @TableField(value = "starttime")
    private String starttime;

    /**
     * 结束时间 - 使用String接收，避免格式解析问题
     */
    @TableField(value = "endtime")
    private String endtime;

    /**
     * 提交时间
     */
    @TableField(value = "addtime")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date addtime;

    /**
     * 请假原因
     */
    @TableField(value = "reason")
    private String reason;

    /**
     * 请假类型（0事假、1产假、2病假、3婚假、4丧假）
     */
    @TableField(value = "type")
    private Integer type;

    /**
     * 审批人ID
     */
    @TableField(value = "shenpiuserid")
    private Integer shenpiuserid;

    /**
     * 审批时间
     */
    @TableField(value = "shenpitime")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date shenpitime;

    /**
     * 状态（0待审批、1已同意、2已驳回）
     */
    @TableField(value = "state")
    private Integer state;

    /**
     * 是否删除（0正常，1删除）
     */
    @TableLogic
    @TableField(value = "isdelete")
    private Integer isdelete;

    // 以下为查询条件字段（数据库不存在，仅用于查询）
    @TableField(exist = false)
    private String startDate; // 开始日期范围查询

    @TableField(exist = false)
    private String endDate; // 结束日期范围查询

    @TableField(exist = false)
    private String keyword; // 关键字搜索（用于请假原因）

    @TableField(exist = false)
    private String username; // 申请人姓名（关联查询）

    @TableField(exist = false)
    private String shenpiusername; // 审批人姓名（关联查询）

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}