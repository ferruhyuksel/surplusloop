package com.surplusloop.config;

import com.surplusloop.auth.infrastructure.DevHeaderAuthenticationFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * DevHeaderAuthenticationFilter bir @Component olduğu için Spring Boot onu ayrıca servlet filtresi
 * olarak da kaydeder. Sadece Security zincirinde çalışsın diye otomatik kaydı kapatıyoruz.
 */
@Configuration
@Profile({"dev", "test"})
public class DevAuthFilterRegistrationConfig {
    @Bean
    public FilterRegistrationBean<DevHeaderAuthenticationFilter> devHeaderFilterRegistration(DevHeaderAuthenticationFilter filter) {
        FilterRegistrationBean<DevHeaderAuthenticationFilter> reg = new FilterRegistrationBean<>(filter);
        reg.setEnabled(false);
        return reg;
    }
}
