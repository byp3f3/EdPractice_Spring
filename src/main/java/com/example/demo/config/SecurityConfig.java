package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                .antMatchers("/register", "/login", "/static/**", "/css/**", "/js/**").permitAll()
                .antMatchers("/admin/**").hasRole("ADMIN")
                .antMatchers("/librarian/**").hasAnyRole("LIBRARIAN", "ADMIN")
                .antMatchers("/members/**").hasAnyRole("LIBRARIAN", "ADMIN")
                .antMatchers("/authors/**", "/genres/**", "/publishers/**", "/loans/**").hasAnyRole(
                        "LIBRARIAN", "ADMIN")
                .antMatchers("/books/**").hasAnyRole("USER", "LIBRARIAN", "ADMIN")
                .antMatchers("/profile/**").authenticated()
                .anyRequest().authenticated()
            .and()
            .formLogin()
                .loginPage("/login")
                .defaultSuccessUrl("/profile", true)
                .permitAll()
            .and()
            .logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            .and()
            .sessionManagement()
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
                .and()
                .sessionFixation().changeSessionId()
                .invalidSessionUrl("/login?expired")
                .sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.IF_REQUIRED)
            .and()
            .csrf().disable();
    }
    
    @Bean
    public org.springframework.boot.web.servlet.ServletListenerRegistrationBean<javax.servlet.http.HttpSessionListener>
    httpSessionEventPublisher() {
        return new org.springframework.boot.web.servlet.ServletListenerRegistrationBean
                <javax.servlet.http.HttpSessionListener>(new SessionTimeoutListener());
    }
    
    public static class SessionTimeoutListener implements javax.servlet.http.HttpSessionListener {
        @Override
        public void sessionCreated(javax.servlet.http.HttpSessionEvent se) {
            // Устанавливаем таймаут сессии 3 минуты
            se.getSession().setMaxInactiveInterval(180);
        }
        
        @Override
        public void sessionDestroyed(javax.servlet.http.HttpSessionEvent se) {
            System.out.println("Сессия завершена: " + se.getSession().getId());
        }
    }
}
