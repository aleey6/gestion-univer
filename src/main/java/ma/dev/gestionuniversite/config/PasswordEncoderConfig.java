package ma.dev.gestionuniversite.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * On utilise UNIQUEMENT spring-security-crypto (BCrypt)
 * Sans activer Spring Security (pas de spring-boot-starter-security)
 */
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
