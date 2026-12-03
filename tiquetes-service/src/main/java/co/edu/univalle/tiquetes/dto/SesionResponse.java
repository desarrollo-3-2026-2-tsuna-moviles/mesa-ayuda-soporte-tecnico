package co.edu.univalle.tiquetes.dto;

import java.util.List;

/** SCRUM-33: usuario autenticado y sus roles. */
public record SesionResponse(String usuario, List<String> roles) {
}
