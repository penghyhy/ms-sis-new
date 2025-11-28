package com.rubikstack.sis.gateway.addr;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.rubikstack.sis.gateway.addr.dto.AbAddressQry;
import com.rubikstack.sis.gateway.addr.mapper.entity.AbAddress;

import java.util.List;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description XXX用处
 * @interface AbAddressGateway
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:01
 */
public interface AbAddressGateway extends IService<AbAddress> {

    /**
     * list查询
     *
     * @param query query
     * @return {@link List }<{@link AbAddress }>
     */
    List<AbAddress> selectList(AbAddressQry query);

    /**
     * lambdaQueryWrapper
     *
     * @return {@link LambdaQueryWrapper}<{@link AbAddress}>
     */
    default LambdaQueryWrapper<AbAddress> lambdaQueryWrapper() {
        return new QueryWrapper<AbAddress>().lambda();
    }
}
