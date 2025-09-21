package com.ruoyi.salary.mapper;

import com.ruoyi.salary.domain.SalaryItem;
import java.util.List;

/**
 * 薪酬项目设置Mapper接口
 * 
 * @author ruoyi
 */
public interface SalaryItemMapper {
    /**
     * 根据项目ID查询薪酬项目
     * 
     * @param itemId 项目ID
     * @return 薪酬项目
     */
    public SalaryItem selectSalaryItemById(Long itemId);

    /**
     * 查询薪酬项目列表
     * 
     * @param salaryItem 薪酬项目
     * @return 薪酬项目集合
     */
    public List<SalaryItem> selectSalaryItemList(SalaryItem salaryItem);

    /**
     * 新增薪酬项目
     * 
     * @param salaryItem 薪酬项目
     * @return 结果
     */
    public int insertSalaryItem(SalaryItem salaryItem);

    /**
     * 修改薪酬项目
     * 
     * @param salaryItem 薪酬项目
     * @return 结果
     */
    public int updateSalaryItem(SalaryItem salaryItem);

    /**
     * 删除薪酬项目
     * 
     * @param itemId 项目ID
     * @return 结果
     */
    public int deleteSalaryItemById(Long itemId);

    /**
     * 批量删除薪酬项目
     * 
     * @param itemIds 需要删除的数据ID
     * @return 结果
     */
    public int deleteSalaryItemByIds(Long[] itemIds);

    /**
     * 校验项目代码是否唯一
     * 
     * @param itemCode 项目代码
     * @return 结果
     */
    public SalaryItem checkItemCodeUnique(String itemCode);

    /**
     * 校验项目名称是否唯一
     * 
     * @param itemName 项目名称
     * @return 结果
     */
    public SalaryItem checkItemNameUnique(String itemName);
}