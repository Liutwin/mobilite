package fr.ubo.mobilite.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Fournit l'horloge utilisée par les règles métier (date du jour, heure courante).
 * <p>
 * Le service Java EE appelait directement {@code LocalDate.now()} et {@code new Date()} :
 * les tests dépendaient alors du jour d'exécution. Injecter une {@link Clock} permet
 * aux tests d'utiliser une date fixe, et fixe explicitement le fuseau horaire
 * (un conteneur Docker tourne souvent en UTC).
 *
 * @author Liutwin / Claude
 */
@Configuration
public class HorlogeConfig {

    /**
     * Horloge système dans le fuseau du réseau de transport.
     *
     * @param fuseau identifiant du fuseau (propriété {@code mobilite.fuseau-horaire}, Europe/Paris par défaut)
     * @return l'horloge
     */
    @Bean
    public Clock horloge(@Value("${mobilite.fuseau-horaire:Europe/Paris}") String fuseau) {
        return Clock.system(ZoneId.of(fuseau));
    }
}
