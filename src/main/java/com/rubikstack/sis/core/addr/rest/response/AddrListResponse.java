package com.rubikstack.sis.core.addr.rest.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description XXX用处
 * @class AddrListResponse
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:31
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@ApiModel(value = "地址列表Response")
public class AddrListResponse implements Serializable {

    /**
     * 地区地址主键ID
     */
    @ApiModelProperty("主键id")
    private Long incrementId;

    /**
     * 地址ID
     */
    @ApiModelProperty("地址ID")
    private String addrId;

    /**
     * 地址父级ID
     */
    @ApiModelProperty("地址父级ID")
    private String parentAddrId;

    /**
     * 地址编码
     */
    @ApiModelProperty("地址编码")
    private String addrCode;

    /**
     * 地址名称
     */
    @ApiModelProperty("地址名称")
    private String addrName;

    /**
     * 地址全称
     */
    @ApiModelProperty("地址全称")
    private String addrFullName;

    /**
     * 地址级别
     */
    @ApiModelProperty("地址级别")
    private String addrLevel;

    /**
     * 地址类型
     */
    @ApiModelProperty("地址类型")
    private String addrType;

    /**
     * 显示排序序号
     */
    @ApiModelProperty("显示排序序号")
    private Integer displaySortId;

    /**
     * 汉字输入码一
     */
    @ApiModelProperty("汉字输入码一")
    private String searchCode1;

    /**
     * 汉字输入码二
     */
    @ApiModelProperty("汉字输入码二")
    private String searchCode2;

    /**
     * 汉字输入码三
     */
    @ApiModelProperty("汉字输入码三")
    private String searchCode3;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private Date createTime;

    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    private String creator;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private Date updateTime;

    /**
     * 更新人
     */
    @ApiModelProperty("更新人")
    private String updater;
}
