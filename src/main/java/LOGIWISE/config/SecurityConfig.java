
package LOGIWISE.config;

import LOGIWISE.service.CustomUserDetailsService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        CookieCsrfTokenRepository csrfRepository =
                CookieCsrfTokenRepository.withHttpOnlyFalse();

        // JavaScript can read the XSRF-TOKEN cookie.
        csrfRepository.setCookiePath("/");

        CsrfTokenRequestAttributeHandler csrfHandler =
                new CsrfTokenRequestAttributeHandler();

        http
            .userDetailsService(userDetailsService)

            // SESSION MANAGEMENT
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .sessionFixation(fixation -> fixation.migrateSession())
            )

            // CSRF PROTECTION REMAINS ENABLED
            .csrf(csrf -> csrf
                .csrfTokenRepository(csrfRepository)
                .csrfTokenRequestHandler(csrfHandler)
            )

            // AUTHORIZATION
            .authorizeHttpRequests(auth -> auth

                // ADMIN-ONLY ACCESS
                .requestMatchers(
                    "/pages/admin-feedback.html",
                    "/api/admin/**"
                ).hasRole("ADMIN")

                // PUBLIC PAGES
                .requestMatchers(
                    "/",
                    "/index.html",
                    "/login",
                    "/login.html",
                    "/register.html",
                    "/error",
                    "/favicon.ico"
                ).permitAll()

                // STATIC RESOURCES
                .requestMatchers(
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/fonts/**",
                    "/webjars/**"
                ).permitAll()

                // DASHBOARD HTML PAGES
                .requestMatchers("/pages/**").permitAll()

                // AUTHENTICATION ENDPOINTS
                .requestMatchers(
                    "/api/auth/register",
                    "/api/auth/csrf"
                ).permitAll()

                // LOGGED-IN USERS CAN ACCESS COST ANOMALY APIs
                .requestMatchers(
                    "/api/v1/cost-anomalies/**"
                ).authenticated()

                // ALL OTHER ENDPOINTS REQUIRE LOGIN
                .anyRequest().authenticated()
            )

            // LOGIN
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login.html?error")
                .permitAll()
            )

            // LOGOUT
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login.html?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID", "XSRF-TOKEN")
                .permitAll()
            )

            // SECURITY HEADERS
            .headers(headers -> headers
                .cacheControl(cache -> {})
            )

            // ENSURE THE DEFERRED CSRF TOKEN IS GENERATED
            .addFilterAfter(
                new CsrfCookieFilter(),
                CsrfFilter.class
            );

        return http.build();
    }

    // GENERATES THE CSRF COOKIE FOR FRONTEND JAVASCRIPT
    private static class CsrfCookieFilter extends OncePerRequestFilter {

        @Override
        protected void doFilterInternal(
                HttpServletRequest request,
                HttpServletResponse response,
                FilterChain filterChain)
                throws ServletException, IOException {

            CsrfToken csrfToken = (CsrfToken)
                    request.getAttribute(CsrfToken.class.getName());

            if (csrfToken != null) {
                csrfToken.getToken();
            }

            filterChain.doFilter(request, response);
        }
    }
}
