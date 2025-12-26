package com.binhai.order.ticket;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.binhai.order.ticket.TicketBeanMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
* @author 72645
* @description 针对表【t_ticket】的数据库操作Service实现
* @createDate 2025-11-19 09:27:22
*/
@Service
public class TicketBeanServiceImpl extends ServiceImpl<TicketBeanMapper, TicketBean>
{
    @Autowired
    private TicketBeanMapper ticketBeanMapper;

    public Map saveOrUpdateInfo(TicketBean bean) {


        HashMap hashMap = new HashMap();
        try {
            if(bean.getId() != null){//修改
                TicketBean dbBean = ticketBeanMapper.selectById(bean.getId());
                if (dbBean == null) {
                    hashMap.put("result", "error");
                    hashMap.put("msg", "记录不存在");
                    return hashMap;
                }
                // 乐观锁：前端必须带最新版本，否则拒绝
                if (bean.getVersion() != null && dbBean.getVersion() != null
                        && !bean.getVersion().equals(dbBean.getVersion())) {
                    hashMap.put("result", "error");
                    hashMap.put("msg", "数据已变更，请刷新后重试");
                    return hashMap;
                }
                // 接收/驳回只能在未处理状态下执行
                if (bean.getState() != null && dbBean.getState() != null && dbBean.getState() != 0) {
                    hashMap.put("result", "error");
                    hashMap.put("msg", "当前记录已被处理，无法重复操作");
                    return hashMap;
                }

                // 覆盖需要更新的字段，避免把未传字段置空
                if (bean.getStartstation() != null) {
                    dbBean.setStartstation(bean.getStartstation());
                }
                if (bean.getEndstation() != null) {
                    dbBean.setEndstation(bean.getEndstation());
                }
                if (bean.getCheci() != null) {
                    dbBean.setCheci(bean.getCheci());
                }
                if (bean.getSitetype() != null) {
                    dbBean.setSitetype(bean.getSitetype());
                }
                if (bean.getStarttime() != null) {
                    dbBean.setStarttime(bean.getStarttime());
                }
                if (bean.getState() != null) {
                    dbBean.setState(bean.getState());
                }
                // 兜底版本号，防止数据库中为null导致乐观锁报错
                if (dbBean.getVersion() == null) {
                    dbBean.setVersion(0);
                }
                int rows = ticketBeanMapper.updateById(dbBean);
                if (rows == 0) {
                    hashMap.put("result", "error");
                    hashMap.put("msg", "更新失败，可能已被他人修改");
                    return hashMap;
                }
            }else{//添加
                //获取StpUtil中session的数据
                Map userBean = (Map) StpUtil.getSession().get("userinfo");
                int userid  = Integer.parseInt(userBean.get("id").toString());
                bean.setUserid(userid);
                // 默认初始状态/删除标识/乐观锁版本
                if (bean.getState() == null) {
                    bean.setState(0);
                }
                if (bean.getIfdelete() == null) {
                    bean.setIfdelete(0);
                }
                if (bean.getVersion() == null) {
                    bean.setVersion(0);
                }
                ticketBeanMapper.insert(bean);
            }
            hashMap.put("result", "success");
        } catch (Exception e) {
            e.printStackTrace();
            hashMap.put("result", "error");
            hashMap.put("msg", e.getMessage());
        }
        return hashMap;
    }

    public List<TicketBean> selectAllInfos() {
        //获取当前用户的id
        Map userBean = (Map) StpUtil.getSession().get("userinfo");
        int userid  = Integer.parseInt(userBean.get("id").toString());
        QueryWrapper<TicketBean> ticketBeanQueryWrapper = new QueryWrapper<TicketBean>();
        ticketBeanQueryWrapper.eq("userid", userid);
        List<TicketBean> ticketBeans = ticketBeanMapper.selectList(ticketBeanQueryWrapper);
        return ticketBeans;
    }

    public List<TicketBean> selectAllInfosForManager() {
        return ticketBeanMapper.selectAllInfosForManager();
    }
}




