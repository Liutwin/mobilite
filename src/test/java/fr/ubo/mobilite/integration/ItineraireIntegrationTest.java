package fr.ubo.mobilite.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ubo.mobilite.support.BaseIntegration;

/**
 * Scénario SoapUI « itineraire.2 - Recherche selon l'heure ».
 *
 * @author Liutwin / Claude
 */
@DisplayName("itinéraire.2 - Recherche selon l'heure")
class ItineraireIntegrationTest extends BaseIntegration {

    @Test
    @DisplayName("Depart a une heure donnee")
    void departAHeureDonnee() throws Exception {
        appeler(get("/itineraire").param("depart", "1").param("arrivee", "5").param("date", "2026-12-08")
                .param("heure", "07:10"))
                .statut(200).contient("DEPART_A", "07:15", "07:17", "RALENTI").ordre("07:24", "07:43");
    }

    @Test
    @DisplayName("Arrivee souhaitee")
    void arriveeSouhaitee() throws Exception {
        appeler(get("/itineraire").param("depart", "1").param("arrivee", "5").param("date", "2026-12-08")
                .param("heure", "08:00").param("type", "arrivee"))
                .statut(200).contient("ARRIVEE_AVANT", "07:54", "07:58").ordre("07:45", "07:32");
    }

    @Test
    @DisplayName("Depart un samedi (WEEKEND)")
    void samedi() throws Exception {
        appeler(get("/itineraire").param("depart", "1").param("arrivee", "5").param("date", "2026-12-12")
                .param("heure", "07:10"))
                .statut(200).contient("WEEKEND", "08:00").ordre("08:09", "08:28");
    }

    @Test
    @DisplayName("Depart a Noel (FERIE)")
    void noel() throws Exception {
        appeler(get("/itineraire").param("depart", "1").param("arrivee", "5").param("date", "2026-12-25")
                .param("heure", "22:00"))
                .statut(200).contient("FERIE", "23:00").ordre("23:09", "23:28");
    }

    @Test
    @DisplayName("Sens retour")
    void sensRetour() throws Exception {
        appeler(get("/itineraire").param("depart", "5").param("arrivee", "1").param("date", "2026-12-08")
                .param("heure", "07:10"))
                .statut(200).contient("07:10").ordre("07:19", "07:36");
    }

    @Test
    @DisplayName("Depart immediat (horloge fixée au mercredi 9 décembre 2026, 10:00)")
    void departImmediat() throws Exception {
        appeler(get("/itineraire").param("depart", "1").param("arrivee", "5"))
                .statut(200).contient("DEPART_IMMEDIAT", "\"heureReference\":\"10:00\"", "2026-12-09");
    }

    @Test
    @DisplayName("Erreur 404 plus aucun depart")
    void plusAucunDepart() throws Exception {
        appeler(get("/itineraire").param("depart", "1").param("arrivee", "5").param("date", "2026-12-08")
                .param("heure", "23:50"))
                .statut(404).contient("plus aucun");
    }

    @Test
    @DisplayName("Erreur 404 ligne interrompue")
    void ligneInterrompue() throws Exception {
        appeler(get("/itineraire").param("depart", "1").param("arrivee", "17").param("date", "2026-12-08")
                .param("heure", "07:10"))
                .statut(404).contient("TRAM T2");
    }

    @Test
    @DisplayName("Erreur 404 pas de ligne directe")
    void pasDeLigneDirecte() throws Exception {
        appeler(get("/itineraire").param("depart", "10").param("arrivee", "7"))
                .statut(404).contient("Aucune ligne directe");
    }

    @Test
    @DisplayName("Erreur 404 arret inexistant")
    void arretInexistant() throws Exception {
        appeler(get("/itineraire").param("depart", "99").param("arrivee", "5")).statut(404).contient("introuvable");
    }

    @Test
    @DisplayName("Erreur 400 depart absent")
    void departAbsent() throws Exception {
        appeler(get("/itineraire").param("arrivee", "5")).statut(400).contient("'depart'");
    }

    @Test
    @DisplayName("Erreur 400 depart egal arrivee")
    void departEgalArrivee() throws Exception {
        appeler(get("/itineraire").param("depart", "5").param("arrivee", "5")).statut(400).contient("identiques");
    }

    @Test
    @DisplayName("Erreur 400 heure invalide")
    void heureInvalide() throws Exception {
        appeler(get("/itineraire").param("depart", "1").param("arrivee", "5").param("date", "2026-12-08")
                .param("heure", "25:00"))
                .statut(400).contient("HH:mm");
    }

    @Test
    @DisplayName("Erreur 400 type inconnu")
    void typeInconnu() throws Exception {
        appeler(get("/itineraire").param("depart", "1").param("arrivee", "5").param("date", "2026-12-08")
                .param("heure", "07:10").param("type", "xyz"))
                .statut(400).contient("'type'");
    }

    @Test
    @DisplayName("Erreur 400 arrivee sans heure")
    void arriveeSansHeure() throws Exception {
        appeler(get("/itineraire").param("depart", "1").param("arrivee", "5").param("date", "2026-12-08")
                .param("type", "arrivee"))
                .statut(400).contient("'heure'");
    }

    // ----- Cas complémentaires -----

    @Test
    @DisplayName("Autre jour sans heure : premiers départs de la journée")
    void autreJourSansHeure() throws Exception {
        appeler(get("/itineraire").param("depart", "1").param("arrivee", "5").param("date", "2026-12-10"))
                .statut(200).contient("DEPART_A", "\"heureReference\":\"00:00\"", "05:30");
    }

    @Test
    @DisplayName("Aucune arrivée possible avant 05:00")
    void aucuneArrivee() throws Exception {
        appeler(get("/itineraire").param("depart", "1").param("arrivee", "5").param("date", "2026-12-08")
                .param("heure", "05:00").param("type", "arrivee"))
                .statut(404).contient("aucune arrivée avant 05:00");
    }
}
