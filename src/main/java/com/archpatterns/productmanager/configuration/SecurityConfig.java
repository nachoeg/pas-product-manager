package com.archpatterns.productmanager.configuration;

import com.archpatterns.productmanager.service.JwtAuthorizationFilter;
import com.archpatterns.productmanager.service.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import static com.archpatterns.productmanager.emuns.TipoRole.*;
import static org.springframework.http.HttpMethod.*;
import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

@Configuration
public class SecurityConfig {
    private static final String ROLE_PREFIX = "ROLE_";

    private static final String[] WHITELIST = new String[]{"/product-manager/api/products",
            "/product-manager/api/products/{product_id}","/product-manager/api/products/findBy{property_id}",
            "/manage/health","/swagger-ui/**","/v3/api-docs/**","/swagger-resources/**","/webjars/**"};

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwtService,
                                           AuthenticationConfiguration config) throws Exception {

        http.csrf().disable()
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(GET, WHITELIST).permitAll()
                        .requestMatchers(POST,"/product-manager/api/products").hasAnyAuthority(ROLE_PREFIX + SELLER.name(),ROLE_PREFIX + ADMIN.name())
                        .requestMatchers(POST,"/product-manager/api/products/{seller_id}/products").hasAnyAuthority(ROLE_PREFIX + SELLER.name(),ROLE_PREFIX + ADMIN.name())
                        .requestMatchers(PUT,"/product-manager/api/products/{product_id}").hasAnyAuthority(ROLE_PREFIX + ADMIN.name())
                        .requestMatchers(DELETE,"/product-manager/api/products/{product_id}").hasAnyAuthority(ROLE_PREFIX + SELLER.name(),ROLE_PREFIX + ADMIN.name())
                        .requestMatchers(DELETE,"/product-manager/api/products/{seller_id}/products/{product_id}").hasAnyAuthority(ROLE_PREFIX + SELLER.name(),ROLE_PREFIX + ADMIN.name())
                        .anyRequest().authenticated()
                )
                .addFilterAfter(new JwtAuthorizationFilter(jwtService), UsernamePasswordAuthenticationFilter.class)
                .sessionManagement().sessionCreationPolicy(STATELESS);

        return http.build();
    }

    @Bean
    public UsernamePasswordAuthenticationFilter usernamePasswordAuthenticationFilter(AuthenticationConfiguration config) throws Exception {
        UsernamePasswordAuthenticationFilter filter = new UsernamePasswordAuthenticationFilter();
        filter.setAuthenticationManager(authenticationManager(config));
        return filter;
    }


    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
/*
    @Bean
    public UserDetailsService userDetailsService(UserService userService) {
        return email -> {
            var userDB = userService.findUser(email);
            return org.springframework.security.core.userdetails.User
                    .withUsername(email)
                    .password(userDB.getPassword())
                    .roles(userDB.getRoles().stream().map(Role::getName).toList().toArray(new String[0]))
                    .build();
        };
    }
*/
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
