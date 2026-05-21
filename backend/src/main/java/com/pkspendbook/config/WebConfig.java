package com.pkspendbook.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) {
                        try {
                            Resource requested = super.getResource(resourcePath, location);
                            if (requested != null) {
                                return requested;
                            }
                            if (resourcePath.startsWith("api/") || resourcePath.startsWith("h2-console")) {
                                return null;
                            }
                            return new ClassPathResource("/static/index.html");
                        } catch (Exception ex) {
                            return null;
                        }
                    }
                });
    }
}
