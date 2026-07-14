package com.jsp.book.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final SessionAuthenticationFilter sessionAuthenticationFilter;

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http.csrf(csrf -> csrf.disable())
			// STATELESS: Spring Security won't try to save/restore SecurityContext
			// from HttpSession — our SessionAuthenticationFilter does this per request.
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(auth -> auth
				// Public routes
				.requestMatchers("/", "/main", "/login", "/register", "/otp", "/resend-otp/**",
						"/forgot-password", "/reset-password", "/selectShows",
						"/uploads/**", "/images/**", "/css/**", "/js/**",
						"/favicon.ico", "/favicon.svg", "/error", "/unauthorized",
						"/api/seats/status/**", "/h2-console/**").permitAll()
				// Admin restricted routes
				.requestMatchers("/manage-**", "/manage-**/**", "/add-**", "/add-**/**",
						"/delete-**/**", "/edit-**/**", "/update-**", "/block/**",
						"/un-block/**", "/admin/**").hasRole("ADMIN")
				// User restricted routes
				.requestMatchers("/book/**", "/show-seats/**", "/confirm-booking",
						"/confirm-ticket", "/bookings", "/cancel-ticket/**",
						"/api/seats/lock").hasRole("USER")
				// Fallback — allow rest (controller handles its own session check)
				.anyRequest().permitAll()
			)
			.exceptionHandling(ex -> ex
				.authenticationEntryPoint((request, response, authException) -> {
					response.sendRedirect("/login");
				})
				.accessDeniedHandler((request, response, accessDeniedException) -> {
					response.sendRedirect("/unauthorized");
				})
			)
			.addFilterBefore(sessionAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
}
