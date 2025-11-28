package com.rubikstack.sis.core.addr.rest.request;

import com.rubikstack.common.tools.base.request.AbstractAdminRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description XXX用处
 * @class AddrAddRequest
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:19
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class AddrAddRequest extends AbstractAdminRequest {
    private String addrId;
}
