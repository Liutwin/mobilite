package fr.ubo.mobilite.client.graphique;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Accès HTTP au service MobiliteServiceREST (HttpClient du JDK, échanges en JSON).
 * <p>
 * Remplace les classes clientes générées par NetBeans (API client JAX-RS) : une seule méthode
 * {@link #appeler} sert à toutes les ressources, l'authentification Basic est posée à la main.
 *
 * @author Liutwin / Claude
 */
public class ServiceMobilite {

    /**
     * Réponse brute du service.
     *
     * @param statut code HTTP
     * @param corps corps de la réponse (JSON en cas de succès, texte du message en cas d'erreur)
     */
    public record Reponse(int statut, String corps) {

        /** @return vrai pour un code 2xx */
        public boolean succes() {
            return statut >= 200 && statut < 300;
        }

        /** @return le corps lu comme JSON */
        public Object json() {
            return corps.isBlank() ? null : Json.lire(corps);
        }
    }

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private volatile String racine;

    /**
     * @param racine racine REST, par exemple http://localhost:8080/MobiliteServiceREST/webresources
     */
    public ServiceMobilite(String racine) {
        setRacine(racine);
    }

    /** @param racine nouvelle racine REST */
    public final void setRacine(String racine) {
        this.racine = racine.trim().replaceAll("/+$", "");
    }

    /**
     * Appelle le service.
     *
     * @param methode GET, POST ou PUT
     * @param chemin chemin relatif à la racine, chaîne de requête comprise
     * @param corps objet envoyé en JSON, ou {@code null}
     * @param authorization valeur de l'en-tête Authorization, ou {@code null}
     * @return le code HTTP et le corps
     * @throws IOException si le service est injoignable
     * @throws InterruptedException si l'appel est interrompu
     */
    public Reponse appeler(String methode, String chemin, Object corps, String authorization)
            throws IOException, InterruptedException {
        HttpRequest.Builder requete = HttpRequest.newBuilder(URI.create(racine + chemin))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json");
        if (authorization != null) {
            requete.header("Authorization", authorization);
        }
        if (corps != null) {
            requete.header("Content-Type", "application/json; charset=UTF-8")
                   .method(methode, HttpRequest.BodyPublishers.ofString(Json.ecrire(corps), StandardCharsets.UTF_8));
        } else {
            requete.method(methode, HttpRequest.BodyPublishers.noBody());
        }
        HttpResponse<String> reponse = http.send(requete.build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return new Reponse(reponse.statusCode(), reponse.body());
    }

    /**
     * @param email identifiant
     * @param motDePasse mot de passe
     * @return la valeur de l'en-tête {@code Authorization: Basic ...}
     */
    public static String basic(String email, String motDePasse) {
        return "Basic " + Base64.getEncoder()
                .encodeToString((email + ":" + motDePasse).getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Construit la chaîne de requête avec les seuls paramètres renseignés.
     * Exemple : {@code requete("mode", "metro", "code", "")} donne {@code ?mode=metro}.
     *
     * @param nomsEtValeurs nom1, valeur1, nom2, valeur2...
     * @return la chaîne de requête, vide si aucun paramètre
     */
    public static String requete(String... nomsEtValeurs) {
        Map<String, String> parametres = new LinkedHashMap<>();
        for (int i = 0; i + 1 < nomsEtValeurs.length; i += 2) {
            String valeur = nomsEtValeurs[i + 1];
            if (valeur != null && !valeur.isBlank()) {
                parametres.put(nomsEtValeurs[i], valeur.trim());
            }
        }
        StringBuilder sb = new StringBuilder();
        parametres.forEach((nom, valeur) -> sb.append(sb.length() == 0 ? '?' : '&').append(nom).append('=')
                .append(URLEncoder.encode(valeur, StandardCharsets.UTF_8)));
        return sb.toString();
    }
}
