package com.interviewprep;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class InterviewPrepApplication {

    // Reads app.cors.allowed-origin from application.properties, which itself reads
    // the FRONTEND_URL environment variable in deployment (defaults to localhost:5173 locally).
    @Value("${app.cors.allowed-origin}")
    private String allowedOrigin;

    public static void main(String[] args) {
        SpringApplication.run(InterviewPrepApplication.class, args);
    }

    // Allow the React frontend (local dev server OR deployed Vercel URL) to call the REST APIs
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins(allowedOrigin)
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
            }
        };
    }
}
