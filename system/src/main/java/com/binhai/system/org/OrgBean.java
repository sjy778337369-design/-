package com.binhai.system.org;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import lombok.Data;

/**
 * 
 * @TableName t_org
 */
@TableName(value ="t_org")
@Data
public class OrgBean implements Serializable {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 部门名称
     */
    private String name;

    /**
     * 地址
     */
    private String address;

    /**
     * 联系电话
     */
    private String tel;

    /**
     * 备注
     */
    private String remark;

    /**
     * 负责人
     */
    private String leader;

    /**
     * 上级部门id
     */
    private Integer parentid;


    /**
     * 0正常，1删除
     */
    @TableLogic
    private Integer state;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 上级部门名称
     */
    @TableField(exist = false)
    private String parentname;

}