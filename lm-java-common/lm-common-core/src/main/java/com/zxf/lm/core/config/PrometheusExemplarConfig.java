package com.zxf.lm.core.config;

import io.micrometer.core.instrument.Clock;
import io.micrometer.prometheus.PrometheusConfig;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import io.opentelemetry.api.trace.Span;
import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.exemplars.DefaultExemplarSampler;
import io.prometheus.client.exemplars.tracer.otel_agent.OpenTelemetryAgentSpanContextSupplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 监控配置
 *
 * @author dl
 */
@Configuration
public class PrometheusExemplarConfig {

    /**
     * 配置prometheus监控
     *
     * @param prometheusConfig   prometheus配置
     * @param collectorRegistry  收集器
     * @param clock              时钟
     * @return prometheus监控
     */
    @Bean
    public PrometheusMeterRegistry prometheusMeterRegistryWithExemplar(PrometheusConfig prometheusConfig,
                                                                       CollectorRegistry collectorRegistry,
                                                                       Clock clock) {
        try {
            // 检查 OpenTelemetry 类是否存在
            Class.forName("io.opentelemetry.javaagent.shaded.io.opentelemetry.api.trace.Span");

            // 如果类存在，则使用 Exemplar 配置
            return new PrometheusMeterRegistry(prometheusConfig, collectorRegistry,
                    clock, new DefaultExemplarSampler(new OpenTelemetryAgentSpanContextSupplier() {
                        @Override
                        public String getTraceId() {
                            if (!Span.current().getSpanContext().isSampled()) {
                                return null;
                            }
                            return super.getTraceId();
                        }
                    })
                );
        } catch (ClassNotFoundException e) {
            // 如果类不存在，使用默认配置
            return new PrometheusMeterRegistry(prometheusConfig, collectorRegistry, clock);
        }
    }
}
