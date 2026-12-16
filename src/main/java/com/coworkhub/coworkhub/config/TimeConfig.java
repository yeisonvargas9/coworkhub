package com.coworkhub.coworkhub.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Define el reloj de la aplicacion. Las reglas que dependen de "ahora" (RN-03 y RN-08)
 * usan este Clock en vez de LocalDateTime.now(), asi se puede fijar la hora en las pruebas.
 * Para fijar la hora al arrancar: coworkhub.clock.fixed-instant=2030-06-03T09:00:00
 */
@Configuration
public class TimeConfig {

    @Bean("systemClock")
    public Clock systemClock(@Value("${coworkhub.clock.fixed-instant:}") String fixedInstant) {
        ZoneId zone = ZoneId.systemDefault();
        if (fixedInstant == null || fixedInstant.isBlank()) {
            return Clock.system(zone);
        }
        return Clock.fixed(LocalDateTime.parse(fixedInstant).atZone(zone).toInstant(), zone);
    }
}
