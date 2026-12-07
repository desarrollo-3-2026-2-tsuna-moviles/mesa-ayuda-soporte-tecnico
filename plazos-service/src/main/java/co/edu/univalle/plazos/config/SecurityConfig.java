package co.edu.univalle.plazos.config;

import co.edu.univalle.plazos.auditoria.RechazoNoAutenticado;
import co.edu.univalle.plazos.auditoria.RechazoSinPermiso;
import java.util.Arrays;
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

    @Value("${cors.allowed-origins:http://localhost:4200}")
    private String corsAllowedOrigins;

    // SCRUM-35: registran cada petición rechazada (401 y 403)
    private final RechazoNoAutenticado rechazoNoAutenticado;
    private final RechazoSinPermiso rechazoSinPermiso;

    public SecurityConfig(RechazoNoAutenticado rechazoNoAutenticado, RechazoSinPermiso rechazoSinPermiso) {
        this.rechazoNoAutenticado = rechazoNoAutenticado;
        this.rechazoSinPermiso = rechazoSinPermiso;
    }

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
                // SCRUM-35: solo el agente consulta los intentos rechazados
                .requestMatchers("/api/auditoria/**").hasRole("agente")
                .anyRequest().authenticated());

        // SCRUM-35: cada 401 y 403 queda registrado (hora, usuario y endpoint)
        http.exceptionHandling(errores -> errores
                .authenticationEntryPoint(rechazoNoAutenticado)
                .accessDeniedHandler(rechazoSinPermiso));

        http.oauth2ResourceServer(servidor -> servidor
                .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorDeToken()))
                .authenticationEntryPoint(rechazoNoAutenticado)
                .accessDeniedHandler(rechazoSinPermiso));

        return http.build();
    }

    /** Usa los roles de Keycloak y el nombre de usuario (preferred_username). */
    private JwtAuthenticationConverter convertidorDeToken() {
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(new KeycloakRolesConverter());
        convertidor.setPrincipalClaimName("preferred_username");
        return convertidor;
    }

    /** El frontend Angular (localhost:4200 o CORS_ALLOWED_ORIGINS) puede llamar a la API con su token. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(Arrays.stream(corsAllowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList());
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", cors);
        return fuente;
    }
}
