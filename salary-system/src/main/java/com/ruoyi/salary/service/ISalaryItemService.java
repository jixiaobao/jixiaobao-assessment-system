package com.ruoyi.salary.service;

import java.util.List;
import com.ruoyi.salary.domain.SalaryItem;

/**
 * 薪酬项目Service接口
 */
public interface ISalaryItemService 
{
    /**
     * 查询薪酬项目
     */
    public SalaryItem selectSalaryItemById(Long itemId);

    /**
     * 查询薪酬项目列表
     */
    public List<SalaryItem> selectSalaryItemList(SalaryItem salaryItem);

    /**
     * 新增薪酬项目
     */
    public int insertSalaryItem(SalaryItem salaryItem);

    /**
     * 修改薪酬项目
     */
    public int updateSalaryItem(SalaryItem salaryItem);

    /**
     * 批量删除薪酬项目
     */
    public int deleteSalaryItemByIds(Long[] itemIds);

    /**
     * 删除薪酬项目信息
     */
    public int deleteSalaryItemById(Long itemId);

    /**
     * 校验项目编码是否唯一
     */
    public String checkItemCodeUnique(SalaryItem salaryItem);

    /**
     * 校验项目名称是否唯一
     */
    public String checkItemNameUnique(SalaryItem salaryItem);
}