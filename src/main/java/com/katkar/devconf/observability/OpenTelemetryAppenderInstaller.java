package com.katkar.devconf.observability;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/**
 * Boot exports logs over OTLP, but it doesn't collect them. The {@code OTEL} appender in
 * logback-spring.xml does that, once it has Boot's {@link OpenTelemetry}. Each log line
 * keeps its trace ID, so Grafana can jump from a log to its trace.
 */
@Component
@RequiredArgsConstructor
class OpenTelemetryAppenderInstaller implements InitializingBean {

	private final OpenTelemetry openTelemetry;

	@Override
	public void afterPropertiesSet() {
		OpenTelemetryAppender.install(openTelemetry);
	}

}
