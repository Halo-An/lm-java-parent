package com.zxf.lm.user.demo.controller;

import cn.hutool.core.lang.Snowflake;
import com.zxf.lm.core.domain.ResponseEntity;
import com.zxf.lm.core.enums.DeviceTypeEnum;
import com.zxf.lm.core.enums.ClientTypeEnum;
import com.zxf.lm.core.satoken.utils.LoginHelper;
import com.zxf.lm.user.annotation.ClientTypeAuth;
import com.zxf.lm.user.annotation.MenuPermission;
import com.zxf.lm.user.api.dto.MenuCodeDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: leiming
 * @CreateTime: 2026-04-01  17:34
 */
@Api(tags = "demo控制器")
@Slf4j
@RestController
@RequestMapping("/demo")
public class DemoController {

    @Resource
    private Snowflake snowflake;

    @ApiOperation("demo测试")
    @PostMapping("/test")
    @MenuPermission
    @ClientTypeAuth(allowedClientType = {ClientTypeEnum.MGMT, ClientTypeEnum.ORG}, allowedDeviceType = {DeviceTypeEnum.PC, DeviceTypeEnum.H5})
    public ResponseEntity<Void> test(@RequestBody MenuCodeDTO req) {

        log.info("测试----：userId:{}", LoginHelper.getUserId());
        log.info("测试----：clientType:{}", LoginHelper.getClientType());
        log.info("测试----：雪花id:{}, size:{}", snowflake.nextId(), Long.valueOf(snowflake.nextId()).toString().length());

        return ResponseEntity.ok("success");
    }
}
