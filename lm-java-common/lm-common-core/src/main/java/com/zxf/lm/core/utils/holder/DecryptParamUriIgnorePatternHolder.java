package com.zxf.lm.core.utils.holder;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;
import java.util.regex.Pattern;

/**
 * 参数解密uri过滤配置
 *
 * @author xjr
 */
@Data
@Component
@RefreshScope
public class DecryptParamUriIgnorePatternHolder {

    /**
     * 默认uri过滤配置
     */
    private static final String DEFAULT_IGNORE_PATTERN = "\\.(js|css|png|html|jpe?g|gif)$|/monitor/|/actuator/*";

    /**
     * 参数解密开关
     */
    @Value("${decrypt-param.enable:true}")
    private boolean decryptParam;

    /**
     * uri过滤uri动态配置
     */
    @Value(value = "${decrypt-param.ignore-url:''}")
    private String pattern;

    public Pattern getPattern() {
        if (StringUtils.isEmpty(pattern)) {
            return Pattern.compile(DEFAULT_IGNORE_PATTERN);
        }

        return Pattern.compile(pattern);
    }

}
