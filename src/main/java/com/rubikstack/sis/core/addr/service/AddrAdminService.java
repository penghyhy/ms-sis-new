package com.rubikstack.sis.core.addr.service;

import com.rubikstack.common.tools.base.RestResult;
import com.rubikstack.common.tools.base.response.AdminPageResponse;
import com.rubikstack.sis.core.addr.rest.request.*;
import com.rubikstack.sis.core.addr.rest.response.AddrListResponse;
import com.rubikstack.sis.core.addr.rest.response.AddrTreeResponse;

import java.util.List;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description XXX用处
 * @interface AddrAdminService
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:08
 */
public interface AddrAdminService {

    /**
     * 地区地址懒加载左侧树
     *
     * @param request request
     * @return {@link RestResult }<{@link List }<{@link AddrTreeResponse }>>
     */
    RestResult<List<AddrTreeResponse>> lazyQueryTree(AddrLazyTreeQryRequest request);

    /**
     * 地区地址列表查询
     *
     * @param request request
     * @return {@link RestResult }<{@link AdminPageResponse }<{@link AddrListResponse }>>
     */
    RestResult<AdminPageResponse<AddrListResponse>> pageQuery(AddrPageListQryRequest request);

    /**
     * 新增地址
     *
     * @param request request
     * @return {@link RestResult}<{@link ?}>
     */
    RestResult<?> add(AddrAddRequest request);

    /**
     * 编辑地址
     *
     * @param request request
     * @return {@link RestResult}<{@link ?}>
     */
    RestResult<?> edit(AddrEditRequest request);

    /**
     * 删除地址
     *
     * @param request request
     * @return {@link RestResult}<{@link ?}>
     */
    RestResult<?> del(AddrDelRequest request);
}
