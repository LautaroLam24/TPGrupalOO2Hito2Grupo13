package com.unla.epicentrogourmet.configuration;

import com.unla.epicentrogourmet.services.implementation.UserService;
import com.unla.epicentrogourmet.services.implementation.PersonalDemoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unla.epicentrogourmet.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.env.Environment;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authentication.AuthenticationTrustResolverImpl;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfFilter;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {

    private final UserService userService;

    public SecurityConfiguration(UserService userService) {
        this.userService = userService;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, Environment environment, ObjectMapper json) throws Exception {
        var personal = new AntPathRequestMatcher("/api/v1/personal");
        boolean demo = environment.getProperty("personal.demo.enabled", Boolean.class, false);
        var trust = new AuthenticationTrustResolverImpl();
        return http
                .csrf(csrf -> csrf
                        .requireCsrfProtectionMatcher(request -> personal.matches(request)
                                && CsrfFilter.DEFAULT_CSRF_MATCHER.matches(request))
                        .csrfTokenRepository(PersonalSwaggerCsrfConfiguration.repositorio())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .exceptionHandling(errors -> errors
                        .defaultAuthenticationEntryPointFor((request, response, ex) ->
                                responderPersonal(json, response, demo ? 403 : 401, demo ? "Acceso local requerido." : "Se requiere iniciar sesión."), personal)
                        .defaultAccessDeniedHandlerFor((request, response, ex) -> {
                            if (!demo && !trust.isAuthenticated(SecurityContextHolder.getContext().getAuthentication())) {
                                responderPersonal(json, response, 401, "Se requiere iniciar sesión.");
                            } else {
                                responderPersonal(json, response, 403, "Acceso denegado.");
                            }
                        }, personal))
                .cors(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers("/css/**", "/js/**", "/imgs/**", "/error").permitAll();
                    auth.requestMatchers("/", "/index").permitAll();
                    auth.requestMatchers("/admin/**").hasRole("ADMIN");
                    auth.requestMatchers("/responsable/**").hasRole("RESPONSABLE");
                    auth.requestMatchers("/empleado/**").hasRole("EMPLEADO");
                    auth.requestMatchers(personal).access((authentication, context) -> {
                        if (demo) {
                            return new AuthorizationDecision(PersonalDemoService.esLocal(context.getRequest()));
                        }
                        var usuario = authentication.get();
                        return new AuthorizationDecision(trust.isAuthenticated(usuario)
                                && usuario.getAuthorities().stream()
                                .anyMatch(role -> role.getAuthority().equals("ROLE_RESPONSABLE")));
                    });
                    auth.requestMatchers("/api/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll();
                    auth.anyRequest().authenticated();
                })
                .formLogin(login -> {
                    login.loginPage("/login");
                    login.loginProcessingUrl("/loginprocess");
                    login.usernameParameter("username");
                    login.passwordParameter("password");
                    login.defaultSuccessUrl("/loginsuccess", true);
                    login.permitAll();
                })
                .logout(logout -> {
                    logout.logoutUrl("/logout");
                    logout.logoutSuccessUrl("/login?logout");
                    logout.permitAll();
                })
                .build();
    }

    private void responderPersonal(ObjectMapper json, HttpServletResponse response, int status, String mensaje)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        json.writeValue(response.getOutputStream(), new ErrorResponseDTO(mensaje));
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setPasswordEncoder(passwordEncoder());
        provider.setUserDetailsService(userService);
        return provider;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}