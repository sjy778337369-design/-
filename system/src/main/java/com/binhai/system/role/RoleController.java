package com.binhai.system.role;

import com.binhai.system.common.AbstractController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

/**
 * 针对表【t_role】的数据库操作Controller
 */
@RestController
@RequestMapping("/role")
public class RoleController extends AbstractController<RoleBean> {

    @Autowired
    private RoleBeanServiceImpl roleBeanService;

    // 新增分页查询接口（核心修改）
    @RequestMapping("/selectPage")
    public Map<String, Object> selectPage(int page, int size, RoleBean bean) {
        return roleBeanService.selectPage(page, size, bean);
    }

    @Override
    public Map saveOrUpdateInfo(RoleBean bean) {
        return roleBeanService.saveOrUpdateInfo(bean);
    }

    @Override
    public Map deleteInfoByid(int id) {
        return roleBeanService.deleteInfoByid(id);
    }

    @Override
    public List<RoleBean> selectAllInfos() {
        return roleBeanService.selectAllInfos();
    }

    @Override
    public RoleBean selectInfoById(int id) {
        return roleBeanService.selectInfoById(id);
    }

    @Override
    public List<RoleBean> selectAllInfosByWhere(RoleBean bean) {
        return roleBeanService.selectAllInfosByWhere(bean);
    }
}