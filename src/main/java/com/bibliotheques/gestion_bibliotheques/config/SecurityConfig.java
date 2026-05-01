package com.bibliotheques.gestion_bibliotheques.config;

import com.bibliotheques.gestion_bibliotheques.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;
    
    @Autowired
private CustomAccessDeniedHandler accessDeniedHandler;



    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()

                // Accessible par les deux rôles
                .requestMatchers("/dashboard").hasAnyRole("ADMIN", "BIBLIOTHECAIRE")
                .requestMatchers("/etudiants", "/etudiants/profil/**").hasAnyRole("ADMIN", "BIBLIOTHECAIRE")
                .requestMatchers("/livres", "/livres/").hasAnyRole("ADMIN", "BIBLIOTHECAIRE")
                .requestMatchers("/emprunts/**").hasAnyRole("ADMIN", "BIBLIOTHECAIRE")
                .requestMatchers("/reservations/**").hasAnyRole("ADMIN", "BIBLIOTHECAIRE")
                .requestMatchers("/notifications/**").hasAnyRole("ADMIN", "BIBLIOTHECAIRE")

                // ADMIN seulement
                .requestMatchers("/etudiants/nouveau", "/etudiants/modifier/**",
                                 "/etudiants/supprimer/**").hasRole("ADMIN")
                    
                .requestMatchers("/livres/supprimer/**").hasRole("ADMIN")
                    
                .requestMatchers("/livres/nouveau", "/livres/modifier/**","/livres/sauvegarder").hasAnyRole("ADMIN", "BIBLIOTHECAIRE")
                    
                .requestMatchers("/export/**").hasAnyRole("ADMIN", "BIBLIOTHECAIRE")
                    
                .requestMatchers("/rapports/**").hasRole("ADMIN")
                .requestMatchers("/utilisateurs/**").hasRole("ADMIN")
                    
                 // Ajouter dans authorizeHttpRequests :
                .requestMatchers("/utilisateurs/mon-profil",
                                 "/utilisateurs/changer-mot-de-passe").hasAnyRole("ADMIN", "BIBLIOTHECAIRE")
                .requestMatchers("/utilisateurs/reset-password/**").hasRole("ADMIN")

                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
            );
                // Dans filterChain(), ajouter AVANT return http.build() :
                http.exceptionHandling(ex -> ex
                 .accessDeniedHandler(accessDeniedHandler)
             );
        return http.build();
    }
@Bean
public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
    AuthenticationManagerBuilder builder =
        http.getSharedObject(AuthenticationManagerBuilder.class);
    builder.userDetailsService(userDetailsService)
           .passwordEncoder(passwordEncoder());
    return builder.build();
    }
}