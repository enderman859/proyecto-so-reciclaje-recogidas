package juana.henaoa.autonoma.edu.co.reciclajeResiduos_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Usuarios de prueba en memoria: se pierden al reiniciar
    @Bean
    public UserDetailsService usuarios(PasswordEncoder encoder) {
        UserDetails ciudadano = User.withUsername("ciudadano")
                .password(encoder.encode("ciudadano123"))
                .roles("USUARIO")
                .build();
        UserDetails gestor = User.withUsername("gestor")
                .password(encoder.encode("gestor123"))
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(ciudadano, gestor);
    }

    // Las reglas se leen de arriba hacia abajo y gana la primera que coincide
    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/estado", "/api/puntos/**", "/api/campanas/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/campanas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/campanas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/solicitudes/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/solicitudes/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }
}
