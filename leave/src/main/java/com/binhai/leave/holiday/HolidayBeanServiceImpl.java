package com.binhai.leave.holiday;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Date;

@Service
public class HolidayBeanServiceImpl extends ServiceImpl<HolidayBeanMapper, HolidayBean> {

    @Autowired
    private HolidayBeanMapper holidayBeanMapper;

    public Map saveOrUpdateInfo(HolidayBean bean, Integer currentUserId) {
        HashMap<String, String> result = new HashMap<>();
        try {
            System.out.println("接收到的请假数据:");
            System.out.println("ID: " + bean.getId());
            System.out.println("用户ID: " + bean.getUserid());
            System.out.println("类型: " + bean.getType());
            System.out.println("开始时间: " + bean.getStarttime());
            System.out.println("结束时间: " + bean.getEndtime());
            System.out.println("原因: " + bean.getReason());

            // 验证必要字段
            if (bean.getType() == null) {
                result.put("result", "error");
                result.put("message", "请假类型不能为空");
                return result;
            }

            if (bean.getStarttime() == null || bean.getStarttime().isEmpty()) {
                result.put("result", "error");
                result.put("message", "开始时间不能为空");
                return result;
            }

            if (bean.getEndtime() == null || bean.getEndtime().isEmpty()) {
                result.put("result", "error");
                result.put("message", "结束时间不能为空");
                return result;
            }

            if (bean.getReason() == null || bean.getReason().isEmpty()) {
                result.put("result", "error");
                result.put("message", "请假原因不能为空");
                return result;
            }

            // 验证日期格式
            if (!bean.getStarttime().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}")) {
                result.put("result", "error");
                result.put("message", "开始时间格式不正确，应为: YYYY-MM-DD HH:mm:ss");
                return result;
            }

            if (!bean.getEndtime().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}")) {
                result.put("result", "error");
                result.put("message", "结束时间格式不正确，应为: YYYY-MM-DD HH:mm:ss");
                return result;
            }

            if (bean.getId() != null) {
                // 修改请假单（仅允许修改未审批状态的）
                HolidayBean oldBean = holidayBeanMapper.selectById(bean.getId());
                if (oldBean == null) {
                    result.put("result", "error");
                    result.put("message", "请假记录不存在");
                    return result;
                }

                if (oldBean.getState() != 0) {
                    result.put("result", "error");
                    result.put("message", "只能修改待审批状态的请假单");
                    return result;
                }

                // 更新数据，保持原提交时间和userid
                oldBean.setType(bean.getType());
                oldBean.setStarttime(bean.getStarttime());
                oldBean.setEndtime(bean.getEndtime());
                oldBean.setReason(bean.getReason());

                holidayBeanMapper.updateById(oldBean);
                System.out.println("更新请假记录成功，ID: " + bean.getId());
            } else {
                // 新增请假单
                bean.setAddtime(new Date());
                bean.setState(0); // 默认为待审批状态
                bean.setIsdelete(0);
                // 设置申请人ID
                if (currentUserId != null) {
                    bean.setUserid(currentUserId);
                } else {
                    throw new Exception("无法获取当前用户ID");
                }
                holidayBeanMapper.insert(bean);
                System.out.println("新增请假记录成功，ID: " + bean.getId() + ", 用户ID: " + bean.getUserid());
            }
            result.put("result", "success");
            result.put("message", "操作成功");
        } catch (Exception e) {
            result.put("result", "error");
            result.put("message", "操作失败：" + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    // 查询当前用户的请假记录（带条件）
    public List<HolidayBean> selectMyApplyHolidays(HolidayBean queryBean) {
        try {
            Integer userId = getCurrentUserId();
            System.out.println("查询用户请假记录，用户ID: " + userId);

            if (userId == null) {
                System.out.println("用户ID为空，返回空列表");
                return List.of();
            }

            // 使用MyBatis Plus的QueryWrapper构建查询条件
            QueryWrapper<HolidayBean> queryWrapper = new QueryWrapper<>();

            // 基础条件：未删除且属于当前用户
            queryWrapper.eq("isdelete", 0)
                    .eq("userid", userId);

            // 按请假类型查询
            if (queryBean != null && queryBean.getType() != null) {
                queryWrapper.eq("type", queryBean.getType());
            }

            // 按状态查询
            if (queryBean != null && queryBean.getState() != null) {
                queryWrapper.eq("state", queryBean.getState());
            }

            // 按开始时间范围查询
            if (queryBean != null && queryBean.getStartDate() != null && !queryBean.getStartDate().isEmpty()) {
                queryWrapper.ge("starttime", queryBean.getStartDate() + " 00:00:00");
            }

            // 按结束时间范围查询
            if (queryBean != null && queryBean.getEndDate() != null && !queryBean.getEndDate().isEmpty()) {
                queryWrapper.le("endtime", queryBean.getEndDate() + " 23:59:59");
            }

            // 关键字搜索（请假原因）
            if (queryBean != null && queryBean.getKeyword() != null && !queryBean.getKeyword().isEmpty()) {
                queryWrapper.like("reason", queryBean.getKeyword());
            }

            // 按提交时间倒序
            queryWrapper.orderByDesc("addtime");

            System.out.println("查询条件: " + queryWrapper.getCustomSqlSegment());
            List<HolidayBean> result = holidayBeanMapper.selectList(queryWrapper);
            System.out.println("查询结果数量: " + result.size());

            return result;
        } catch (Exception e) {
            System.err.println("查询请假记录异常: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    // 查询所有请假记录（带条件） - 支持查询全部状态
    public List<HolidayBean> selectMyApprovalHolidays(HolidayBean queryBean) {
        try {
            System.out.println("查询请假审批记录，查询条件: " + queryBean);
            
            // 使用XML中定义的关联查询方法
            List<HolidayBean> result = holidayBeanMapper.selectMyApprovalHolidays(queryBean);
            System.out.println("请假审批查询结果数量: " + result.size());

            return result;
        } catch (Exception e) {
            System.err.println("查询请假审批记录异常: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    // 获取当前用户ID
    private Integer getCurrentUserId() {
        try {
            Map<String, Object> userInfo = (Map<String, Object>) StpUtil.getSession().get("userinfo");
            if (userInfo != null && userInfo.get("id") != null) {
                return Integer.parseInt(userInfo.get("id").toString());
            }
        } catch (Exception e) {
            System.err.println("获取用户ID失败: " + e.getMessage());
        }
        return null;
    }

    // 删除请假记录
    public Map deleteInfoById(int id, Integer userId) {
        HashMap<String, String> result = new HashMap<>();
        try {
            System.out.println("删除请假记录，ID: " + id);

            HolidayBean bean = holidayBeanMapper.selectById(id);
            if (bean == null) {
                result.put("result", "error");
                result.put("message", "请假记录不存在");
                return result;
            }

            // 只能删除自己的请假单
            if (!bean.getUserid().equals(userId)) {
                result.put("result", "error");
                result.put("message", "只能删除自己的请假单");
                return result;
            }

            if (bean.getState() != 0) {
                result.put("result", "error");
                result.put("message", "只能删除待审批状态的请假单");
                return result;
            }

            // 物理删除
            int deleteCount = holidayBeanMapper.deleteById(id);
            if (deleteCount > 0) {
                result.put("result", "success");
                result.put("message", "删除成功");
                System.out.println("删除成功，ID: " + id);
            } else {
                result.put("result", "error");
                result.put("message", "删除失败");
            }
        } catch (Exception e) {
            result.put("result", "error");
            result.put("message", "删除失败：" + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    // 处理审批逻辑
    public Map handleApproval(int id, int state, String remark, Integer shenpiuserid) {
        HashMap<String, String> result = new HashMap<>();
        try {
            HolidayBean bean = holidayBeanMapper.selectById(id);
            if (bean == null) {
                result.put("result", "error");
                result.put("message", "请假单不存在");
                return result;
            }

            if (bean.getState() != 0) {
                result.put("result", "error");
                result.put("message", "该请假单已处理，不能重复审批");
                return result;
            }

            // 更新状态、审批人ID、审批时间
            bean.setState(state);
            bean.setShenpiuserid(shenpiuserid);
            bean.setShenpitime(new Date());

            holidayBeanMapper.updateById(bean);

            result.put("result", "success");
        } catch (Exception e) {
            result.put("result", "error");
            result.put("message", "审批失败：" + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
}