package com.zxf.lm.user.permission.service;

import java.util.List;

/**
 * @Author: leiming
 * @CreateTime: 2026-04-03  15:08
 */
public interface IUserPermissionService {

    List<String> getUserMenuCodePermission(Long userId);
}
