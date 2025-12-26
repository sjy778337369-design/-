package com.binhai.order.ticket;

import com.binhai.order.ticket.TicketBean;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
* @author 72645
* @description 针对表【t_ticket】的数据库操作Mapper
* @createDate 2025-11-19 09:27:22
* @Entity com.binhai.order.ticket.TicketBean
*/
@Mapper
public interface TicketBeanMapper extends BaseMapper<TicketBean> {

//    @Select("select * from t_ticket")
    List<TicketBean> selectAllInfosForManager();
}




