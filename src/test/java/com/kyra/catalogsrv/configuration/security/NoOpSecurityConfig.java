package com.kyra.catalogsrv.configuration.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
@ConditionalOnProperty(name = "kyra.security.mode", havingValue = "noop")
public class NoOpSecurityConfig {

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    return http
        .authorizeHttpRequests(request -> request.anyRequest().authenticated())
        .httpBasic(Customizer.withDefaults())
        .csrf(csrf -> csrf.disable())
        .build();
  }

  /**
   * Define mock users in memory
   */
  @Bean
  public InMemoryUserDetailsManager userDetailsService(PasswordEncoder passwordEncoder) {

    UserDetails user = User.withUsername("user")
        .password(passwordEncoder.encode("user"))
        .roles(UserRoles.USER)
        .authorities(
            UserPermissions.READ_CATALOG,
            UserPermissions.QUERY_EXTERNAL_SOURCE_BOOKS,
            UserPermissions.MANAGE_MY_TRACKERS)
        .build();

    UserDetails admin = User.withUsername("admin")
        .password(passwordEncoder.encode("admin"))
        .roles(UserRoles.ADMIN)
        .authorities(
            UserPermissions.MANAGE_CATALOG,
            UserPermissions.READ_CATALOG,
            UserPermissions.READ_RETRIEVAL_TASKS,
            UserPermissions.MANAGE_RETRIEVAL_TASKS,
            UserPermissions.EXECUTE_RETRIEVAL_TASKS,
            UserPermissions.QUERY_EXTERNAL_SOURCE_BOOKS,
            UserPermissions.MANAGE_BOOK_DRAFTS,
            UserPermissions.READ_BOOK_DRAFTS)
        .build();

    return new InMemoryUserDetailsManager(user, admin);

  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
  }

}
