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
 * @description 地区地址根据上级code查询列表
 * @class AddrPageListQryRequest
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ApiModel("分页查询Request")
public class AddrPageListQryRequest extends AbstractAdminQryRequest {

    /**
     * 上级CodeId
     */
    @ApiModelProperty("上级地址Id")
    private String parentAddrId;

    /**
     * 关键字过滤
     */
    @ApiModelProperty("关键字")
    private String searchCode;

    /**
     * 列表搜索查询默认分页
     *
     * @param page page
     * @return {@link AbstractAdminQryRequest}
     */
    @Override
    public AbstractAdminQryRequest setPage(Boolean page) {
        return super.setPage(Boolean.TRUE);
    }

    @Override
    public Boolean getPage() {
        return Boolean.TRUE;
    }
}
