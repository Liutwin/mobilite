package fr.ubo.mobilite.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ubo.mobilite.support.BaseIntegration;

/**
 * Scénario SoapUI « trafic.1 - Etat du trafic », plus la variante XML utilisée par le client lourd.
 *
 * @author Liutwin / Claude
 */
@DisplayName("trafic.1 - État du trafic")
class TraficIntegrationTest extends BaseIntegration {

    @Test
    @DisplayName("Toutes les lignes")
    void toutesLesLignes() throws Exception {
        appeler(get("/ligne/trafic")).statut(200).type("application/json")
                .contient("RALENTI", "INTERROMPU", "NORMAL");
    }

    @Test
    @DisplayName("Lignes de metro")
    void lignesDeMetro() throws Exception {
        appeler(get("/ligne/trafic").param("mode", "metro")).statut(200)
                .contient("METRO").neContientPas("RER", "TRAM");
    }

    @Test
    @DisplayName("Ligne precise insensible a la casse")
    void lignePrecise() throws Exception {
        appeler(get("/ligne/trafic").param("mode", "tram").param("code", "t2")).statut(200)
                .contient("T2", "INTERROMPU");
    }

    @Test
    @DisplayName("Lignes ralenties")
    void lignesRalenties() throws Exception {
        appeler(get("/ligne/trafic").param("etat", "ralenti")).statut(200)
                .contient("RER").neContientPas("METRO");
    }

    @Test
    @DisplayName("Mode sans ligne : liste vide")
    void modeSansLigne() throws Exception {
        appeler(get("/ligne/trafic").param("mode", "bus")).statut(200).neContientPas("code");
    }

    @Test
    @DisplayName("Erreur 400 mode inconnu")
    void modeInconnu() throws Exception {
        appeler(get("/ligne/trafic").param("mode", "avion")).statut(400).type("text/plain")
                .contient("Valeur invalide pour 'mode'");
    }

    @Test
    @DisplayName("Erreur 404 ligne inexistante")
    void ligneInexistante() throws Exception {
        appeler(get("/ligne/trafic").param("mode", "metro").param("code", "99")).statut(404)
                .contient("Aucune ligne");
    }

    @Test
    @DisplayName("Réponse XML pour le client lourd, tri par mode puis par code")
    void reponseXml() throws Exception {
        appeler(get("/ligne/trafic"), "application/xml").statut(200).type("application/xml")
                .contient("<lignes>", "<ligne>", "<code>A</code>", "<etatTrafic>RALENTI</etatTrafic>")
                .ordre("<code>1</code>", "<code>4</code>")
                .ordre("<mode>METRO</mode>", "<mode>RER</mode>")
                .ordre("<mode>RER</mode>", "<mode>TRAM</mode>");
    }

    @Test
    @DisplayName("Erreur en texte brut même quand le client demande du XML")
    void erreurXml() throws Exception {
        appeler(get("/ligne/trafic").param("etat", "bouchon"), "application/xml").statut(400)
                .type("text/plain").contient("Valeur invalide pour 'etat'");
    }
}
