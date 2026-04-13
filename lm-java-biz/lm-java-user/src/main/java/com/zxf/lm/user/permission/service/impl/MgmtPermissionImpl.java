package com.zxf.lm.user.permission.service.impl;

import com.zxf.lm.user.permission.service.IMgmtPermissionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import java.util.ArrayList;
import java.util.List;

/**
 * @author xjr
 */
@Slf4j
@DubboService
public class MgmtPermissionImpl implements IMgmtPermissionService {

    @Override
    public List<String> getUserMenuCodePermission(Long userId) {

        return new ArrayList<>();
    }


}
