package com.zxf.lm.core.satoken.model;

import java.io.Serial;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import java.io.Serializable;

/**
 * @author PC
 * @version 1.0
 * @description: TODO
 * @date 2024/6/30 21:51
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class LoginUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 登录时间
     */
    private Long loginTime;

    /**
     * 用户名
     */
    private String account;

    /**
     * 机构名称
     */
    private String orgName;

    /**
     * 机构简称
     */
    private String orgShortName;

    /**
     * 机构等级
     */
    private Integer orgLevel;

    /**
     * 是否为zxf企业
     */
    private boolean isZxf;

}
