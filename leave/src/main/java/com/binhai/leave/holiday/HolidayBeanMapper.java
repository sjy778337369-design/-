package com.binhai.leave.holiday;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface HolidayBeanMapper extends BaseMapper<HolidayBean> {
    // 查询当前用户的请假记录
    List<HolidayBean> selectMyApplyHolidays(Integer userId);

    // 查询所有待审批的请假记录（带条件）
    List<HolidayBean> selectMyApprovalHolidays(HolidayBean queryBean);
}