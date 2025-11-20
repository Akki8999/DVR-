package com.Doritech.Dahua.configurations;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(
                        "http://localhost:4200",
                        "http://localhost:8081",
                        "http://localhost:8080",
                        "https://digitalshealthmonitoring.in"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*")
                .allowCredentials(true);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Use absolute file path to your HLS output directory
        String absolutePath = Paths.get("src/main/resources/static/hls/").toAbsolutePath().toUri().toString();

        registry.addResourceHandler("/hls/**")
                .addResourceLocations(absolutePath)  // serve from actual disk
                .setCachePeriod(0)                   // disable caching
                .resourceChain(true)
                .addResolver(new PathResourceResolver());
    }
}
