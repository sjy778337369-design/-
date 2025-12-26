package com.binhai.leave.holiday;

import cn.dev33.satoken.stp.StpUtil;
import com.binhai.leave.common.AbstractController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 请假控制器
 */
@RestController
@RequestMapping("/holiday")
public class HolidayController extends AbstractController<HolidayBean> {

    @Autowired
    private HolidayBeanServiceImpl holidayBeanService;

    @PostMapping("/saveOrUpdateInfo")
    @Override
    public Map saveOrUpdateInfo(@RequestBody HolidayBean bean) {
        System.out.println("保存/更新请假信息，ID: " + bean.getId());

        // 获取当前用户ID
        Map userBean = (Map) StpUtil.getSession().get("userinfo");
        Integer currentUserId = null;
        if (userBean != null) {
            currentUserId = Integer.parseInt(userBean.get("id").toString());
        }

        return holidayBeanService.saveOrUpdateInfo(bean, currentUserId);
    }

    @GetMapping("/deleteInfoByid")
    @Override
    public Map deleteInfoByid(@RequestParam int id) {
        System.out.println("删除请假信息，ID: " + id);

        // 获取当前用户ID
        Map userBean = (Map) StpUtil.getSession().get("userinfo");
        Integer currentUserId = null;
        if (userBean != null) {
            currentUserId = Integer.parseInt(userBean.get("id").toString());
        }

        return holidayBeanService.deleteInfoById(id, currentUserId);
    }

    @PostMapping("/selectMyApplyHolidays")
    public List<HolidayBean> selectMyApplyHolidays(@RequestBody(required = false) HolidayBean queryBean) {
        System.out.println("查询当前用户请假记录，查询条件: " + queryBean);
        return holidayBeanService.selectMyApplyHolidays(queryBean);
    }

    /**
     * 查询所有待审批的请假记录（带条件）
     */
    @PostMapping("/selectMyApprovalHolidays")
    public List<HolidayBean> selectMyApprovalHolidays(@RequestBody(required = false) HolidayBean queryBean) {
        System.out.println("查询待审批请假记录，查询条件: " + queryBean);
        return holidayBeanService.selectMyApprovalHolidays(queryBean);
    }
    /**
     * 处理请假审批
     */
    @PostMapping("/handleApproval")
    public Map handleApproval(@RequestBody Map<String, Object> params) {
        int id = Integer.parseInt(params.get("id").toString());
        int state = Integer.parseInt(params.get("state").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";

        // 获取当前用户的ID作为审批人
        Map userBean = (Map) StpUtil.getSession().get("userinfo");
        Integer shenpiuserid = null;
        if (userBean != null) {
            shenpiuserid = Integer.parseInt(userBean.get("id").toString());
        }
        return holidayBeanService.handleApproval(id, state, remark, shenpiuserid);
    }

    @Override
    public HolidayBean selectInfoById(int id) {
        return holidayBeanService.getById(id);
    }

    @Override
    public List<HolidayBean> selectAllInfosByWhere(HolidayBean bean) {
        return null;
    }

    @Override
    public List<HolidayBean> selectAllInfos() {
        return null;
    }
}