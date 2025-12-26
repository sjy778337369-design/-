package com.binhai.system.role;

import com.baomidou.mybatisplus.annotation.*;
import java.io.Serializable;
import lombok.Data;

/**
 * 角色实体类
 * @TableName t_role
 */
@TableName(value = "t_role")
@Data
public class RoleBean implements Serializable {
    /**
     * 角色ID（自增主键）
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 角色名称
     */
    private String name;

    /**
     * 角色描述
     */
    private String remark;

    /**
     * 状态（0正常，1删除），逻辑删除字段
     */
    @TableLogic
    private Integer state;

    // 确保序列化版本号存在，避免反序列化问题
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}