package com.zxf.lm.user.api.client;

import com.zxf.lm.core.enums.ClientTypeEnum;
import java.util.List;

/**
 * 权限服务类
 *
 * @author xjr
 */
public interface IPermissionClient {

    List<String> getUserMenuCodePermission(Long userId, ClientTypeEnum clientTypeEnum);

}
