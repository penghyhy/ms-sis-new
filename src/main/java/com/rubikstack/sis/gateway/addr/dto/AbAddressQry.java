package com.rubikstack.sis.gateway.addr.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description XXX用处
 * @class AbAddressQry
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:01
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class AbAddressQry implements Serializable {
    /**
     * 主键ID
     */
    private Long incrementId;

    /**
     * 地址ID
     */
    private String addrId;

    /**
     * 地址父级ID
     */
    private String parentAddrId;

    /**
     * 关键字
     */
    private String searchCode;
}
