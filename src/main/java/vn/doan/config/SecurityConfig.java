package vn.doan.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
@SuppressWarnings("null")
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Tắt CSRF (Bắt buộc để gửi POST request từ REST Client mà không dính 403)
            .csrf(AbstractHttpConfigurer::disable)
            // 2. Cho phép tự do truy cập các endpoint Auth và H2 Console
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**", "/api/auth/**", "/h2-console/**").permitAll()
                .anyRequest().permitAll() // Tạm thời permitAll hết để bạn test mượt mà các API khác
            )
            // 3. Tắt Frame Options để truy cập được H2 Console UI
            .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }
}