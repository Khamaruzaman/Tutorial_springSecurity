package com.example.springSecurity.Config;

import com.example.springSecurity.filter.JWTFilter;
import com.example.springSecurity.service.MyUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security configuration for the application.
 *
 * <p>This class defines the security filter chain and authentication beans used
 * by Spring Security. It wires a custom {@link MyUserDetailsService} and a
 * {@link JWTFilter} to enable JWT-based stateless authentication and configures
 * password encoding and the authentication provider.</p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Custom UserDetailsService that loads user data (username, password, roles)
     * from the application's user repository.
     * Injected by Spring and used by the authentication provider.
     */
    @Autowired
    private MyUserDetailsService myUserDetailsService;

    /**
     * JWTFilter that inspects incoming requests for a valid JWT and, when present,
     * sets the authentication in the SecurityContext.
     * Added into the filter chain before {@link UsernamePasswordAuthenticationFilter}.
     */
    @Autowired
    private JWTFilter jwtFilter;

    /**
     * Configure the main security filter chain.
     * - Disables CSRF (API-focused, stateless JWT auth).
     * - Allows anonymous access to the registration and login endpoints.
     * - Requires authentication for all other endpoints.
     * - Uses HTTP Basic as a fallback for simple clients (can be removed if only JWT is desired).
     * - Configures session management as stateless (no HTTP session is used).
     * - Adds the {@link JWTFilter} before the username/password authentication filter so JWTs
     *   are validated on each request.
     *
     * @param http the {@link HttpSecurity} to configure
     * @return the built {@link SecurityFilterChain}
     * @throws Exception if an error occurs while building the chain
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        return http.csrf(customizer -> customizer.disable())
                        .authorizeHttpRequests(request -> request
                            .requestMatchers("/register","/login")
                            .permitAll()
                            .anyRequest().authenticated()
                        )
                        .httpBasic(Customizer.withDefaults())
//                        .formLogin(Customizer.withDefaults())
                        .sessionManagement(session -> session
                            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                        )
                        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                        .build();

    }


//    @Bean
//    public UserDetailsService userDetailsService() {
//
//        UserDetails user1 = User
//                .withDefaultPasswordEncoder()
//                .username("kiran")
//                .password("k@123")
//                .roles("USER")
//                .build();
//
//        UserDetails user2 = User
//                .withDefaultPasswordEncoder()
//                .username("harsh")
//                .password("h@123")
//                .roles("ADMIN")
//                .build();
//        return new InMemoryUserDetailsManager(user1, user2);
//    }

    /**
     * Authentication provider that delegates to the application's
     * {@link MyUserDetailsService} to load user details and uses BCrypt for password encoding.
     * Using {@link DaoAuthenticationProvider} allows the authentication manager to
     * validate username/password credentials against the persisted user data.
     *
     * @return configured {@link AuthenticationProvider}
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(myUserDetailsService);
//        provider.setPasswordEncoder(NoOpPasswordEncoder.getInstance());
        provider.setPasswordEncoder(new BCryptPasswordEncoder(12));

        return provider;
    }

    /**
     * Exposes the {@link AuthenticationManager} built by Spring so it can be injected
     * into other beans (for example, an authentication controller that performs username/password
     * authentication and issues JWTs).
     *
     * @param authenticationConfiguration the {@link AuthenticationConfiguration} provided by Spring
     * @return the {@link AuthenticationManager}
     * @throws Exception if the authentication manager cannot be built
     */
    @Bean
    public AuthenticationManager authenticationManagerBean(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}