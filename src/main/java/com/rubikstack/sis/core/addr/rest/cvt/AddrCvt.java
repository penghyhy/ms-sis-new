package com.rubikstack.sis.core.addr.rest.cvt;

import com.rubikstack.sis.core.addr.rest.request.AddrLazyTreeQryRequest;
import com.rubikstack.sis.core.addr.rest.request.AddrPageListQryRequest;
import com.rubikstack.sis.core.addr.rest.response.AddrListResponse;
import com.rubikstack.sis.core.addr.rest.response.AddrTreeResponse;
import com.rubikstack.sis.gateway.addr.dto.AbAddressQry;
import com.rubikstack.sis.gateway.addr.mapper.entity.AbAddress;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description XXX用处
 * @class AddrCvt
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:49
 */
public class AddrCvt {

    public static AbAddressQry requestCvt(AddrLazyTreeQryRequest request) {
        AbAddressQry qry = new AbAddressQry();
        qry.setParentAddrId(request.getParentAddrId());
        return qry;
    }

    public static AbAddressQry requestCvt(AddrPageListQryRequest request) {
        AbAddressQry qry = new AbAddressQry();
        qry.setParentAddrId(request.getParentAddrId());
        qry.setSearchCode(request.getSearchCode());
        return qry;
    }

    public static AddrTreeResponse treeResponseCvt(AbAddress address) {
        AddrTreeResponse response = new AddrTreeResponse();
        response.setAddrId(address.getAddrId());
        response.setParentAddrId(address.getParentAddrId());
        response.setAddrName(address.getAddrName());
        return response;
    }

    public static AddrListResponse listResponseCvt(AbAddress address) {
        AddrListResponse response = new AddrListResponse();
        response.setIncrementId(address.getIncrementId());
        response.setAddrId(address.getAddrId());
        response.setParentAddrId(address.getParentAddrId());
        response.setAddrCode(address.getAddrCode());
        response.setAddrName(address.getAddrName());
        response.setAddrFullName(address.getAddrFullName());
        response.setAddrLevel(address.getAddrLevel());
        response.setAddrType(address.getAddrType());
        response.setDisplaySortId(address.getDisplaySortId());
        response.setSearchCode1(address.getSearchCode1());
        response.setSearchCode2(address.getSearchCode2());
        response.setSearchCode3(address.getSearchCode3());
        response.setCreator(address.getCreator());
        response.setUpdater(address.getUpdater());
        response.setCreateTime(address.getCreateTime());
        response.setUpdateTime(address.getUpdateTime());
        return response;
    }

}
