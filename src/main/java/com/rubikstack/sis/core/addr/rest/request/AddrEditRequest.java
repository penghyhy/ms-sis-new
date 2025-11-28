package com.rubikstack.sis.core.addr.rest.request;

import com.rubikstack.common.tools.base.validator.annotation.PFNotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description 地区地址编辑Request
 * @class AddrEditRequest
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:30
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class AddrEditRequest extends AddrAddRequest {

    /**
     * 自增长主键
     */
    @PFNotEmpty(message = "地区地址ID")
    private Long incrementId;
}