package com.homevpn.familia.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/*
 Configuración principal de seguridad.

 En esta etapa usamos JWT:
 - Login público.
 - H2 público para desarrollo.
 - Salud público.
 - Admin protegido con rol ADMIN.
 - Usuario protegido con autenticación.
 - Errores de seguridad en JSON.
*/
@Configuration
public class ConfiguracionSeguridad {

    @Bean
    public SecurityFilterChain filtroSeguridad(
            HttpSecurity http,
            FiltroJwtAutenticacion filtroJwtAutenticacion,
            AuthenticationProvider proveedorAutenticacion,
            ManejadorAutenticacionJwt manejadorAutenticacionJwt,
            ManejadorAccesoDenegado manejadorAccesoDenegado
    ) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)

                .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()))

                .sessionManagement(sesion -> sesion
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authenticationProvider(proveedorAutenticacion)

                .exceptionHandling(excepciones -> excepciones
                        .authenticationEntryPoint(manejadorAutenticacionJwt)
                        .accessDeniedHandler(manejadorAccesoDenegado)
                )

                .addFilterBefore(
                        filtroJwtAutenticacion,
                        UsernamePasswordAuthenticationFilter.class
                )

                .authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers("/api/salud").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/api/autenticacion/login").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/usuario/**").authenticated()
                        .anyRequest().authenticated()
                )

                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable);

        return http.build();
    }

    @Bean
    public AuthenticationProvider proveedorAutenticacion(
            UserDetailsService userDetailsService,
            PasswordEncoder codificadorContrasena
    ) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider();

        proveedor.setUserDetailsService(userDetailsService);
        proveedor.setPasswordEncoder(codificadorContrasena);

        return proveedor;
    }

    @Bean
    public AuthenticationManager administradorAutenticacion(
            AuthenticationConfiguration configuracionAutenticacion
    ) throws Exception {
        return configuracionAutenticacion.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder codificadorContrasena() {
        return new BCryptPasswordEncoder();
    }
}