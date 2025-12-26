package com.binhai.order.ticket;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 
 * @TableName t_ticket
 */
@TableName(value ="t_ticket")
@Data
public class TicketBean implements Serializable {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 始发站
     */
    private String startstation;

    /**
     * 终点站
     */
    private String endstation;



    /**
     * 车次
     */
    private String checi;

    /**
     * 座位类型
     */
    private String sitetype;

    /**
     * 状态（0未处理，1已处理）
     */
    private Integer state;
    /**
     * 出发日期
     */
    @JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date starttime;
    /**
     * 是否删除（0正常，1删除）
     */
    @TableLogic
    private Integer ifdelete;

    /**
     * 乐观锁字段
     */
    @Version
    private Integer version;
    /**
     * 用户id（按理说应该是一个外键，和t_user表关联）
     * 但实际上不设成外键，由程序控制数据的真实有效性
     */
    private Integer userid;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableField(exist = false)
    private String username;

}