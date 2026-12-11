package fr.ubo.mobilite.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.jayway.jsonpath.JsonPath;

import fr.ubo.mobilite.support.BaseIntegration;

/**
 * Scénario SoapUI « titres.2 - Achat d'un titre » (horloge fixée au 9 décembre 2026).
 *
 * @author Liutwin / Claude
 */
@DisplayName("titres.2 - Achat d'un titre")
class PortefeuilleIntegrationTest extends BaseIntegration {

    @Test
    @DisplayName("Achat ticket unitaire plein tarif")
    void ticketUnitaire() throws Exception {
        Reponse r = appeler(post("/portefeuille/titres", "{\"typeTitreId\":1}").header("Authorization", ALICE))
                .statut(201).contient("NON_VALIDE", "250").neContientPas("dateDebutValidite");
        assertTrue(r.enTete("Location").contains("/webresources/portefeuille/titres/"));
    }

    @Test
    @DisplayName("Achat Navigo Mois tarif reduit")
    void navigoMoisReduit() throws Exception {
        appeler(post("/portefeuille/titres", "{\"typeTitreId\":6,\"dateValidite\":\"2027-06-15\"}")
                .header("Authorization", KARIM))
                .statut(201).contient("4500", "2027-06-01T00:00:00", "2027-06-30T23:59:59", "A_VENIR");
    }

    @Test
    @DisplayName("Achat Navigo Semaine a venir, récupération de l'id, consultation du titre acheté")
    void navigoSemaineEtConsultation() throws Exception {
        Reponse achat = appeler(post("/portefeuille/titres", "{\"typeTitreId\":5,\"dateValidite\":\"2027-06-16\"}")
                .header("Authorization", ALICE))
                .statut(201).contient("3200", "2027-06-14T00:00:00", "2027-06-20T23:59:59", "A_VENIR");
        Integer id = JsonPath.read(achat.corps(), "$.id");

        appeler(get("/portefeuille/titres/" + id).header("Authorization", ALICE))
                .statut(200).contient("Forfait Navigo Semaine", "A_VENIR");
    }

    @Test
    @DisplayName("Erreur 404 titre d'un autre usager")
    void titreDUnAutre() throws Exception {
        appeler(get("/portefeuille/titres/3").header("Authorization", ALICE)).statut(404).contient("introuvable");
    }

    @Test
    @DisplayName("Erreur 400 date dans le passe")
    void dateDansLePasse() throws Exception {
        appeler(post("/portefeuille/titres", "{\"typeTitreId\":4,\"dateValidite\":\"2026-12-01\"}")
                .header("Authorization", ALICE)).statut(400).contient("dans le pass");
    }

    @Test
    @DisplayName("Erreur 400 date pour un ticket unitaire")
    void dateTicketUnitaire() throws Exception {
        appeler(post("/portefeuille/titres", "{\"typeTitreId\":1,\"dateValidite\":\"2027-06-15\"}")
                .header("Authorization", ALICE)).statut(400).contient("ticket unitaire");
    }

    @Test
    @DisplayName("Erreur 400 format de date")
    void formatDeDate() throws Exception {
        appeler(post("/portefeuille/titres", "{\"typeTitreId\":4,\"dateValidite\":\"15/06/2027\"}")
                .header("Authorization", ALICE)).statut(400).contient("AAAA-MM-JJ");
    }

    @Test
    @DisplayName("Erreur 400 type de titre inconnu")
    void typeInconnu() throws Exception {
        appeler(post("/portefeuille/titres", "{\"typeTitreId\":99}").header("Authorization", ALICE))
                .statut(400).contient("Type de titre inconnu");
    }

    @Test
    @DisplayName("Erreur 400 type de titre absent")
    void typeAbsent() throws Exception {
        appeler(post("/portefeuille/titres", "{}").header("Authorization", ALICE)).statut(400).contient("typeTitreId");
    }

    @Test
    @DisplayName("Erreur 401 achat sans authentification")
    void achatSansAuthentification() throws Exception {
        appeler(post("/portefeuille/titres", "{\"typeTitreId\":1}")).statut(401);
    }

    // ----- Cas complémentaires -----

    @Test
    @DisplayName("Forfait jour sans date : valable aujourd'hui, donc VALIDE ; titres du jeu de données")
    void forfaitJourEtEtats() throws Exception {
        appeler(post("/portefeuille/titres", "{\"typeTitreId\":4}").header("Authorization", KARIM))
                .statut(201).contient("600", "2026-12-09T00:00:00", "2026-12-09T23:59:59", "\"VALIDE\"");
        appeler(get("/portefeuille/titres/1").header("Authorization", ALICE)).statut(200).contient("\"VALIDE\"");
        appeler(get("/portefeuille/titres/3").header("Authorization", KARIM)).statut(200).contient("EXPIRE");
        appeler(get("/portefeuille/titres/999").header("Authorization", KARIM)).statut(404);
        appeler(get("/portefeuille/titres/1")).statut(401);
    }
}
