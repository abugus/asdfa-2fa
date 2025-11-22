package ru.ugntu.asdfa2fa.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import ru.ugntu.asdfa2fa.entity.User;
import ru.ugntu.asdfa2fa.repository.UserRepository;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserRepository userRepository;
    private final AuthSuccessHandler authSuccessHandler;


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.ALWAYS)
                )
                .authorizeHttpRequests(auth -> auth

                        // Админ-панель — только ADMIN
                        .requestMatchers("/api/admin/**", "/admin.html").hasRole("ADMIN")

                        // Статика — всем
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/welcome.html",
                                "/js/**",
                                "/css/**"
                        ).permitAll()

                        // API OTP и логина — всем
                        .requestMatchers("/api/auth/**").permitAll()

                        // Остальное — авторизация
                        .anyRequest().authenticated()
                )


                // Логин (нужен только для ADMIN)
                .formLogin(login -> login
                        .loginPage("/index.html")
                        .permitAll()
                )

                .logout(l -> l.permitAll());

        return http.build();
    }


    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            User user = userRepository.findByLogin(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getLogin())
                    .password(user.getPasswordHash())
                    .roles(user.getRole())  // важно!
                    .build();
        };
    }

    @Bean
    public static NoOpPasswordEncoder passwordEncoder() {
        return (NoOpPasswordEncoder) NoOpPasswordEncoder.getInstance();
    }
}
