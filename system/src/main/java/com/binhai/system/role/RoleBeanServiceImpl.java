package com.binhai.system.role;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RoleBeanServiceImpl extends ServiceImpl<RoleBeanMapper, RoleBean> {

    @Autowired
    private RoleBeanMapper roleBeanMapper;

    // 新增分页查询方法（核心修改）
    public Map<String, Object> selectPage(int pageNum, int pageSize, RoleBean queryBean) {
        Page<RoleBean> page = new Page<>(pageNum, pageSize);
        QueryWrapper<RoleBean> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("state", 0); // 只查正常状态
        if (queryBean != null && queryBean.getName() != null && !queryBean.getName().isEmpty()) {
            queryWrapper.like("name", queryBean.getName());
        }
        Page<RoleBean> resultPage = roleBeanMapper.selectPage(page, queryWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("list", resultPage.getRecords()); // 分页数据
        result.put("total", resultPage.getTotal());  // 总条数
        return result;
    }

    /**
     * 查询所有正常状态的角色
     */
    public List<RoleBean> selectAllInfos() {
        QueryWrapper<RoleBean> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("state", 0); // 只返回正常状态（未删除）的角色
        return roleBeanMapper.selectList(queryWrapper);
    }

    /**
     * 按条件查询角色（支持按名称模糊查询，且只查正常状态）
     */
    public List<RoleBean> selectAllInfosByWhere(RoleBean bean) {
        QueryWrapper<RoleBean> queryWrapper = new QueryWrapper<>();
        // 名称模糊查询（如果名称不为空）
        if (bean.getName() != null && !bean.getName().isEmpty()) {
            queryWrapper.like("name", bean.getName());
        }
        queryWrapper.eq("state", 0); // 固定查询正常状态的角色
        return roleBeanMapper.selectList(queryWrapper);
    }

    /**
     * 新增/修改角色（确保状态字段默认值正确）
     */
    public Map<String, String> saveOrUpdateInfo(RoleBean bean) {
        HashMap<String, String> result = new HashMap<>();
        try {
            // 新增时默认状态为“正常”
            if (bean.getId() == null && bean.getState() == null) {
                bean.setState(0);
            }
            if (bean.getId() != null) {
                roleBeanMapper.updateById(bean);
            } else {
                roleBeanMapper.insert(bean);
            }
            result.put("result", "success");
        } catch (Exception e) {
            result.put("result", "error");
            result.put("message", e.getMessage()); // 补充错误信息，方便前端排查
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 逻辑删除角色（通过更新state字段实现，而非物理删除）
     */
    public Map<String, String> deleteInfoByid(int id) {
        HashMap<String, String> result = new HashMap<>();
        try {
            // 逻辑删除：更新状态为1（删除），使用UpdateWrapper指定更新字段和条件
            UpdateWrapper<RoleBean> updateWrapper = new UpdateWrapper<>();
            updateWrapper.set("state", 1) // 设置要更新的字段
                    .eq("id", id)   // 指定更新条件（ID）
                    .eq("state", 0); // 确保只更新正常状态的角色
            roleBeanMapper.update(null, updateWrapper);
            result.put("result", "success");
        } catch (Exception e) {
            result.put("result", "error");
            result.put("message", e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 按ID查询角色（只返回正常状态的角色）
     */
    public RoleBean selectInfoById(int id) {
        QueryWrapper<RoleBean> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", id)
                .eq("state", 0); // 只查询正常状态的角色
        return roleBeanMapper.selectOne(queryWrapper);
    }
}