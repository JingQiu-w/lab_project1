package com.hjy.lab_project1.common.result;

import java.util.List;

/**
 * 分页结果包装类
 *
 * 作用：封装分页查询的返回结果，包含数据列表和分页信息
 *
 * 使用场景：
 *   Service层查询完数据库后，把结果包装成PageResult返回给Controller
 *   Controller再包装成Result<<PageResult<T>>返回给前端
 *
 * @param <T> 列表中数据的类型
 */
public class PageResult<T> {

    private List<T> list;       // 当前页数据列表
    private Long total;         // 总记录数（用于计算总页数）
    private Integer pageNum;    // 当前页码
    private Integer pageSize;   // 每页大小
    private Integer totalPages; // 总页数（自动计算）

    // ========== 构造函数 ==========

    /**
     * 默认构造函数
     */
    public PageResult() {
    }

    /**
     * 简化构造函数：仅传入列表和总数（常用）
     */
    public PageResult(List<T> list, Long total) {
        this.list = list;
        this.total = total;
    }

    // ========== 手动添加 getter 和 setter（替代 Lombok @Data）==========

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }

    // ========== 静态工厂方法 ==========

    /**
     * 静态工厂方法：快速创建分页结果
     *
     * 用法示例：
     *   return Result.success(PageResult.of(list, total, pageNum, pageSize));
     *
     * @param list     当前页数据
     * @param total    总记录数
     * @param pageNum  当前页码
     * @param pageSize 每页大小
     * @return 组装好的PageResult对象
     */
    public static <T> PageResult<T> of(List<T> list, Long total, Integer pageNum, Integer pageSize) {
        PageResult<T> result = new PageResult<>();
        result.setList(list);
        result.setTotal(total);
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        // 计算总页数：总记录数 / 每页大小，向上取整
        result.setTotalPages((int) Math.ceil((double) total / pageSize));
        return result;
    }
}