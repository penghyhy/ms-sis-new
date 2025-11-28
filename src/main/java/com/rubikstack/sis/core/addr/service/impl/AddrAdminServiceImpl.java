package com.rubikstack.sis.core.addr.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.rubikstack.common.tools.StringTools;
import com.rubikstack.common.tools.base.RestResult;
import com.rubikstack.common.tools.base.response.AdminPageResponse;
import com.rubikstack.sis.config.SysParamConfig;
import com.rubikstack.sis.constants.MsIssConstants;
import com.rubikstack.sis.core.addr.rest.cvt.AddrCvt;
import com.rubikstack.sis.core.addr.rest.request.*;
import com.rubikstack.sis.core.addr.rest.response.AddrListResponse;
import com.rubikstack.sis.core.addr.rest.response.AddrTreeResponse;
import com.rubikstack.sis.core.addr.service.AddrAdminService;
import com.rubikstack.sis.gateway.addr.AbAddressGateway;
import com.rubikstack.sis.gateway.addr.dto.AbAddressQry;
import com.rubikstack.sis.gateway.addr.mapper.entity.AbAddress;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description XXX用处
 * @class AddrAdminServiceImpl
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:46
 */
@Service
public class AddrAdminServiceImpl implements AddrAdminService {

    @Resource
    private AbAddressGateway abAddressGateway;

    @Resource
    private SysParamConfig sysParamConfig;

    @Override
    public RestResult<List<AddrTreeResponse>> lazyQueryTree(AddrLazyTreeQryRequest request) {
        AbAddressQry qry = AddrCvt.requestCvt(request);
        if (StringTools.isEmpty(qry.getParentAddrId())) {
            // 如果上级参数未传递默认查询第一级列表（懒加载树的模式）
            qry.setParentAddrId(MsIssConstants.ROOT_ADDR_ID);
        }
        List<AbAddress> abAddressList = abAddressGateway.selectList(qry);
        if (CollUtil.isEmpty(abAddressList)) {
            return RestResult.success(Lists.newArrayList());
        }
        return RestResult.success(abAddressList.stream().map(AddrCvt::treeResponseCvt).collect(Collectors.toList()));
    }

    @Override
    public RestResult<AdminPageResponse<AddrListResponse>> pageQuery(AddrPageListQryRequest request) {
        request.validatePageSize(sysParamConfig.getPageMaxSize());
        AbAddressQry qry = AddrCvt.requestCvt(request);
        if (StringTools.isEmpty(qry.getParentAddrId())) {
            // 如果上级参数未传递默认查询第一级列表（懒加载树的模式）
            qry.setParentAddrId(MsIssConstants.ROOT_ADDR_ID);
        }
        PageHelper.startPage(request.getPageNum(), request.getPageSize(), request.getPage());
        List<AbAddress> abAddressList = abAddressGateway.selectList(qry);
        PageInfo<AbAddress> page = new PageInfo<>(abAddressList);
        if (CollUtil.isEmpty(abAddressList)) {
            return RestResult.success(new AdminPageResponse<>(page, Lists.newArrayList()));
        }
        List<AddrListResponse> list = abAddressList.stream().map(AddrCvt::listResponseCvt).collect(Collectors.toList());
        return RestResult.success(new AdminPageResponse<>(page, list));
    }

    @Override
    public RestResult<?> add(AddrAddRequest request) {
        return null;
    }

    @Override
    public RestResult<?> edit(AddrEditRequest request) {
        return null;
    }

    @Override
    public RestResult<?> del(AddrDelRequest request) {
        return null;
    }
}
