package com.binhai.system.org;

import com.binhai.system.common.AbstractController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/org")
public class OrgController extends AbstractController<OrgBean> {
    @Autowired
    private OrgBeanServiceImpl orgBeanService;
    @Override
    public Map saveOrUpdateInfo(OrgBean bean) {
        return  orgBeanService.saveOrUpdateInfo(bean);
    }

    @Override
    public Map deleteInfoByid(int id) {
        return  orgBeanService.deleteInfoByid(id);
    }

    @Override
    public List<OrgBean> selectAllInfos() {
        return  orgBeanService.selectAllInfos();
    }

    @Override
    public OrgBean selectInfoById(int id) {
        return null;
    }

    @Override
    public List<OrgBean> selectAllInfosByWhere(OrgBean bean) {
        return null;
    }
}
