package com.pharmacy.configuration;

import java.util.Arrays;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
 
@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {
 
    private static final Long MAX_AGE = 3600L; // 1 hour
 
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
 
        config.setAllowCredentials(true);
 
        config.setAllowedOriginPatterns(Arrays.asList(
                "http://localhost:3000",             
                "https://example.nssorg.com",       
                "https://*.example.nssorg.com/",
                "https://idcards.nssorg.com/",
                "https://*.idcards.nssorg.com/"      
        ));
 
        config.setAllowedHeaders(Arrays.asList(
                HttpHeaders.AUTHORIZATION,
                HttpHeaders.CONTENT_TYPE,
                HttpHeaders.ACCEPT,
                "X-Requested-With",
                "Origin"
        ));
 
        config.setAllowedMethods(Arrays.asList(
                HttpMethod.GET.name(),
                HttpMethod.POST.name(),
                HttpMethod.PUT.name(),
                HttpMethod.DELETE.name(),
                HttpMethod.PATCH.name(),
                HttpMethod.OPTIONS.name()
        ));
 
        config.setMaxAge(MAX_AGE);
 
        source.registerCorsConfiguration("/**", config);
 
        return new CorsFilter(source);
    }
 
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
 
    	registry.addResourceHandler("/**")
        .addResourceLocations("classpath:/static/");
//    	registry.addResourceHandler("/hotel/**")
//    	        .addResourceLocations("file:D://hotelData/");
    }
}