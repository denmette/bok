package dev.casteels.baropkamp.security;

import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;
import dev.casteels.baropkamp.account.ui.SignInView;
import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Sign-in (UC-011) and view access control. The sign-in view signs the Staff User in itself, through
 * {@code SignInService}; Spring Security's own form login knows no user, so it never signs anyone in.
 */
@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
class SecurityConfiguration {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // the fonts of the theme, which the sign-in view needs before anyone is signed in
        http.authorizeHttpRequests(requests -> requests.requestMatchers("/css/**").permitAll());
        // UC-047 BR-007: the icons and the preview image, which browsers and social media fetch without signing in
        http.authorizeHttpRequests(requests -> requests.requestMatchers("/favicon.svg", "/favicon.ico",
                "/favicon-96x96.png", "/apple-touch-icon.png", "/icon-192.png", "/icon-512.png", "/site.webmanifest",
                "/og-image.png").permitAll());
        http.with(VaadinSecurityConfigurer.vaadin(), configurer -> configurer.loginView(SignInView.class,
                // UC-045 step 3: after "Afmelden", the sign-in with the message that the Staff User signed out
                "/sign-in?" + SignInView.SIGNED_OUT));
        return http.build();
    }

    /**
     * UC-045 BR-001: the sign-out after 30 minutes without an action, before Spring Security reads the session.
     */
    @Bean
    FilterRegistrationBean<InactivitySignOutFilter> inactivitySignOutFilter(Clock clock,
            @Value("${server.servlet.session.timeout}") Duration timeout) {
        FilterRegistrationBean<InactivitySignOutFilter> registration =
                new FilterRegistrationBean<>(new InactivitySignOutFilter(clock, timeout));
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 50);
        return registration;
    }

    /** ADR-002: Argon2id with the minimum parameters of OWASP: 19 MiB, 2 iterations, 1 lane. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new Argon2PasswordEncoder(16, 32, 1, 19 * 1024, 2);
    }

    /** No user signs in through form login; every sign-in goes through the sign-in view. */
    @Bean
    UserDetailsService noFormLoginUsers() {
        return username -> {
            throw new UsernameNotFoundException("Sign in through the sign-in view");
        };
    }
}
