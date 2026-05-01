package com.bibliotheques.gestion_bibliotheques.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadPath = System.getProperty("user.home") 
                            + "/bibliotheque-uploads/";
        
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath);
        // Ainsi /uploads/etudiants/toto.png 
        // → user.home/bibliotheque-uploads/etudiants/toto.png ✅
    }
}