package com.binhai.system.org;

import com.binhai.system.org.OrgBean;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
* @author 72645
* @description 针对表【t_org】的数据库操作Mapper
* @createDate 2025-12-03 09:32:16
* @Entity com.binhai.system.org.OrgBean
*/
@Mapper
public interface OrgBeanMapper extends BaseMapper<OrgBean> {

    List<OrgBean> selectAllInfos();
}




