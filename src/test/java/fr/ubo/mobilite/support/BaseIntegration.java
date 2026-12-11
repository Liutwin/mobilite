package fr.ubo.mobilite.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import fr.ubo.mobilite.MobiliteApplication;
import fr.ubo.mobilite.web.Api;

/**
 * Base des tests d'intégration : application complète (contrôleurs, services, JPA) sur une base
 * Derby en mémoire chargée avec MobiliteBDD.sql et MobiliteDonnees.sql, horloge fixe.
 * <p>
 * Chaque test s'exécute dans une transaction annulée à la fin : la base revient à l'état
 * du jeu de données, comme si SoapUI tournait toujours sur une base fraîchement rechargée.
 * Les assertions reprennent celles de SoapUI : code HTTP, « contient », « ne contient pas »
 * et ordre d'apparition (expressions régulières {@code (?s).*A.*B.*}).
 *
 * @author Liutwin / Claude
 */
@SpringBootTest(classes = {MobiliteApplication.class, HorlogeFixe.class})
@Transactional
public abstract class BaseIntegration {

    /** alice.martin@example.com:Test1234! (statut PLEIN) */
    protected static final String ALICE = "Basic YWxpY2UubWFydGluQGV4YW1wbGUuY29tOlRlc3QxMjM0IQ==";
    /** karim.benali@example.com:Test1234! (statut REDUIT) */
    protected static final String KARIM = "Basic a2FyaW0uYmVuYWxpQGV4YW1wbGUuY29tOlRlc3QxMjM0IQ==";

    @Autowired
    private WebApplicationContext contexte;

    private MockMvc mvc;

    @BeforeEach
    void preparerMockMvc() {
        mvc = MockMvcBuilders.webAppContextSetup(contexte).build();
    }

    /** @param chemin chemin sous /webresources @return requête GET */
    protected static MockHttpServletRequestBuilder get(String chemin) {
        return MockMvcRequestBuilders.get(Api.RACINE + chemin);
    }

    /** @param chemin chemin sous /webresources @param json corps @return requête POST JSON */
    protected static MockHttpServletRequestBuilder post(String chemin, String json) {
        return MockMvcRequestBuilders.post(Api.RACINE + chemin).contentType(MediaType.APPLICATION_JSON).content(json);
    }

    /** @param chemin chemin sous /webresources @param json corps @return requête PUT JSON */
    protected static MockHttpServletRequestBuilder put(String chemin, String json) {
        return MockMvcRequestBuilders.put(Api.RACINE + chemin).contentType(MediaType.APPLICATION_JSON).content(json);
    }

    /** @param chemin chemin sous /webresources @return requête DELETE */
    protected static MockHttpServletRequestBuilder delete(String chemin) {
        return MockMvcRequestBuilders.delete(Api.RACINE + chemin);
    }

    /**
     * Exécute une requête avec {@code Accept: application/json}, comme SoapUI.
     *
     * @param requete requête préparée
     * @return la réponse, avec ses méthodes d'assertion
     * @throws Exception erreur MockMvc
     */
    protected Reponse appeler(MockHttpServletRequestBuilder requete) throws Exception {
        return appeler(requete, MediaType.APPLICATION_JSON_VALUE);
    }

    /**
     * @param requete requête préparée
     * @param accept valeur de l'en-tête Accept
     * @return la réponse
     * @throws Exception erreur MockMvc
     */
    protected Reponse appeler(MockHttpServletRequestBuilder requete, String accept) throws Exception {
        requete.header(HttpHeaders.ACCEPT, accept);
        return new Reponse(mvc.perform(requete).andReturn().getResponse());
    }

    /**
     * Réponse HTTP et assertions à la manière de SoapUI.
     */
    public static final class Reponse {

        private final MockHttpServletResponse reponse;
        private final String corps;

        Reponse(MockHttpServletResponse reponse) throws Exception {
            this.reponse = reponse;
            this.corps = reponse.getContentAsString(StandardCharsets.UTF_8);
        }

        /** @return le corps de la réponse */
        public String corps() {
            return corps;
        }

        /** @param nom nom de l'en-tête @return sa valeur */
        public String enTete(String nom) {
            return reponse.getHeader(nom);
        }

        /** @param attendu code HTTP attendu @return cette réponse */
        public Reponse statut(int attendu) {
            assertEquals(attendu, reponse.getStatus(), () -> "Statut HTTP inattendu, corps : " + corps);
            return this;
        }

        /** @param jetons textes attendus dans le corps @return cette réponse */
        public Reponse contient(String... jetons) {
            for (String j : jetons) {
                assertTrue(corps.contains(j), () -> "Le corps devrait contenir « " + j + " » : " + corps);
            }
            return this;
        }

        /** @param jetons textes interdits dans le corps @return cette réponse */
        public Reponse neContientPas(String... jetons) {
            for (String j : jetons) {
                assertFalse(corps.contains(j), () -> "Le corps ne devrait pas contenir « " + j + " » : " + corps);
            }
            return this;
        }

        /**
         * Assertion « Ordre » de SoapUI : {@code premier} apparaît avant {@code second}.
         *
         * @param premier texte attendu en premier
         * @param second texte attendu ensuite
         * @return cette réponse
         */
        public Reponse ordre(String premier, String second) {
            Pattern p = Pattern.compile("(?s).*" + Pattern.quote(premier) + ".*" + Pattern.quote(second) + ".*");
            assertTrue(p.matcher(corps).matches(),
                    () -> "« " + premier + " » devrait précéder « " + second + " » : " + corps);
            return this;
        }

        /** @param type début attendu du Content-Type @return cette réponse */
        public Reponse type(String type) {
            String reel = reponse.getContentType();
            assertTrue(reel != null && reel.startsWith(type), () -> "Content-Type inattendu : " + reel);
            return this;
        }
    }
}
