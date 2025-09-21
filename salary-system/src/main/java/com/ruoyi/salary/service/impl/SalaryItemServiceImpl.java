package com.ruoyi.salary.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.salary.mapper.SalaryItemMapper;
import com.ruoyi.salary.domain.SalaryItem;
import com.ruoyi.salary.service.ISalaryItemService;

/**
 * 薪酬项目Service业务层处理
 */
@Service
public class SalaryItemServiceImpl implements ISalaryItemService 
{
    @Autowired
    private SalaryItemMapper salaryItemMapper;

    /**
     * 查询薪酬项目
     */
    @Override
    public SalaryItem selectSalaryItemById(Long itemId)
    {
        return salaryItemMapper.selectSalaryItemById(itemId);
    }

    /**
     * 查询薪酬项目列表
     */
    @Override
    public List<SalaryItem> selectSalaryItemList(SalaryItem salaryItem)
    {
        return salaryItemMapper.selectSalaryItemList(salaryItem);
    }

    /**
     * 新增薪酬项目
     */
    @Override
    public int insertSalaryItem(SalaryItem salaryItem)
    {
        return salaryItemMapper.insertSalaryItem(salaryItem);
    }

    /**
     * 修改薪酬项目
     */
    @Override
    public int updateSalaryItem(SalaryItem salaryItem)
    {
        return salaryItemMapper.updateSalaryItem(salaryItem);
    }

    /**
     * 批量删除薪酬项目
     */
    @Override
    public int deleteSalaryItemByIds(Long[] itemIds)
    {
        return salaryItemMapper.deleteSalaryItemByIds(itemIds);
    }

    /**
     * 删除薪酬项目信息
     */
    @Override
    public int deleteSalaryItemById(Long itemId)
    {
        return salaryItemMapper.deleteSalaryItemById(itemId);
    }

    /**
     * 校验项目编码是否唯一
     */
    @Override
    public String checkItemCodeUnique(SalaryItem salaryItem)
    {
        Long itemId = (salaryItem.getItemId() == null) ? -1L : salaryItem.getItemId();
        SalaryItem info = salaryItemMapper.checkItemCodeUnique(salaryItem.getItemCode());
        if (info != null && info.getItemId().longValue() != itemId.longValue())
        {
            return "1";
        }
        return "0";
    }

    /**
     * 校验项目名称是否唯一
     */
    @Override
    public String checkItemNameUnique(SalaryItem salaryItem)
    {
        Long itemId = (salaryItem.getItemId() == null) ? -1L : salaryItem.getItemId();
        SalaryItem info = salaryItemMapper.checkItemNameUnique(salaryItem.getItemName());
        if (info != null && info.getItemId().longValue() != itemId.longValue())
        {
            return "1";
        }
        return "0";
    }
}