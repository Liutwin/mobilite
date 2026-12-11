package fr.ubo.mobilite.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ubo.mobilite.entities.Utilisateur;
import fr.ubo.mobilite.exceptions.NonAuthentifieException;
import fr.ubo.mobilite.metier.IdentifiantsBasic;
import fr.ubo.mobilite.repositories.UtilisateurRepository;

/**
 * Tests unitaires de {@link AuthentificationService} avec un dépôt simulé.
 *
 * @author Liutwin / Claude
 */
class AuthentificationServiceTest {

    /** alice.martin@example.com:Test1234! */
    private static final String ALICE = "Basic YWxpY2UubWFydGluQGV4YW1wbGUuY29tOlRlc3QxMjM0IQ==";
    /** alice.martin@example.com:mauvais */
    private static final String ALICE_MAUVAIS = "Basic YWxpY2UubWFydGluQGV4YW1wbGUuY29tOm1hdXZhaXM=";

    @Test
    @DisplayName("Bons identifiants : l'usager est renvoyé ; sinon 401 avec le même message")
    void authentification() {
        UtilisateurRepository depot = mock(UtilisateurRepository.class);
        Utilisateur alice = new Utilisateur();
        alice.setEmail("alice.martin@example.com");
        alice.setMotDePasse(IdentifiantsBasic.hacher("Test1234!"));
        when(depot.findByEmail("alice.martin@example.com")).thenReturn(Optional.of(alice));
        when(depot.findByEmail("inconnu@example.com")).thenReturn(Optional.empty());
        AuthentificationService service = new AuthentificationService(depot);

        assertSame(alice, service.authentifier(ALICE));
        NonAuthentifieException mauvais = assertThrows(NonAuthentifieException.class,
                () -> service.authentifier(ALICE_MAUVAIS));
        NonAuthentifieException inconnu = assertThrows(NonAuthentifieException.class,
                () -> service.authentifier("Basic aW5jb25udUBleGFtcGxlLmNvbTpUZXN0MTIzNCE="));
        assertEquals(mauvais.getMessage(), inconnu.getMessage());
    }
}
