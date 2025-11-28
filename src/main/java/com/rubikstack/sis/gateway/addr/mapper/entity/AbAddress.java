package com.rubikstack.sis.gateway.addr.mapper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description 地区地址实体
 * @class AbAddress
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 21:00
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("pf_address")
public class AbAddress implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 自增长主键
     */
    @TableId(value = "increment_id", type = IdType.AUTO)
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
     * 地址编码
     */
    private String addrCode;

    /**
     * 地址名称
     */
    private String addrName;

    /**
     * 地址全称
     */
    private String addrFullName;

    /**
     * 地址级别
     */
    private String addrLevel;

    /**
     * 地址类型
     */
    private String addrType;

    /**
     * 显示排序序号
     */
    private Integer displaySortId;

    /**
     * 汉字输入码一
     */
    private String searchCode1;

    /**
     * 汉字输入码二
     */
    private String searchCode2;

    /**
     * 汉字输入码三
     */
    private String searchCode3;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 创建人
     */
    private String creator;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 更新人
     */
    private String updater;

    /**
     * 是否删除标识（已删除数据会在某个时间节点后被清除数据库-物理删除）
     */
    @TableLogic
    private Boolean isDeleted;
}

