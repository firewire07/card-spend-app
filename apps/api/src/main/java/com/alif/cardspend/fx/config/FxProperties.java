package com.alif.cardspend.fx.config;

import java.net.URI;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "fx")
public record FxProperties(URI baseUrl, Duration connectTimeout, Duration readTimeout) {}
