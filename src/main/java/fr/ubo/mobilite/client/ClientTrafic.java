package fr.ubo.mobilite.client;

import java.io.IOException;

/**
 * Client lourd de test de trafic.1 : joue plusieurs scénarios contre le service démarré
 * et affiche, pour chacun, la réponse obtenue et le verdict.
 * <p>
 * Argument optionnel : la racine REST du service
 * (par défaut http://localhost:8080/MobiliteServiceREST/webresources).
 * Les résultats attendus correspondent au jeu de données MobiliteDonnees.sql.
 * <p>
 * Lancement : {@code java -cp target/classes fr.ubo.mobilite.client.ClientTrafic}
 * (aucune dépendance hors JDK).
 *
 * @author Liutwin / Claude
 */
public class ClientTrafic {

    private static final String URL_PAR_DEFAUT = "http://localhost:8080/MobiliteServiceREST/webresources";

    /**
     * @param args racine REST du service, optionnelle
     */
    public static void main(String[] args) {
        String url = args.length > 0 ? args[0] : URL_PAR_DEFAUT;
        System.out.println("Client trafic.1 - service : " + url);
        try (TraficClient client = new TraficClient(url)) {
            int echecs = 0;
            echecs += scenario(client, "Toutes les lignes", null, null, null, 200, 4);
            echecs += scenario(client, "Lignes de métro", "metro", null, null, 200, 2);
            echecs += scenario(client, "Tram T2 (casse ignorée)", "tram", "t2", null, 200, 1);
            echecs += scenario(client, "Lignes ralenties", null, null, "ralenti", 200, 1);
            echecs += scenario(client, "Erreur : mode inconnu", "avion", null, null, 400, 0);
            echecs += scenario(client, "Erreur : ligne inexistante", "metro", "99", null, 404, 0);
            System.out.println();
            System.out.println(echecs == 0
                    ? "Bilan : 6 scénarios sur 6 réussis."
                    : "Bilan : " + echecs + " scénario(s) en échec sur 6.");
        } catch (IOException e) {
            System.out.println("Service injoignable : " + e.getMessage());
            System.out.println("Vérifiez que l'application Spring Boot est démarrée.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Joue un scénario et affiche le résultat.
     *
     * @return 0 si le résultat est conforme à l'attendu, 1 sinon
     */
    private static int scenario(TraficClient client, String titre, String mode, String code, String etat,
                                int statutAttendu, int nombreAttendu) throws IOException, InterruptedException {
        System.out.println();
        System.out.println("=== " + titre + " ===");
        System.out.println("GET /ligne/trafic" + TraficClient.parametres(mode, code, etat));
        ReponseTrafic reponse = client.etatTrafic(mode, code, etat);
        System.out.println("Statut HTTP : " + reponse.statut());
        if (reponse.messageErreur() != null) {
            System.out.println("Message : " + reponse.messageErreur());
        } else if (reponse.lignes().isEmpty()) {
            System.out.println("Aucune ligne.");
        } else {
            System.out.println(String.format("  %-12s %-6s %s", "MODE", "LIGNE", "ÉTAT DU TRAFIC"));
            for (LigneTrafic ligne : reponse.lignes()) {
                System.out.println(String.format("  %-12s %-6s %s", ligne.mode(), ligne.code(), ligne.etatTrafic()));
            }
        }
        boolean conforme = reponse.statut() == statutAttendu && reponse.lignes().size() == nombreAttendu;
        System.out.println(conforme
                ? "=> OK"
                : "=> ÉCHEC : attendu " + statutAttendu + " avec " + nombreAttendu + " ligne(s)");
        return conforme ? 0 : 1;
    }
}
