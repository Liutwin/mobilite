package fr.ubo.mobilite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du service MobiliteServiceREST migré vers Spring Boot.
 * <p>
 * Remplace à la fois le déploiement du WAR sur GlassFish et la classe
 * {@code ApplicationConfig} de JAX-RS : Tomcat est embarqué, le contexte
 * {@code /MobiliteServiceREST} est fixé dans {@code application.properties}
 * et la racine {@code /webresources} est portée par {@link fr.ubo.mobilite.web.Api}.
 *
 * @author Liutwin / Claude
 */
@SpringBootApplication
public class MobiliteApplication {

    /**
     * Démarre l'application (Tomcat embarqué sur le port 8080 par défaut).
     *
     * @param args arguments de la ligne de commande, transmis à Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(MobiliteApplication.class, args);
    }
}
