package com.rubikstack.sis.core.addr.rest.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description XXX用处
 * @class AddrTreeResponse
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:31
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@ApiModel(value = "地址树Response")
public class AddrTreeResponse implements Serializable {

    /**
     * 地区地址ID
     */
    @ApiModelProperty("地址ID")
    private String addrId;

    /**
     * 地区地址上级ID
     */
    @ApiModelProperty("地址父级ID")
    private String parentAddrId;

    /**
     * 地区地址名称
     */
    @ApiModelProperty("地址名称")
    private String addrName;
}

