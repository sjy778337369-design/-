package com.binhai.system.user;

import com.binhai.system.user.UserBean;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
* @author 72645
* @description 针对表【t_user】的数据库操作Mapper
* @createDate 2025-10-17 08:46:09
* @Entity com.binhai.system.user.UserBean
*/
@Mapper
public interface UserBeanMapper extends BaseMapper<UserBean> {

    @Select("select * from t_user where name=#{username} and pass=#{password} and state=0")
    UserBean login(String username, String password);
}




