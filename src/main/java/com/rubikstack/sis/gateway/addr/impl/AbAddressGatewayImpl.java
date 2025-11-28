package com.rubikstack.sis.gateway.addr.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rubikstack.common.tools.StringTools;
import com.rubikstack.sis.gateway.addr.AbAddressGateway;
import com.rubikstack.sis.gateway.addr.dto.AbAddressQry;
import com.rubikstack.sis.gateway.addr.mapper.AdAddressMapper;
import com.rubikstack.sis.gateway.addr.mapper.entity.AbAddress;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description XXX用处
 * @class AbAddressGatewayImpl
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:03
 */
@Component
public class AbAddressGatewayImpl extends ServiceImpl<AdAddressMapper, AbAddress> implements AbAddressGateway {

    @Override
    public List<AbAddress> selectList(AbAddressQry query) {
        LambdaQueryWrapper<AbAddress> lambdaQueryWrapper = lambdaQueryWrapper()
                .eq(null != query.getIncrementId(), AbAddress::getIncrementId, query.getIncrementId())
                .eq(StringTools.isNotEmpty(query.getAddrId()), AbAddress::getAddrId, query.getAddrId())
                .eq(StringTools.isNotEmpty(query.getParentAddrId()), AbAddress::getParentAddrId, query.getParentAddrId());
        if (StringTools.isNotEmpty(query.getSearchCode())) {
            lambdaQueryWrapper.nested(wrapper -> wrapper
                    .likeRight(AbAddress::getSearchCode1, query.getSearchCode())
                    .or().likeRight(AbAddress::getSearchCode2, query.getSearchCode())
                    .or().likeRight(AbAddress::getSearchCode3, query.getSearchCode()));
        }
        lambdaQueryWrapper
                .orderByAsc(AbAddress::getDisplaySortId)
                .orderByAsc(AbAddress::getAddrCode)
                .orderByDesc(AbAddress::getCreateTime);
        return baseMapper.selectList(lambdaQueryWrapper);
    }
}
