package fr.ubo.mobilite.support;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Horloge des tests d'intégration : mercredi 9 décembre 2026, 10:00 à Paris.
 * <p>
 * Les scénarios SoapUI d'origine dépendaient du jour d'exécution (achat « à venir » en juin 2027,
 * date « dans le passé » le 1er décembre 2026). Avec une horloge fixe, les tests restent vrais
 * quelle que soit la date à laquelle ils sont lancés.
 *
 * @author Liutwin / Claude
 */
@TestConfiguration(proxyBeanMethods = false)
public class HorlogeFixe {

    /** Fuseau du réseau. */
    public static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    /** Instant « maintenant » vu par l'application pendant les tests. */
    public static final LocalDateTime MAINTENANT = LocalDateTime.of(2026, 12, 9, 10, 0);

    /**
     * Horloge figée, prioritaire sur l'horloge système de {@code HorlogeConfig}.
     * <p>
     * La méthode ne doit pas s'appeler {@code horlogeFixe} : la classe, déclarée dans
     * {@code @SpringBootTest(classes = ...)}, est elle-même enregistrée sous le nom
     * {@code horlogeFixe}, et Spring Boot refuse deux beans du même nom.
     *
     * @return une horloge figée
     */
    @Bean
    @Primary
    public Clock horlogeDesTests() {
        return Clock.fixed(MAINTENANT.atZone(PARIS).toInstant(), PARIS);
    }
}
