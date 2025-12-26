package com.binhai.system.user;

import com.binhai.system.common.AbstractController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @author 72645
 * @description 针对表【t_user】的数据库操作Controller
 * @createDate 2025-10-17 08:46:09
 * @RestController的作用会把下面所有方法的返回转成json
 * JSON数据格式是目前应用最广泛的格式，打败了xml格式的数据成为第一的
 * 控制器返回目前就考虑三种：Map--成功或失败、Bean对象---一条数据，List<Bean对象>----多条数据
 */
@RestController
@RequestMapping("/user")
public class UserController extends AbstractController<UserBean> {
    @Autowired
    private UserBeanServiceImpl userBeanService;
    @Override
    public Map saveOrUpdateInfo(UserBean bean) {
        return userBeanService.saveOrUpdateInfo(bean);
    }

    @Override
    public Map deleteInfoByid(int id) {
        return  userBeanService.deleteInfoByid(id);
    }

    @Override
    public List<UserBean> selectAllInfos() {
        return userBeanService.selectAllInfos();
    }

    @Override
    public UserBean selectInfoById(int id) {
        return userBeanService.selectInfoById(id);
    }

    @Override
    public List<UserBean> selectAllInfosByWhere(UserBean bean) {
        return userBeanService.selectAllInfosByWhere(bean);
    }
    @RequestMapping("/login")
    public UserBean login(String username, String password){
        UserBean login = userBeanService.login(username, password);
        return login;
    }
}
