package com.rubikstack.sis.core.addr.controller;

import com.rubikstack.common.log.annotation.MethodCustomLog;
import com.rubikstack.common.tools.base.RestResult;
import com.rubikstack.common.tools.base.response.AdminPageResponse;
import com.rubikstack.sis.core.addr.rest.request.*;
import com.rubikstack.sis.core.addr.rest.response.AddrListResponse;
import com.rubikstack.sis.core.addr.rest.response.AddrTreeResponse;
import com.rubikstack.sis.core.addr.service.AddrAdminService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description XXX用处
 * @class AddrAdminPageController
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:07
 */
@RestController
@RequestMapping(value = "/iss")
@Api(tags = "地区地址管理")
public class AddrAdminPageController {

    private final AddrAdminService addrAdminService;

    public AddrAdminPageController(AddrAdminService addrAdminService) {
        this.addrAdminService = addrAdminService;
    }

    /**
     * 地区地址懒加载左侧树
     *
     * @param request request
     * @return {@link RestResult }<{@link List }<{@link AddrTreeResponse }>>
     */
    @GetMapping("/addr/query/tree")
    @MethodCustomLog(msg = "地址管理-树查询")
    @ApiOperation("地址树查询")
    public RestResult<List<AddrTreeResponse>> lazyQueryTree(AddrLazyTreeQryRequest request){
        return addrAdminService.lazyQueryTree(request);
    }

    /**
     * 地区地址列表查询
     *
     * @param request request
     * @return {@link RestResult }<{@link AdminPageResponse }<{@link AddrListResponse }>>
     */
    @GetMapping("/addr/query/page")
    @MethodCustomLog(msg = "地址管理-列表查询")
    @ApiOperation("地址分页查询")
    public RestResult<AdminPageResponse<AddrListResponse>> pageQuery(AddrPageListQryRequest request){
        return addrAdminService.pageQuery(request);
    }

    /**
     * 新增地址
     *
     * @param request request
     * @return {@link RestResult}<{@link ?}>
     */
    @PostMapping("/addr/add")
    @MethodCustomLog(msg = "新增地址")
    @ApiOperation("新增地址")
    public RestResult<?> add(@RequestBody @Validated AddrAddRequest request){
        return addrAdminService.add(request);
    }

    /**
     * 编辑地址
     *
     * @param request request
     * @return {@link RestResult}<{@link ?}>
     */
    @PutMapping("/addr/edit")
    @MethodCustomLog(msg = "编辑地址")
    @ApiOperation("编辑地址")
    public RestResult<?> edit(@RequestBody @Validated AddrEditRequest request){
        return addrAdminService.edit(request);
    }

    /**
     * 删除地址
     *
     * @param request request
     * @return {@link RestResult}<{@link ?}>
     */
    @DeleteMapping("/addr/del")
    @MethodCustomLog(msg = "删除地址")
    @ApiOperation("删除地址")
    public RestResult<?> del(@Validated AddrDelRequest request){
        return addrAdminService.del(request);
    }
}
