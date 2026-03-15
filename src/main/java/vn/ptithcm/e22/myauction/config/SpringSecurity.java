package vn.ptithcm.e22.myauction.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SpringSecurity {

        @Autowired
        private UserDetailsService userDetailsService;

        @Bean
        public static PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {


                // http.headers().xssProtection().and().contentSecurityPolicy("script-src
                // 'self'");

                http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                                .ignoringRequestMatchers("/client/quick-respond/**"));

                http.authorizeHttpRequests((authorize) -> authorize
                                .requestMatchers("/", "/index", "/search", "/uploads",
                                                "/login/**", "/auction/**",
                                                "/register/**", "/forgot-password/**", "/reset-password/**",
                                                "/verify-reset-code/**",
                                                "/static/**", "favicon.ico", "/fragments/**")
                                .permitAll()
                                .requestMatchers("/client/**").hasRole("CLIENT")
                                .requestMatchers("/employee/**").hasRole("EMPLOYEE")
                                .requestMatchers("/admin/**").hasRole("ADMIN")
                                .requestMatchers("/profile/**").hasAnyRole("CLIENT", "EMPLOYEE")
                                .requestMatchers("/api/**").hasAnyRole("ADMIN", "EMPLOYEE", "CLIENT")
                                .anyRequest().authenticated())
                                .formLogin(
                                                form -> form
                                                                .loginPage("/login")
                                                                .defaultSuccessUrl("/", true)
                                                                .failureHandler(authenticationFailureHandler())
                                                                .permitAll())
                                .logout(
                                                logout -> logout
                                                                .logoutRequestMatcher(
                                                                                new AntPathRequestMatcher("/logout"))
                                                                .permitAll())
                                .sessionManagement(session -> session
                                                .maximumSessions(1)
                                                .maxSessionsPreventsLogin(false)
                                                .sessionRegistry(sessionRegistry()));
                return http.build();
        }

        @Autowired
        public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
                auth
                                .userDetailsService(userDetailsService)
                                .passwordEncoder(passwordEncoder());
        }

        @Bean
        public AuthenticationFailureHandler authenticationFailureHandler() {
                return new CustomAuthenticationFailureHandler();
        }

        @Bean
        public org.springframework.security.core.session.SessionRegistry sessionRegistry() {
                return new org.springframework.security.core.session.SessionRegistryImpl();
        }
}