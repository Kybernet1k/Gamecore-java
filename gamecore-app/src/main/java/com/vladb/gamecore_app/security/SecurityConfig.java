package com.vladb.gamecore_app.security;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           JwtAuthFilter jwtAuthFilter,
                                           OAuth2Handler oAuth2Handler) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)).authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/actuator/**").permitAll()

                        .requestMatchers("/", "/games/**", "/login", "/register", "/cart", "/purchase-success", "/contacts", "/about").permitAll()

                        .requestMatchers("/css/**", "/js/**", "/img/**", "/favicon.ico").permitAll()

                        .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/games/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/news/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/genres/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/genres/**").hasAnyRole("Manager", "Admin")
                        .requestMatchers(HttpMethod.PUT, "/api/genres/**").hasAnyRole("Manager", "Admin")
                        .requestMatchers(HttpMethod.DELETE, "/api/genres/**").hasRole("Admin")
                        .requestMatchers(HttpMethod.POST, "/api/games/**").hasAnyRole("Manager", "Admin")
                        .requestMatchers(HttpMethod.PUT, "/api/games/**").hasAnyRole("Manager", "Admin")
                        .requestMatchers(HttpMethod.GET, "/games/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/games/**").hasRole("Admin")
                        .requestMatchers(HttpMethod.GET, "/api/game-keys/**").hasAnyRole( "Admin")
                        .requestMatchers(HttpMethod.POST, "/api/game-keys/**").hasAnyRole("Admin")
                        .requestMatchers(HttpMethod.DELETE, "/api/game-keys/**").hasRole("Admin")
                        .requestMatchers("/admin/**").hasAnyRole("Admin", "Manager")
                        .requestMatchers("/profile", "/profile/edit").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/profile/**").authenticated()
                        .requestMatchers("/api/profile/getuser").authenticated()
                        .requestMatchers("/api/cart/**").permitAll()
                        .requestMatchers("/payment", "/purchase-success").authenticated()
                        .requestMatchers("/history").authenticated()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            if (request.getRequestURI().startsWith("/api/")) {
                                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            } else {
                                response.sendRedirect("/login");
                            }
                        })
                )
                .formLogin(AbstractHttpConfigurer::disable)
                .oauth2Login(oauth2 -> oauth2
                        .successHandler(oAuth2Handler)
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}