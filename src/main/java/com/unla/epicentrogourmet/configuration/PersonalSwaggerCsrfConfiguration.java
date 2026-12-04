package com.unla.epicentrogourmet.configuration;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Configuration
public class PersonalSwaggerCsrfConfiguration {

    static CookieCsrfTokenRepository repositorio() {
        var repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        // Swagger lee exclusivamente el token CSRF. La cookie de sesión sigue siendo HttpOnly.
        repository.setCookiePath("/");
        return repository;
    }

    @Bean
    FilterRegistrationBean<OncePerRequestFilter> tokenParaSwagger() {
        var repository = repositorio();
        OncePerRequestFilter filter = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                            FilterChain chain) throws ServletException, IOException {
                repository.loadDeferredToken(request, response).get();
                chain.doFilter(request, response);
            }
        };
        var registration = new FilterRegistrationBean<>(filter);
        registration.addUrlPatterns("/swagger-ui/index.html");
        return registration;
    }
}
