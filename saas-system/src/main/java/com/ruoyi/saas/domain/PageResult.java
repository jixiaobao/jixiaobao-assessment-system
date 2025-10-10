package com.ruoyi.saas.domain;

import java.util.List;

/**
 * 分页结果对象
 * 用于返回分页查询的结果数据
 */
public class PageResult<T> {
    
    /** 数据列表 */
    private List<T> rows;
    
    /** 总记录数 */
    private long total;
    
    /** 每页大小 */
    private int pageSize;
    
    /** 当前页码 */
    private int pageNum;
    
    /** 总页数 */
    private int totalPage;
    
    // getter and setter methods
    public List<T> getRows() {
        return rows;
    }
    
    public void setRows(List<T> rows) {
        this.rows = rows;
    }
    
    public long getTotal() {
        return total;
    }
    
    public void setTotal(long total) {
        this.total = total;
    }
    
    public int getPageSize() {
        return pageSize;
    }
    
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
    
    public int getPageNum() {
        return pageNum;
    }
    
    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }
    
    public int getTotalPage() {
        return totalPage;
    }
    
    public void setTotalPage(int totalPage) {
        this.totalPage = totalPage;
    }
}