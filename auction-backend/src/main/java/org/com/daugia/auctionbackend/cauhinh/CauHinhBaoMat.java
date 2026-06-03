package org.com.daugia.auctionbackend.cauhinh;

import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class CauHinhBaoMat {

    @Bean
    public SecurityFilterChain chuoiLocBaoMat(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults()) // Kích hoạt CORS với cấu hình Bean bên dưới
                .authorizeHttpRequests(yeuCau -> yeuCau
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/xacthuc/**").permitAll()
                        .requestMatchers("/api/auctions/**").permitAll()
                        .requestMatchers("/api/admin/**").access((authentication, context) -> {
                            HttpSession session = context.getRequest().getSession(false);
                            boolean laQuanTriVien = session != null
                                    && "QuanTriVien".equals(session.getAttribute("ADMIN_ROLE"));
                            return new AuthorizationDecision(laQuanTriVien);
                        })
                        .anyRequest().denyAll()
                );

        return http.build();
    }

    // Cấu hình cụ thể cho CORS
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Cho phép Frontend Admin(5173) và Frontend Client (5174) truy cập
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173", "http://localhost:5174"));
        // Cho phép các phương thức
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // Cho phép gửi credentials (session/cookie)
        configuration.setAllowCredentials(true);
        // Cho phép các header cần thiết
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Cache-Control", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}