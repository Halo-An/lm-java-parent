package com.zxf.lm.user.api.dto;

import com.zxf.lm.user.annotation.MenuCodeValue;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 角色菜单权限校验menuCode传输类，拦截逻辑详见MenuPermissionAspect
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("MenuCode传输类")
public class MenuCodeDTO {

    @ApiModelProperty("菜单menuCode值")
    @MenuCodeValue
    private String menuCode;
}
