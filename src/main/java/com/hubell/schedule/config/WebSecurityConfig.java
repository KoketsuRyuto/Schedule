package com.hubell.schedule.config;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {
	@Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.formLogin(login -> login
					.loginProcessingUrl("/login")
					.usernameParameter("loginId")
					.successForwardUrl("/success")
					.failureHandler(new AuthFailureHandler())
					.permitAll()
			).logout(logout -> logout
					.logoutSuccessUrl("/")
			).authorizeHttpRequests(ahr -> ahr
					.requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
					.requestMatchers("/").permitAll()
					.anyRequest().authenticated()
			)
			.exceptionHandling (ex -> ex
            		.authenticationEntryPoint(new ForbiddenEntryPoint())
			);
		return http.build();  
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}