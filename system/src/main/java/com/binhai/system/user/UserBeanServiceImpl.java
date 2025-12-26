package com.binhai.system.user;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.binhai.system.user.UserBean;
import com.binhai.system.user.UserBeanMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
* @author 72645
* @description 针对表【t_user】的数据库操作Service实现
* @createDate 2025-10-17 08:46:09
*/

@Service
public class UserBeanServiceImpl extends ServiceImpl<UserBeanMapper, UserBean>
{
    @Autowired
    private UserBeanMapper userBeanMapper;
    public UserBean login(String username, String password) {
        UserBean userbean = userBeanMapper.login(username, password);
        if (userbean != null && userbean.getId() != null) {
            //令牌生成并保存到redis
            StpUtil.login(userbean.getId());
            //获取令牌返回给前端
            userbean.setSatoken(StpUtil.getTokenValue());


            HashMap hashMap = new HashMap();
            hashMap.put("id", userbean.getId());
            hashMap.put("name", userbean.getName());
            hashMap.put("beizhu", userbean.getBeizhu());
            StpUtil.getSession().set("userinfo", hashMap);
        }
        return userbean;
    }

    public List<UserBean> selectAllInfos() {
        return userBeanMapper.selectList( null);
    }

    public List<UserBean> selectAllInfosByWhere(UserBean bean) {
        QueryWrapper  objectQueryWrapper = new QueryWrapper<>();
        objectQueryWrapper.like("name", bean.getName());
        return userBeanMapper.selectList(objectQueryWrapper);
    }

    public Map saveOrUpdateInfo(UserBean bean) {
        HashMap hashMap = new HashMap();
        try {
            if(bean.getId() != null){//修改
                userBeanMapper.updateById(bean);
            }else{//新增
                userBeanMapper.insert(bean);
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
            userBeanMapper.deleteById(id);
            hashMap.put("result", "success");
        } catch (Exception e) {
            hashMap.put("result", "error");
            e.printStackTrace();

        }
        return hashMap;
    }

    public UserBean selectInfoById(int id) {
        return userBeanMapper.selectById(id);
    }
}




