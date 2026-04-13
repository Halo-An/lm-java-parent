package com.zxf.lm.gateway.config;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

/**
 * Sa-Token 权限认证全局配置类
 *
 * @author xjr
 */
@Configuration
@Slf4j
public class SaTokenConfigure {

    /**
     * 注册Sa-Token全局过滤器
     */
    @Bean
    public SaReactorFilter getSaReactorFilter(@Value("${sa-token.exclude-uri:/favicon.ico,/gateway/doLogin,/enterprisePuttingConfig/saveComp}") List<String> excludeUri) {
        return new SaReactorFilter()
                // 拦截路由
                .addInclude("/**")
                // 放行路由
                .setExcludeList(excludeUri)
                .setAuth(obj -> SaRouter.match("/**", StpUtil::checkLogin))
                .setError(e -> SaResult.get(401, e.getMessage(), null))
                .setBeforeAuth(r -> {
                    String path = SaHolder.getRequest().getRequestPath();
                    log.info("saToken-请求path: {}", path);
                    // 设置安全响应头
                    SaHolder.getResponse()
                            .setServer("sa-server")
                            // 是否可以在iframe显示视图： DENY=不可以 | SAMEORIGIN=同域下可以 | ALLOW-FROM uri=指定域名下可以
                            .setHeader("X-Frame-Options", "SAMEORIGIN")
                            // 是否启用浏览器默认XSS防护： 0=禁用 | 1=启用 | 1; mode=block 启用, 并在检查到XSS攻击时，停止渲染页面
                            .setHeader("X-XSS-Protection", "1; mode=block")
                            // 禁用浏览器内容嗅探
                            .setHeader("X-Content-Type-Options", "nosniff");
                    if (!isDownloadPath(path)) {
                        SaHolder.getResponse().setHeader("Content-Type", "application/json");
                    }
                });
    }

    private boolean isDownloadPath(String path) {
        return path.contains("downloadFile") || path.contains("imageDownload");
    }

}
