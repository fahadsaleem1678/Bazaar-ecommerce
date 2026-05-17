package com.bazaar.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web Configuration
 * Serves static files from root while keeping API under /api
 * 
 * POLYMORPHISM: This class implements the WebMvcConfigurer interface.
 * The "implements" keyword establishes an "is-a" relationship, allowing
 * this class to be used polymorphically by Spring Framework wherever a
 * WebMvcConfigurer is expected.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * POLYMORPHISM - Method Override:
     * The @Override annotation indicates this method overrides the method
     * defined in the WebMvcConfigurer interface. This demonstrates runtime polymorphism
     * where Spring Framework calls this implementation to configure resource handlers.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve static files from root
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/");
    }
}



