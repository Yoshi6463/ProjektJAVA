package pl.salon.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt dla nowych haseł
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // jeżeli używasz H2 konsoli, pozwól na jej działanie (opcjonalne)
                .csrf(csrf -> csrf
                        // jeśli nie masz H2, można usunąć poniższą linię
                        .ignoringRequestMatchers("/h2-console/**")
                )
                .headers(headers -> headers
                        // żeby H2 console (frame) działało
                        .frameOptions(frame -> frame.sameOrigin())
                )
                .authorizeHttpRequests(auth -> auth
                        // jawnie dopuszczamy GET/POST rejestracji oraz zasoby statyczne
                        .requestMatchers(
                                "/", "/login", "/login-process",
                                "/games", "/games/**",
                                "/error", "/css/**", "/js/**",
                                "/images/**"
                        ).permitAll()
                        // dodatkowo dopuszczamy zarówno GET jak i POST dla rejestracji
                        .requestMatchers(HttpMethod.GET, "/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/register/process").permitAll()
                        // wszystkie pozostałe żądania wymagają uwierzytelnienia
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login-process")
                        .defaultSuccessUrl("/games", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/?logout")
                        .permitAll()
                );

        return http.build();
    }
}