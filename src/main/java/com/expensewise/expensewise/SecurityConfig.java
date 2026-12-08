
package com.expensewise.expensewise;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.expensewise.expensewise.service.LoginAttemptService;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            LoginAttemptService loginAttemptService) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/",
                    "/login",
                    "/register",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/favicon.ico"
                ).permitAll()
                .anyRequest().authenticated()
            )

            .addFilterBefore(
            	    new LoginAttemptFilter(loginAttemptService),
            	    UsernamePasswordAuthenticationFilter.class
            	)

            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")

                .successHandler((request, response, authentication) -> {
                    String key = LoginAttemptFilter.createKey(
                        authentication.getName(),
                        request.getRemoteAddr()
                    );

                    loginAttemptService.loginSucceeded(key);

                    response.sendRedirect(
                        request.getContextPath()
                            + "/transactions/dashboard"
                    );
                })

                .failureHandler((request, response, exception) -> {
                    String username = request.getParameter("username");

                    if (username != null && !username.isBlank()) {
                        String key = LoginAttemptFilter.createKey(
                            username, request.getRemoteAddr()
                        );

                        loginAttemptService.loginFailed(key);
                    }

                    response.sendRedirect(
                        request.getContextPath() + "/login?error"
                    );
                })

                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}
