package com.binhai.order.ticket;

import com.binhai.order.common.AbstractController;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ticket")
@RequiredArgsConstructor
public class TicketController extends AbstractController<TicketBean> {
    private final TicketBeanServiceImpl ticketBeanService;
    @Override
    public Map saveOrUpdateInfo(TicketBean bean) {
        return ticketBeanService.saveOrUpdateInfo(bean);
    }

    @Override
    public Map deleteInfoByid(int id) {
        return null;
    }

    @Override
    public List<TicketBean> selectAllInfos() {
        return ticketBeanService.selectAllInfos();
    }
    @RequestMapping("/selectAllInfosForManager")
    public List<TicketBean> selectAllInfosForManager() {
        return ticketBeanService.selectAllInfosForManager();
    }

    @Override
    public TicketBean selectInfoById(int id) {
        return null;
    }

    @Override
    public List<TicketBean> selectAllInfosByWhere(TicketBean bean) {
        return null;
    }
}
