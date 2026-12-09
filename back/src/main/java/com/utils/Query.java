
package com.utils;

import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.baomidou.mybatisplus.plugins.Page;

/**
 * 查询参数
 */
public class Query<T> extends LinkedHashMap<String, Object> {
	private static final long serialVersionUID = 1L;
    /**
     * mybatis-plus分页参数
     */
    private Page<T> page;
    /**
     * 当前页码
     */
    private int currPage = 1;
    /**
     * 每页条数
     */
    private int limit = 10;

    public Query(JQPageInfo pageInfo) {
    	//分页参数
        if(pageInfo.getPage()!= null){
            currPage = pageInfo.getPage();
        }
        if(pageInfo.getLimit()!= null){
            limit = pageInfo.getLimit();
        }

    
        //排序字段走标识符守卫（白名单校验），方向只认 asc/desc，不再用黑名单过滤
        String sidx = sanitizeSortField(pageInfo.getSidx());
        String order = sanitizeOrder(pageInfo.getOrder());


        //mybatis-plus分页
        this.page = new Page<>(currPage, limit);

        //排序
        if(StringUtils.isNotBlank(sidx) && StringUtils.isNotBlank(order)){
            this.page.setOrderByField(sidx);
            this.page.setAsc("ASC".equalsIgnoreCase(order));
        }
    }
    
    
    public Query(Map<String, Object> params){
        this.putAll(params);

        // 分页参数：原来是强转 String 再 parseInt，负数/超大值会让 Page 构造异常或一次拉全表
        if(params.get("page") != null){
            currPage = parsePositive(params.get("page"), currPage, 100000);
        }
        if(params.get("limit") != null){
            limit = parsePositive(params.get("limit"), limit, 1000);
        }

        this.put("offset", (currPage - 1) * limit);
        this.put("page", currPage);
        this.put("limit", limit);

        //排序字段走标识符守卫（白名单校验），方向只认 asc/desc，不再用黑名单过滤
        String sidx = sanitizeSortField((String)params.get("sidx"));
        String order = sanitizeOrder((String)params.get("order"));
        this.put("sidx", sidx);
        this.put("order", order);

        //mybatis-plus分页
        this.page = new Page<>(currPage, limit);

        //排序
        if(StringUtils.isNotBlank(sidx) && StringUtils.isNotBlank(order)){
            this.page.setOrderByField(sidx);
            this.page.setAsc("ASC".equalsIgnoreCase(order));
        }

    }

    private static String sanitizeSortField(String sidx) {
        if (StringUtils.isBlank(sidx)) {
            return sidx;
        }
        return SqlIdentifierGuard.requireSafeIdentifier(sidx, "排序字段");
    }

    private static String sanitizeOrder(String order) {
        return "desc".equalsIgnoreCase(order) ? "DESC" : "ASC";
    }

    private static int parsePositive(Object value, int defaultValue, int max) {
        try {
            int n = Integer.parseInt(String.valueOf(value));
            if (n <= 0) return defaultValue;
            return Math.min(n, max);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public Page<T> getPage() {
        return page;
    }

    public int getCurrPage() {
        return currPage;
    }

    public int getLimit() {
        return limit;
    }
}
