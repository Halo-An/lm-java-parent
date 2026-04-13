package com.zxf.lm.core.satoken.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import java.io.Serial;
import java.io.Serializable;

/**
 * 用户端登录用户模型
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class UserLoginUser extends LoginUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String name;

    private String xxx;

}
