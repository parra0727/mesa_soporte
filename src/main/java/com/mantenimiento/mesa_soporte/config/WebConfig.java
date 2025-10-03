/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.config.WebConfig
 *  org.springframework.context.annotation.Configuration
 *  org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
 *  org.springframework.web.servlet.config.annotation.WebMvcConfigurer
 */
package com.mantenimiento.mesa_soporte.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig
implements WebMvcConfigurer {
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(new String[]{"/css/**"}).addResourceLocations(new String[]{"classpath:/static/css/", "classpath:/resources/css/"}).setCachePeriod(Integer.valueOf(0));
        registry.addResourceHandler(new String[]{"/js/**"}).addResourceLocations(new String[]{"classpath:/static/js/", "classpath:/resources/js/"}).setCachePeriod(Integer.valueOf(0));
        registry.addResourceHandler(new String[]{"/images/**"}).addResourceLocations(new String[]{"classpath:/static/images/", "classpath:/resources/images/"}).setCachePeriod(Integer.valueOf(0));
    }
}

