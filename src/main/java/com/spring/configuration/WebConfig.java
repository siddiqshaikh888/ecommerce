package com.spring.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                //.addResourceLocations("file:C:/ecommerce/uploads/"); // for localhost
        .addResourceLocations("file:/var/app/current/uploads/");       // for live server
        
    }
}


