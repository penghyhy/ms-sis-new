package com.rubikstack.sis.core.addr.rest.request;

import com.rubikstack.common.tools.base.request.AbstractAdminQryRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description 地区地址懒加载地区树
 * @class AddrLazyTreeQryRequest
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ApiModel("地址树Request")
public class AddrLazyTreeQryRequest extends AbstractAdminQryRequest {

    /**
     * 上级CodeId / 不传默认加载第一级字典（上级菜单为*）
     */
    @ApiModelProperty("上级地址Id")
    private String parentAddrId;

    /**
     * 当前查询不分页
     *
     * @param page page
     * @return {@link AbstractAdminQryRequest}
     */
    @Override
    public AbstractAdminQryRequest setPage(Boolean page) {
        return super.setPage(Boolean.FALSE);
    }
}
