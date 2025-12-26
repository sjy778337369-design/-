package com.binhai.system.org;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.binhai.system.org.OrgBean;
import com.binhai.system.org.OrgBeanMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
* @author 72645
* @description 针对表【t_org】的数据库操作Service实现
* @createDate 2025-12-03 09:32:16
*/
@Service
public class OrgBeanServiceImpl extends ServiceImpl<OrgBeanMapper, OrgBean>
{
    @Autowired
    private OrgBeanMapper orgBeanMapper;
    public List<OrgBean> selectAllInfos() {
        return orgBeanMapper.selectAllInfos();
    }

    public Map saveOrUpdateInfo(OrgBean bean) {
        HashMap hashMap = new HashMap();
        try {
            if (bean.getId() != null){
                orgBeanMapper.updateById(bean);
            }else{
                orgBeanMapper.insert(bean);
            }
            hashMap.put("result", "success");
        } catch (Exception e) {
            hashMap.put("result", "error");
           e.printStackTrace();
        }
        return hashMap;
    }

    public Map deleteInfoByid(int id) {
        HashMap hashMap = new HashMap();
        try {
            orgBeanMapper.deleteById(id);
            hashMap.put("result", "success");
        } catch (Exception e) {
            hashMap.put("result", "error");
            e.printStackTrace();
        }
        return hashMap;
    }
}




