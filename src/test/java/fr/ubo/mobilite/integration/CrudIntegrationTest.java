package fr.ubo.mobilite.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ubo.mobilite.support.BaseIntegration;

/**
 * Méthodes de base (CRUD) générées par NetBeans pour chaque entité, migrées dans
 * {@link fr.ubo.mobilite.web.crud.AbstractCrudController}.
 *
 * @author Liutwin / Claude
 */
@DisplayName("CRUD généré")
class CrudIntegrationTest extends BaseIntegration {

    @Test
    @DisplayName("Comptage de chaque entité, en texte brut")
    void comptages() throws Exception {
        assertEquals("17", appeler(get("/arret/count"), "text/plain").statut(200).corps());
        assertEquals("4", appeler(get("/ligne/count"), "text/plain").corps());
        assertEquals("3", appeler(get("/utilisateur/count"), "text/plain").corps());
        assertEquals("6", appeler(get("/typetitre/count"), "text/plain").corps());
        assertEquals("5", appeler(get("/titre/count"), "text/plain").corps());
        assertEquals("12", appeler(get("/jourferie/count"), "text/plain").corps());
        assertEquals("264", appeler(get("/course/count"), "text/plain").corps());
        assertEquals("48", appeler(get("/lignearret/count"), "text/plain").corps());
    }

    @Test
    @DisplayName("Lecture par identifiant, liste complète, plage ; 204 pour un identifiant inconnu")
    void lectures() throws Exception {
        appeler(get("/arret/1")).statut(200).contient("La Défense");
        appeler(get("/arret/999")).statut(204);
        appeler(get("/arret")).statut(200).contient("Porte de Versailles");
        appeler(get("/arret/0/1")).statut(200).contient("La Défense", "Charles de Gaulle").neContientPas("Auber");
        appeler(get("/ligne/1")).statut(200).contient("RER", "RALENTI");
        appeler(get("/course/1")).statut(200).contient("05:30", "SEMAINE");
        appeler(get("/jourferie/1")).statut(200).contient("2026-12-25");
        appeler(get("/typetitre/6")).statut(200).contient("Forfait Navigo Mois");
        appeler(get("/titre/2")).statut(200).contient("250");
    }

    @Test
    @DisplayName("Le mot de passe n'est jamais renvoyé par le CRUD utilisateur")
    void motDePasseMasque() throws Exception {
        appeler(get("/utilisateur/1")).statut(200).contient("alice.martin@example.com")
                .neContientPas("motDePasse", "0fadf52a");
    }

    @Test
    @DisplayName("Création, modification et suppression d'un arrêt")
    void cycleDeVie() throws Exception {
        appeler(post("/arret", "{\"nom\":\"Nanterre\",\"adresse\":\"Place de la Boule, 92000 Nanterre\"}"))
                .statut(204);
        assertEquals("18", appeler(get("/arret/count"), "text/plain").corps());
        appeler(get("/arret")).contient("Nanterre");

        appeler(put("/arret/17", "{\"id\":17,\"nom\":\"Porte de Versailles - Paris Expo\"}")).statut(204);
        appeler(get("/arret/17")).contient("Paris Expo");

        appeler(post("/jourferie", "{\"dateFerie\":\"2028-01-01\"}")).statut(204);
        appeler(delete("/jourferie/1")).statut(204);
        assertEquals("12", appeler(get("/jourferie/count"), "text/plain").corps());
        appeler(delete("/jourferie/999")).statut(404).contient("introuvable");
    }

    @Test
    @DisplayName("Desserte : clé composée en trois segments de chemin")
    void desserte() throws Exception {
        appeler(get("/lignearret/1/4/0")).statut(200).contient("\"ordre\":4", "Châtelet");
        appeler(get("/lignearret/1/17/0")).statut(204);
        appeler(get("/lignearret")).statut(200).contient("Mairie de Montrouge");
        appeler(get("/lignearret/0/2")).statut(200);

        appeler(put("/lignearret/1/4/0", "{\"ordre\":4,\"tempsDepuisOrigine\":8}")).statut(204);
        appeler(get("/lignearret/1/4/0")).contient("\"tempsDepuisOrigine\":8");

        appeler(post("/lignearret", "{\"ligneArretPK\":{\"ligneId\":3,\"arretId\":1,\"sens\":0},"
                + "\"ordre\":7,\"tempsDepuisOrigine\":40}")).statut(204);
        assertEquals("49", appeler(get("/lignearret/count"), "text/plain").corps());
        appeler(delete("/lignearret/3/1/0")).statut(204);
        appeler(delete("/lignearret/3/1/0")).statut(404);
    }
}
