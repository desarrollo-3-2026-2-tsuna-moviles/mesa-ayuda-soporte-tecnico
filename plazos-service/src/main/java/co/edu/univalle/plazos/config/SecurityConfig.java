package co.edu.univalle.plazos.config;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * SCRUM-33: plazos-service como resource server.
 * Toda petición a /api/** debe traer un token válido emitido por Keycloak
 * (Authorization: Bearer ...), menos GET /api/compromisos: esa la llama
 * tiquetes-service sin usuario (cola de reintento, RQ-01).
 * SCRUM-34: tablero y edición de compromisos solo para el agente.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** En las pruebas de controladores vale false (ver test/resources/application.yml). */
    @Value("${seguridad.activa:true}")
    private boolean seguridadActiva;

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        // API sin sesión ni formularios: no hace falta CSRF
        http.csrf(csrf -> csrf.disable());
        http.cors(cors -> { });
        http.sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        if (!seguridadActiva) {
            http.authorizeHttpRequests(reglas -> reglas.anyRequest().permitAll());
            return http.build();
        }

        http.authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/compromisos").permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // SCRUM-34: solo el agente abre el tablero y edita compromisos
                .requestMatchers("/api/tablero/**", "/api/tablero").hasRole("agente")
                .requestMatchers("/api/compromisos/**", "/api/compromisos").hasRole("agente")
                .anyRequest().authenticated());

        http.oauth2ResourceServer(servidor -> servidor
                .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorDeToken())));

        return http.build();
    }

    /** Usa los roles de Keycloak y el nombre de usuario (preferred_username). */
    private JwtAuthenticationConverter convertidorDeToken() {
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(new KeycloakRolesConverter());
        convertidor.setPrincipalClaimName("preferred_username");
        return convertidor;
    }

    /** El frontend Angular (localhost:4200) puede llamar a la API con su token. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of("http://localhost:4200"));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", cors);
        return fuente;
    }
}
