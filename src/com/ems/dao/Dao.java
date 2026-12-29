package com.ems.dao;

import com.ems.exception.BusinessException;

import java.util.List;

/**
 * 泛型 DAO 接口。
 * 由 EmployeeDao、UserDao、DeptDao 三个类实现，
 * Service 层面向接口编程，更换存储实现时业务代码不动。
 *
 * @param <T> 实体类型
 */
public interface Dao<T> {

    /** 新增，返回受影响行数 */
    int insert(T t) throws BusinessException;

    /** 按业务编号更新 */
    int update(T t) throws BusinessException;

    /** 按业务编号删除（员工=工号，用户=用户名，部门=部门名） */
    int deleteByNo(String no) throws BusinessException;

    /** 按业务编号查询，查不到返回 null，由 Service 决定抛什么业务异常 */
    T findByNo(String no) throws BusinessException;

    /** 查询全部 */
    List<T> findAll() throws BusinessException;
}
