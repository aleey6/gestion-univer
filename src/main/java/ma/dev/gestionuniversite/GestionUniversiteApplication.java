package ma.dev.gestionuniversite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "ma.dev.gestionuniversite.entity")
@EnableJpaRepositories(basePackages = "ma.dev.gestionuniversite.repository")
public class GestionUniversiteApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionUniversiteApplication.class, args);
    }

}
