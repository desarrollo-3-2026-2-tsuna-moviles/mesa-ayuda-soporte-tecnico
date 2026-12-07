package co.edu.univalle.tiquetes.config;

import co.edu.univalle.tiquetes.auditoria.RechazoNoAutenticado;
import co.edu.univalle.tiquetes.auditoria.RechazoSinPermiso;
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
 * SCRUM-33: tiquetes-service como resource server.
 * Toda petición a /api/** debe traer un token válido emitido por Keycloak
 * (Authorization: Bearer ...). SCRUM-34: cada endpoint exige el rol que le corresponde.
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

        // SCRUM-34: matriz de autorización por rol
        http.authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // Los dos: registrar reportes (especificaciones.pdf p. 8)
                .requestMatchers(HttpMethod.POST, "/api/tiquetes").hasAnyRole("solicitante", "agente")
                // Agente: asigna, ve el historial, el resumen y usa el diagnóstico
                .requestMatchers(HttpMethod.PUT, "/api/tiquetes/*/asignacion").hasRole("agente")
                .requestMatchers(HttpMethod.GET, "/api/tiquetes/*/historial").hasRole("agente")
                .requestMatchers(HttpMethod.GET, "/api/tiquetes/resumen").hasRole("agente")
                .requestMatchers("/api/diagnostico/**").hasRole("agente")
                // Los dos: consultar reportes y cambiar estado
                // (el servicio filtra: el solicitante solo ve y cierra lo suyo)
                .requestMatchers(HttpMethod.GET, "/api/tiquetes", "/api/tiquetes/*").hasAnyRole("solicitante", "agente")
                .requestMatchers(HttpMethod.PUT, "/api/tiquetes/*/estado").hasAnyRole("solicitante", "agente")
                // SCRUM-50 (RF-10): solo el solicitante reabre (el servicio revisa que sea el dueño)
                .requestMatchers(HttpMethod.PUT, "/api/tiquetes/*/reapertura").hasRole("solicitante")
                // SCRUM-36: capturas (el servicio revisa que el solicitante sea el dueño)
                .requestMatchers("/api/tiquetes/*/capturas", "/api/tiquetes/*/capturas/*").hasAnyRole("solicitante", "agente")
                // SCRUM-29 (RF-08): comentarios inmutables (el servicio revisa que el solicitante sea el dueño)
                .requestMatchers(HttpMethod.GET, "/api/tiquetes/*/comentarios").hasAnyRole("solicitante", "agente")
                .requestMatchers(HttpMethod.POST, "/api/tiquetes/*/comentarios").hasAnyRole("solicitante", "agente")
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
