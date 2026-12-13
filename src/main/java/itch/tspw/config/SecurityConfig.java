package itch.tspw.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // 0. ERRORES Y ESTÁTICOS
                .requestMatchers("/error/**", "/css/**", "/js/**", "/imagen/**").permitAll()

                // 1. INICIO, HOST, LOGIN, REGISTRO Y SOLICITUD DE INVITADO SIN SESIÓN
                .requestMatchers("/", "/host", "/login", "/registro", "/registro/guardar",
                                 "/inscripcion/solicitar", "/inscripcion/solicitar/**").permitAll()

                // 2. DETALLE DE EVENTO ACCESIBLE SIN INICIAR SESIÓN
                .requestMatchers("/evento/detalle/**").permitAll()

                // 3. RESTO DE /evento/** (INCLUIDA LISTA DE EVENTOS): BLOQUEADO A ESTUDIANTES E INVITADOS
                .requestMatchers("/evento/**").access((authentication, context) -> {
                    var authObj = authentication.get();
                    if (authObj == null || !authObj.isAuthenticated()
                            || "anonymousUser".equals(authObj.getPrincipal())) {
                        return new AuthorizationDecision(false);
                    }
                    boolean esEstudianteOInvitado = authObj.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals("ROLE_ESTUDIANTE") || a.getAuthority().equals("ROLE_INVITADO"));
                    return new AuthorizationDecision(!esEstudianteOInvitado);
                })

                // 4. DATOS DE ESPACIO PARA FORMULARIO DE EVENTO Y RUTAS SOLO ADMIN
                .requestMatchers("/espacio/obtenerDatos/**").hasAnyRole("ADMIN", "ORGANIZADOR")
                .requestMatchers("/usuario/**", "/categoria/**", "/espacio/**").hasRole("ADMIN")

                // 4.5 AGENDA Y CLIMA (Permitido para Docente, Organizador y Admin)
                .requestMatchers("/agenda/**", "/clima/**").access((authentication, context) -> {
                    var authObj = authentication.get();
                    if (authObj == null || !authObj.isAuthenticated()
                            || "anonymousUser".equals(authObj.getPrincipal())) {
                        return new AuthorizationDecision(false);
                    }
                    boolean esEstudianteOInvitado = authObj.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals("ROLE_ESTUDIANTE") || a.getAuthority().equals("ROLE_INVITADO"));
                    return new AuthorizationDecision(!esEstudianteOInvitado);
                })

                // 4.6 REPORTES (SOLO Organizador y Admin)
                .requestMatchers("/reporte/**", "/reportes/**").hasAnyRole("ADMIN", "ORGANIZADOR")

                // 5. TODO LO DEMÁS REQUIERE SESIÓN INICIADA
                .anyRequest().hasAnyRole("ORGANIZADOR", "ADMIN", "ESTUDIANTE", "DOCENTE", "INVITADO")
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/error/403")
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/host", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/host")
                .permitAll()
            )
            .csrf(csrf -> csrf.disable());

        return http.build();
    }
}