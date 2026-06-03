package org.com.daugia.auctionbackend.cauhinh;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

@Configuration
public class CauHinhCors {

    @Bean
    public CorsConfigurationSource nguonCauHinhCors() {
        CorsConfiguration cauHinh = new CorsConfiguration();

        cauHinh.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:5174"));
        cauHinh.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cauHinh.setAllowedHeaders(List.of("*"));
        cauHinh.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource nguon = new UrlBasedCorsConfigurationSource();
        nguon.registerCorsConfiguration("/**", cauHinh);

        return nguon;
    }
}
