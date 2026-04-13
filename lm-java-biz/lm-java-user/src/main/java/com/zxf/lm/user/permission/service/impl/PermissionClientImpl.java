package com.zxf.lm.user.permission.service.impl;

import com.zxf.lm.core.enums.ClientTypeEnum;
import com.zxf.lm.user.api.client.IPermissionClient;
import com.zxf.lm.user.permission.service.IMgmtPermissionService;
import com.zxf.lm.user.permission.service.IOrgPermissionService;
import com.zxf.lm.user.permission.service.IUserPermissionService;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;

/**
 * @author xjr
 */
@Slf4j
@DubboService
public class PermissionClientImpl implements IPermissionClient {

    @Resource
    private IMgmtPermissionService mgmtPermissionService;

    @Resource
    private IUserPermissionService userPermissionService;

    @Resource
    private IOrgPermissionService orgPermissionService;

    @Override
    public List<String> getUserMenuCodePermission(Long userId, ClientTypeEnum clientType) {
        switch (clientType) {
            case MGMT -> {
                return mgmtPermissionService.getUserMenuCodePermission(userId);
            }
            case ORG -> {
                return orgPermissionService.getUserMenuCodePermission(userId);
            }
            case USER -> {
                return userPermissionService.getUserMenuCodePermission(userId);
            }
            default -> {
                return new ArrayList<>();
            }
        }
    }
}
