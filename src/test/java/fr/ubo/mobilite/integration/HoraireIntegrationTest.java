package fr.ubo.mobilite.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ubo.mobilite.support.BaseIntegration;

/**
 * Scénario SoapUI « horaire.3 - Grilles horaires ».
 *
 * @author Liutwin / Claude
 */
@DisplayName("horaire.3 - Grilles horaires")
class HoraireIntegrationTest extends BaseIntegration {

    @Test
    @DisplayName("RER A un mardi (SEMAINE)")
    void mardi() throws Exception {
        appeler(get("/horaire/lignes/1").param("date", "2026-12-08")).statut(200)
                .contient("SEMAINE").ordre("05:30", "23:30").ordre("05:33", "23:33");
    }

    @Test
    @DisplayName("RER A un samedi (WEEKEND)")
    void samedi() throws Exception {
        appeler(get("/horaire/lignes/1").param("date", "2026-12-12")).statut(200)
                .contient("WEEKEND").ordre("06:00", "23:45");
    }

    @Test
    @DisplayName("RER A a Noel (FERIE)")
    void noel() throws Exception {
        appeler(get("/horaire/lignes/1").param("date", "2026-12-25")).statut(200)
                .contient("FERIE").ordre("06:30", "23:00");
    }

    @Test
    @DisplayName("Type de jour demande directement")
    void typeJourDirect() throws Exception {
        appeler(get("/horaire/lignes/1").param("typeJour", "weekend")).statut(200)
                .contient("WEEKEND").neContientPas("\"date\"");
    }

    @Test
    @DisplayName("Un sens, a Chatelet")
    void unSens() throws Exception {
        appeler(get("/horaire/lignes/1").param("date", "2026-12-08").param("sens", "0").param("arret", "4"))
                .statut(200).ordre("05:37", "23:37").neContientPas("05:42");
    }

    @Test
    @DisplayName("Deux sens, a Chatelet")
    void deuxSens() throws Exception {
        appeler(get("/horaire/lignes/1").param("date", "2026-12-08").param("arret", "4"))
                .statut(200).ordre("05:37", "23:37").ordre("05:42", "23:42");
    }

    @Test
    @DisplayName("Erreur 404 arret non desservi")
    void arretNonDesservi() throws Exception {
        appeler(get("/horaire/lignes/3").param("date", "2026-12-08").param("arret", "1"))
                .statut(404).contient("pas desservi");
    }

    @Test
    @DisplayName("Erreur 404 ligne inexistante")
    void ligneInexistante() throws Exception {
        appeler(get("/horaire/lignes/99")).statut(404).contient("introuvable");
    }

    @Test
    @DisplayName("Erreur 400 date invalide")
    void dateInvalide() throws Exception {
        appeler(get("/horaire/lignes/1").param("date", "2026-13-01")).statut(400).contient("AAAA-MM-JJ");
    }

    @Test
    @DisplayName("Erreur 400 sens invalide")
    void sensInvalide() throws Exception {
        appeler(get("/horaire/lignes/1").param("sens", "2")).statut(400).contient("'sens'");
    }

    @Test
    @DisplayName("Erreur 400 arret non numerique")
    void arretNonNumerique() throws Exception {
        appeler(get("/horaire/lignes/1").param("arret", "abc")).statut(400).contient("'arret'");
    }

    @Test
    @DisplayName("Erreur 400 type de jour inconnu")
    void typeJourInconnu() throws Exception {
        appeler(get("/horaire/lignes/1").param("typeJour", "nuit")).statut(400).contient("'typeJour'");
    }

    @Test
    @DisplayName("Erreur 400 date et typeJour ensemble")
    void dateEtTypeJour() throws Exception {
        appeler(get("/horaire/lignes/1").param("date", "2026-12-25").param("typeJour", "semaine"))
                .statut(400).contient("pas les deux");
    }

    // ----- Cas complémentaires -----

    @Test
    @DisplayName("Sans date : jour de l'horloge (mercredi 9 décembre 2026, SEMAINE)")
    void sansDate() throws Exception {
        appeler(get("/horaire/lignes/3")).statut(200).contient("\"date\":\"2026-12-09\"", "SEMAINE", "Gare du Nord");
    }

    @Test
    @DisplayName("Identifiant de ligne non numérique : 400")
    void ligneNonNumerique() throws Exception {
        appeler(get("/horaire/lignes/abc")).statut(400).contient("'ligneId'");
    }

    @Test
    @DisplayName("Arrêt desservi dans un seul sens demandé : 404 avec le sens")
    void arretNonDesserviDansLeSens() throws Exception {
        appeler(get("/horaire/lignes/4").param("sens", "1").param("arret", "5")).statut(404).contient("sens 1");
    }
}
