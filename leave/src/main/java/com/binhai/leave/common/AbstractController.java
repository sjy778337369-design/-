package com.binhai.leave.common;

import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;

/**
 * @author
 * @description 控制器的抽象类，方便继承，这样每个模块的增删改查方法都一样
 * @date 2025/10/17 9:05
 */
public abstract class AbstractController<T> {
    @RequestMapping("/saveOrUpdateInfo")
    public abstract Map saveOrUpdateInfo(T bean);

    @RequestMapping("/deleteInfoByid")
    public abstract Map deleteInfoByid(int id);

    @RequestMapping("/selectAllInfos")
    public abstract List<T> selectAllInfos();

    @RequestMapping("/selectInfoById")
    public abstract T selectInfoById(int id);
    @RequestMapping("/selectAllInfosByWhere")
    public abstract List<T> selectAllInfosByWhere(T bean);
}
