package com.jos.ant.shared.infrastructure.config;

import com.jos.ant.auth.infrastructure.properties.AuthProperties;
import com.jos.ant.shared.infrastructure.properties.SwaggerProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties( { AuthProperties.class, SwaggerProperties.class } )
public class PropertiesConfig
{
    // Marker configuration for properties registration
}
