package ma.dev.gestionuniversite.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // ── Hibernate6Module ─────────────────────────────────────────────
        // FORCE_LAZY_LOADING = true : charge automatiquement les proxies LAZY
        // quand Jackson essaie de les sérialiser (dans une session ouverte).
        // Si pas de session → retourne null proprement au lieu de { id: X }.
        Hibernate6Module hibernate6Module = new Hibernate6Module();
        hibernate6Module.configure(
                Hibernate6Module.Feature.FORCE_LAZY_LOADING, true);
        hibernate6Module.configure(
                Hibernate6Module.Feature.SERIALIZE_IDENTIFIER_FOR_LAZY_NOT_LOADED_OBJECTS, false);
        mapper.registerModule(hibernate6Module);

        // ── JavaTimeModule ───────────────────────────────────────────────
        // LocalDate → "2024-05-18" (pas de timestamp)
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        return mapper;
    }
}
