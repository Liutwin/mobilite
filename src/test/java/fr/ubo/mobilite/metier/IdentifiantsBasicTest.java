package fr.ubo.mobilite.metier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ubo.mobilite.exceptions.NonAuthentifieException;

/**
 * Tests unitaires du décodage HTTP Basic et du hachage des mots de passe (espace.1).
 *
 * @author Liutwin / Claude
 */
class IdentifiantsBasicTest {

    /** Empreinte SHA-256 de « Test1234! » présente dans MobiliteDonnees.sql. */
    private static final String EMPREINTE_JEU_DE_DONNEES =
            "0fadf52a4580cfebb99e61162139af3d3a6403c1d36b83e4962b721d1c8cbd0b";

    private static String basic(String brut) {
        return "Basic " + Base64.getEncoder().encodeToString(brut.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("Le hachage produit le format du jeu de données")
    void hachage() {
        assertEquals(EMPREINTE_JEU_DE_DONNEES, IdentifiantsBasic.hacher("Test1234!"));
        assertEquals(64, IdentifiantsBasic.hacher("").length());
    }

    @Test
    @DisplayName("En-tête valide : email normalisé, mot de passe conservé (y compris ':')")
    void enTeteValide() {
        IdentifiantsBasic id = IdentifiantsBasic.lire(basic(" Alice.Martin@Example.com :Test1234!"));
        assertEquals("alice.martin@example.com", id.email());
        assertEquals("Test1234!", id.motDePasse());
        assertTrue(id.correspondA(EMPREINTE_JEU_DE_DONNEES));
        assertEquals("a:b", IdentifiantsBasic.lire("basic " + Base64.getEncoder()
                .encodeToString("x@y.fr:a:b".getBytes(StandardCharsets.UTF_8))).motDePasse());
    }

    @Test
    @DisplayName("Mauvais mot de passe : ne correspond pas")
    void mauvaisMotDePasse() {
        assertFalse(IdentifiantsBasic.lire(basic("alice.martin@example.com:mauvais"))
                .correspondA(EMPREINTE_JEU_DE_DONNEES));
        assertFalse(new IdentifiantsBasic("a@b.fr", "x").correspondA(null));
    }

    @Test
    @DisplayName("En-tête absent, autre schéma, base64 invalide ou sans ':' : 401")
    void enTetesRefuses() {
        assertEquals(401, assertThrows(NonAuthentifieException.class, () -> IdentifiantsBasic.lire(null)).getStatutHttp());
        assertThrows(NonAuthentifieException.class, () -> IdentifiantsBasic.lire("Bearer abc"));
        assertThrows(NonAuthentifieException.class, () -> IdentifiantsBasic.lire("Basic ???"));
        assertThrows(NonAuthentifieException.class, () -> IdentifiantsBasic.lire(basic("sans-separateur")));
    }

    @Test
    @DisplayName("toString ne divulgue pas le mot de passe")
    void toStringMasque() {
        assertFalse(new IdentifiantsBasic("a@b.fr", "Secret123").toString().contains("Secret123"));
    }
}
