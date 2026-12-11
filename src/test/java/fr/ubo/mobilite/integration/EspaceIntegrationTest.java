package fr.ubo.mobilite.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ubo.mobilite.support.BaseIntegration;

/**
 * Scénario SoapUI « espace.1 - Compte, authentification, profil ».
 * L'inscription et les étapes qui en dépendent sont jouées dans un même test, dans l'ordre de SoapUI.
 *
 * @author Liutwin / Claude
 */
@DisplayName("espace.1 - Compte, authentification, profil")
class EspaceIntegrationTest extends BaseIntegration {

    private static final String EMAIL = "test.soapui@example.com";
    private static final String AUTH_NOUVEAU = "Basic " + Base64.getEncoder()
            .encodeToString((EMAIL + ":Secret123").getBytes(StandardCharsets.UTF_8));

    @Test
    @DisplayName("Connexion Alice")
    void connexionAlice() throws Exception {
        appeler(get("/espace/profil").header("Authorization", ALICE)).statut(200)
                .contient("alice.martin@example.com", "PLEIN").neContientPas("motDePasse");
    }

    @Test
    @DisplayName("Erreur 401 mauvais mot de passe")
    void mauvaisMotDePasse() throws Exception {
        Reponse r = appeler(get("/espace/profil")
                .header("Authorization", "Basic YWxpY2UubWFydGluQGV4YW1wbGUuY29tOm1hdXZhaXM="))
                .statut(401).contient("incorrect");
        assertTrue(r.enTete("WWW-Authenticate").startsWith("Basic realm="));
    }

    @Test
    @DisplayName("Erreur 401 sans authentification")
    void sansAuthentification() throws Exception {
        appeler(get("/espace/profil")).statut(401);
    }

    @Test
    @DisplayName("Inscription, connexion du nouveau compte, puis 409 email déjà utilisé")
    void inscription() throws Exception {
        Reponse r = appeler(post("/espace/inscription", "{\"email\":\"" + EMAIL
                + "\",\"motDePasse\":\"Secret123\",\"nom\":\"Test\",\"prenom\":\"Soapui\",\"statutTarifaire\":\"reduit\"}"))
                .statut(201).contient("REDUIT", "Soapui").neContientPas("motDePasse");
        assertTrue(r.enTete("Location").endsWith("/webresources/espace/profil"));

        appeler(get("/espace/profil").header("Authorization", AUTH_NOUVEAU)).statut(200).contient("Soapui");

        appeler(post("/espace/inscription", "{\"email\":\"" + EMAIL + "\",\"motDePasse\":\"Secret123\"}"))
                .statut(409).contient("Un compte existe");
    }

    @Test
    @DisplayName("Erreur 400 mot de passe trop court")
    void motDePasseCourt() throws Exception {
        appeler(post("/espace/inscription", "{\"email\":\"court@example.com\",\"motDePasse\":\"court\"}"))
                .statut(400).contient("8 caract");
    }

    @Test
    @DisplayName("Erreur 400 statut tarifaire inconnu")
    void statutInconnu() throws Exception {
        appeler(post("/espace/inscription",
                "{\"email\":\"statut@example.com\",\"motDePasse\":\"Secret123\",\"statutTarifaire\":\"etudiant\"}"))
                .statut(400).contient("PLEIN, REDUIT");
    }

    @Test
    @DisplayName("Erreur 400 email invalide")
    void emailInvalide() throws Exception {
        appeler(post("/espace/inscription", "{\"email\":\"pas-un-email\",\"motDePasse\":\"Secret123\"}"))
                .statut(400).contient("Email invalide");
    }

    @Test
    @DisplayName("Modification du prenom, refus de modifier l'email, remise du prenom d'origine")
    void modificationProfil() throws Exception {
        appeler(put("/espace/profil", "{\"prenom\":\"Alicia\"}").header("Authorization", ALICE))
                .statut(200).contient("Alicia", "Martin");
        appeler(put("/espace/profil", "{\"email\":\"autre@example.com\"}").header("Authorization", ALICE))
                .statut(400).contient("email ne peut pas");
        appeler(put("/espace/profil", "{\"prenom\":\"Alice\"}").header("Authorization", ALICE))
                .statut(200).neContientPas("Alicia");
    }

    // ----- Cas complémentaires (couverture des règles) -----

    @Test
    @DisplayName("Changement de statut et de mot de passe, puis connexion avec le nouveau mot de passe")
    void changementMotDePasse() throws Exception {
        appeler(put("/espace/profil", "{\"statutTarifaire\":\"REDUIT\",\"motDePasse\":\"Nouveau123\",\"nom\":\" \"}")
                .header("Authorization", ALICE)).statut(200).contient("REDUIT").neContientPas("Martin");
        String nouveau = "Basic " + Base64.getEncoder()
                .encodeToString("alice.martin@example.com:Nouveau123".getBytes(StandardCharsets.UTF_8));
        appeler(get("/espace/profil").header("Authorization", nouveau)).statut(200);
        appeler(get("/espace/profil").header("Authorization", ALICE)).statut(401);
    }

    @Test
    @DisplayName("Corps absent, JSON mal formé, nom trop long")
    void saisiesInvalides() throws Exception {
        appeler(post("/espace/inscription", "")).statut(400).contient("Corps de requête manquant");
        appeler(post("/espace/inscription", "{pas du json")).statut(400).contient("JSON");
        appeler(put("/espace/profil", "").header("Authorization", ALICE)).statut(400);
        appeler(put("/espace/profil", "{\"motDePasse\":\"court\"}").header("Authorization", ALICE)).statut(400);
        appeler(post("/espace/inscription", "{\"motDePasse\":\"Secret123\"}")).statut(400).contient("obligatoire");
        appeler(post("/espace/inscription", "{\"email\":\"long@example.com\",\"motDePasse\":\"Secret123\",\"nom\":\""
                + "x".repeat(46) + "\"}")).statut(400).contient("'nom'");
    }
}
