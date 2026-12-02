package co.edu.univalle.tiquetes.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Activa las tareas programadas (@Scheduled), como ReintentoPlazosJob. */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
