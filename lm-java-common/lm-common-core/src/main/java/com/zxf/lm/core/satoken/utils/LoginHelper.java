package com.zxf.lm.core.satoken.utils;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.zxf.lm.core.enums.ClientTypeEnum;
import com.zxf.lm.core.enums.DeviceTypeEnum;
import com.zxf.lm.core.exception.BusinessException;
import com.zxf.lm.core.satoken.model.LoginUser;
import com.zxf.lm.core.utils.StringUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.rpc.RpcContext;
import java.util.Objects;

/**
 * 说明
 * 说明
 * 说明
 * 说明
 * 说明
 * 说明
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Slf4j
public class LoginHelper {

    public static final String LOGIN_USER_KEY = "loginUser";

    /**
     * 说明
     * 说明
     */
    private static final ThreadLocal<LoginUser> LOCAL = new ThreadLocal<>();

    /**
     * 说明
     * 说明
     *
     * @param sp 参数
     * 说明
     */
    public static void putSpLoginUser(LoginUser sp) {
        LOCAL.set(sp);
    }

    /**
     * 说明
     *
     * @param enterpriseId 参数
     */
    public static void putSpLoginUserEnterpriseId(Long enterpriseId) {
        LoginUser loginUser = getSpLoginUser();
        if (loginUser == null) {
            loginUser = new LoginUser();
        }
        loginUser.setTenantId(enterpriseId);
        putSpLoginUser(loginUser);
    }

    /**
     * 说明
     */
    public static void clear() {
        LOCAL.remove();
    }

    /**
     * 说明
     *
     * @return 返回值
     */
    public static LoginUser getSpLoginUser() {
        return LOCAL.get();
    }

    /**
     * 说明
     *
     * @return 返回值
     */
    public static Long getSpEnterpriseId() {
        LoginUser loginUser = getSpLoginUser();
        return loginUser == null ? null : loginUser.getTenantId();
    }

    /**
     * 说明
     */
    public static LoginUser getLoginUser() {
        try {
            SaSession session = StpUtil.getTokenSession();
            if (ObjectUtil.isNull(session)) {
                return null;
            }

// 说明
// 说明
// 说明

            return (LoginUser) session.get(LOGIN_USER_KEY);
        } catch (Exception e) {
            String justCreated = RpcContext.getServerAttachment().getAttachment(LOGIN_USER_KEY);
            if (StringUtils.isNotEmpty(justCreated)) {
                return JSON.parseObject(justCreated, LoginUser.class);
            }
            log.error("鐠囪褰囬悽銊﹀煕娣団剝浼呮径杈Е");
            throw e;
        }
    }




    /**
     * 说明
     */
    public static LoginUser getLoginUser(String token) {
        if (StringUtils.isEmpty(token)) {
            return null;
        }
        if (token.toLowerCase().startsWith("bearer ")) {
            token = token.substring("Bearer ".length());
        }
        SaSession session = StpUtil.getTokenSessionByToken(token.trim());
        if (ObjectUtil.isNull(session)) {
            return null;
        }
        return (LoginUser) session.get(LOGIN_USER_KEY);
    }

    public static ClientTypeEnum getClientType() {
        try {
            SaSession session = StpUtil.getTokenSession();
            if (ObjectUtil.isNull(session)) {
                return null;
            }
            return ClientTypeEnum.valueOf(session.getString("client_type"));
        } catch (Exception e) {
            log.error("鐠囪褰囬悽銊﹀煕娣団剝浼呮径杈Е");
            throw e;
        }
    }

    public static DeviceTypeEnum getDeviceType() {
        try {
            SaSession session = StpUtil.getTokenSession();
            if (ObjectUtil.isNull(session)) {
                return null;
            }
            return DeviceTypeEnum.valueOf(session.getString("device_type"));
        } catch (Exception e) {
            log.error("鐠囪褰囬悽銊﹀煕娣団剝浼呮径杈Е");
            throw e;
        }
    }

    /**
     * 说明
     */
    public static Long getUserId() {
        return Objects.requireNonNull(getLoginUser()).getUserId();
    }

    /**
     * 说明
     */
    public static String getUserName() {
        return Objects.requireNonNull(getLoginUser()).getAccount();
    }

    /**
     * 说明
     */
    public static Long getEnterpriseId() {
        return Objects.requireNonNull(getLoginUser()).getTenantId();
    }

    /**
     * 说明
     */
    public static Long getDeptId() {
        return Objects.requireNonNull(getLoginUser()).getDeptId();
    }


    /**
     * 说明
     *
     * @return 返回值
     */
    public static boolean isLogin() {
        return StpUtil.isLogin();
    }

    /**
     * 说明
     *
     * @return 返回值
     */
    public static boolean isZxf() {
        return Objects.requireNonNull(getLoginUser()).isZxf();
    }

    /**
     * 说明
     *
     * @return 返回值
     */
    public static Integer getOrgLevel() {
        return Objects.requireNonNull(getLoginUser()).getOrgLevel();
    }

    /**
     * 说明
     *
     * @return 返回值
     */
    public static String getEnterpriseName() {
        return Objects.requireNonNull(getLoginUser()).getOrgName();
    }

    /**
     * 说明
     *
     * @return 返回值
     */
    public static String getEnterpriseShortName() {
        return Objects.requireNonNull(getLoginUser()).getOrgShortName();
    }

    /**
     * 说明
     *
     * @return 返回值
     */
    public static LoginUser getLoginUserInfo() {
        LoginUser loginUser = getLoginUser();
        if (Objects.isNull(loginUser)) {
            throw new BusinessException("Current user not found");
        }
        return loginUser;
    }


    /**
     * 说明
     * 说明
     *
     * @param loginUser 参数
     */
    public static void putRpcContext(LoginUser loginUser) {
        RpcContext.getServerAttachment().setAttachment(LOGIN_USER_KEY, JSON.toJSONString(loginUser));
    }

}
