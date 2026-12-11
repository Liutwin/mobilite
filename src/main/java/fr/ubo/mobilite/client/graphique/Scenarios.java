package fr.ubo.mobilite.client.graphique;

import java.util.List;
import java.util.Map;

/**
 * Scénarios de test repris de la suite SoapUI : pour chaque requête, le code HTTP attendu et un texte
 * qui doit figurer dans la réponse. Les mêmes scénarios sont joués par le client web (mobilite.html).
 *
 * @author Liutwin / Claude
 */
final class Scenarios {

    /** Remplacé dans les corps par une adresse unique à chaque exécution. */
    static final String EMAIL = "{email}";

    static final String ALICE = ServiceMobilite.basic("alice.martin@example.com", "Test1234!");
    static final String MAUVAIS = ServiceMobilite.basic("alice.martin@example.com", "mauvais");

    /**
     * Un scénario.
     *
     * @param fonction fonctionnalité testée (trafic.1...)
     * @param titre libellé
     * @param methode méthode HTTP
     * @param chemin chemin et chaîne de requête
     * @param auth en-tête Authorization, ou {@code null}
     * @param corps corps JSON, ou {@code null}
     * @param statut code HTTP attendu
     * @param contient texte attendu dans la réponse, ou {@code null}
     */
    record Scenario(String fonction, String titre, String methode, String chemin, String auth,
                    Map<String, Object> corps, int statut, String contient) {
    }

    private Scenarios() {
    }

    private static Scenario s(String f, String t, String m, String c, String a, Map<String, Object> b, int st,
                              String txt) {
        return new Scenario(f, t, m, c, a, b, st, txt);
    }

    static final List<Scenario> TOUS = List.of(
        s("trafic.1", "Toutes les lignes", "GET", "/ligne/trafic", null, null, 200, "RALENTI"),
        s("trafic.1", "Ligne précise, casse ignorée", "GET", "/ligne/trafic?mode=tram&code=t2", null, null, 200, "INTERROMPU"),
        s("trafic.1", "Erreur 400 mode inconnu", "GET", "/ligne/trafic?mode=avion", null, null, 400, "Valeur invalide pour 'mode'"),
        s("trafic.1", "Erreur 404 ligne inexistante", "GET", "/ligne/trafic?mode=metro&code=99", null, null, 404, "Aucune ligne"),
        s("itinéraire.2", "Départ à 07:10", "GET", "/itineraire?depart=1&arrivee=5&date=2026-12-08&heure=07:10", null, null, 200, "07:15"),
        s("itinéraire.2", "Arrivée avant 08:00", "GET", "/itineraire?depart=1&arrivee=5&date=2026-12-08&heure=08:00&type=arrivee", null, null, 200, "ARRIVEE_AVANT"),
        s("itinéraire.2", "Départ un samedi", "GET", "/itineraire?depart=1&arrivee=5&date=2026-12-12&heure=07:10", null, null, 200, "WEEKEND"),
        s("itinéraire.2", "Erreur 404 plus aucun départ", "GET", "/itineraire?depart=1&arrivee=5&date=2026-12-08&heure=23:50", null, null, 404, "plus aucun"),
        s("itinéraire.2", "Erreur 404 ligne interrompue", "GET", "/itineraire?depart=1&arrivee=17&date=2026-12-08&heure=07:10", null, null, 404, "TRAM T2"),
        s("itinéraire.2", "Erreur 400 départ = arrivée", "GET", "/itineraire?depart=5&arrivee=5", null, null, 400, "identiques"),
        s("horaire.3", "RER A un mardi", "GET", "/horaire/lignes/1?date=2026-12-08", null, null, 200, "SEMAINE"),
        s("horaire.3", "RER A à Noël", "GET", "/horaire/lignes/1?date=2026-12-25", null, null, 200, "FERIE"),
        s("horaire.3", "Un sens, à Châtelet", "GET", "/horaire/lignes/1?date=2026-12-08&sens=0&arret=4", null, null, 200, "05:37"),
        s("horaire.3", "Erreur 404 arrêt non desservi", "GET", "/horaire/lignes/3?date=2026-12-08&arret=1", null, null, 404, "pas desservi"),
        s("horaire.3", "Erreur 400 date et typeJour", "GET", "/horaire/lignes/1?date=2026-12-25&typeJour=semaine", null, null, 400, "pas les deux"),
        s("espace.1", "Connexion Alice", "GET", "/espace/profil", ALICE, null, 200, "alice.martin@example.com"),
        s("espace.1", "Erreur 401 mauvais mot de passe", "GET", "/espace/profil", MAUVAIS, null, 401, "incorrect"),
        s("espace.1", "Inscription", "POST", "/espace/inscription", null,
            Map.of("email", EMAIL, "motDePasse", "Secret123", "nom", "Test", "prenom", "Client", "statutTarifaire", "reduit"),
            201, "REDUIT"),
        s("espace.1", "Erreur 409 email déjà utilisé", "POST", "/espace/inscription", null,
            Map.of("email", EMAIL, "motDePasse", "Secret123"), 409, "Un compte existe"),
        s("espace.1", "Erreur 400 mot de passe trop court", "POST", "/espace/inscription", null,
            Map.of("email", "court@example.com", "motDePasse", "court"), 400, "8 caract"),
        s("espace.1", "Modification du prénom", "PUT", "/espace/profil", ALICE, Map.of("prenom", "Alicia"), 200, "Alicia"),
        s("espace.1", "Remise du prénom d'origine", "PUT", "/espace/profil", ALICE, Map.of("prenom", "Alice"), 200, "Alice"),
        s("titres.2", "Achat ticket unitaire", "POST", "/portefeuille/titres", ALICE, Map.of("typeTitreId", 1), 201, "NON_VALIDE"),
        s("titres.2", "Achat Navigo Semaine à venir", "POST", "/portefeuille/titres", ALICE,
            Map.of("typeTitreId", 5, "dateValidite", "2027-06-16"), 201, "A_VENIR"),
        s("titres.2", "Erreur 404 titre d'un autre usager", "GET", "/portefeuille/titres/3", ALICE, null, 404, "introuvable"),
        s("titres.2", "Erreur 400 date dans le passé", "POST", "/portefeuille/titres", ALICE,
            Map.of("typeTitreId", 4, "dateValidite", "2026-12-01"), 400, "dans le pass"),
        s("titres.2", "Erreur 401 achat sans authentification", "POST", "/portefeuille/titres", null,
            Map.of("typeTitreId", 1), 401, null));
}
