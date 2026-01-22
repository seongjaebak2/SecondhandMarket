package com.forum.project.config;

import com.forum.project.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // CSRF 비활성화 (개발 편의를 위해)
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/mypage", "/mypage/**").authenticated()
                        .requestMatchers("/api/replies/**").authenticated()

                        .requestMatchers("/file/download").permitAll()

                        .requestMatchers("/board/register", "/board/edit", "/board/delete").hasRole("USER") // 게시글 작성은 USER 권한 필요
                        .requestMatchers("/", "/board/list", "/board/view", "/join", "/login", "/css/**", "/js/**").permitAll() // 메인, 목록, 상세, 가입, 로그인, 정적 리소스는 전체 허용
                        .anyRequest().authenticated()
                )
                .formLogin(formLogin -> formLogin
                        .loginPage("/login") // 커스텀 로그인 페이지
                        .loginProcessingUrl("/loginProcess") // 로그인 폼 action
                        .defaultSuccessUrl("/board/list", true) // 로그인 성공 시 리다이렉트 경로
                        .failureUrl("/login?error=true") // 로그인 실패 시 경로
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/board/list") // 로그아웃 성공 시 리다이렉트 경로
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }
}