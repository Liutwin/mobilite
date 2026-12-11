package fr.ubo.mobilite.client;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

/**
 * Client de la méthode trafic.1 du service MobiliteServiceREST.
 * <p>
 * Migration : l'API client JAX-RS 2.0 (Jersey) est remplacée par le {@link HttpClient} du JDK,
 * pour que le client ne dépende d'aucune bibliothèque. La réponse est toujours demandée en XML
 * et lue avec le parseur DOM du JDK.
 *
 * @author Liutwin / Claude
 */
public class TraficClient implements AutoCloseable {

    /** Gestionnaire d'erreurs du parseur : relance les erreurs au lieu de les écrire sur la console. */
    private static final ErrorHandler SILENCIEUX = new ErrorHandler() {
        @Override
        public void warning(SAXParseException e) {
            // avertissement ignoré
        }

        @Override
        public void error(SAXParseException e) throws SAXException {
            throw e;
        }

        @Override
        public void fatalError(SAXParseException e) throws SAXException {
            throw e;
        }
    };

    private final HttpClient client;
    private final String urlTrafic;

    /**
     * @param urlService racine REST du service, par exemple
     *                   http://localhost:8080/MobiliteServiceREST/webresources
     */
    public TraficClient(String urlService) {
        this.client = HttpClient.newHttpClient();
        this.urlTrafic = urlService.replaceAll("/+$", "") + "/ligne/trafic";
    }

    /**
     * Appelle {@code GET /ligne/trafic} avec les filtres fournis.
     *
     * @param mode mode de transport, ou {@code null}
     * @param code code de la ligne, ou {@code null}
     * @param etat état du trafic, ou {@code null}
     * @return le code HTTP et les lignes, ou le message d'erreur du service
     * @throws IOException si le service est injoignable
     * @throws InterruptedException si l'appel est interrompu
     */
    public ReponseTrafic etatTrafic(String mode, String code, String etat) throws IOException, InterruptedException {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(urlTrafic + parametres(mode, code, etat)))
                .header("Accept", "application/xml")
                .GET()
                .build();
        HttpResponse<String> reponse = client.send(requete, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (reponse.statusCode() == 200) {
            return new ReponseTrafic(200, lireLignes(reponse.body()), null);
        }
        return new ReponseTrafic(reponse.statusCode(), List.of(), reponse.body());
    }

    /**
     * Construit la chaîne de requête ({@code ?mode=...&code=...&etat=...}) avec les filtres présents.
     *
     * @param mode mode de transport, ou {@code null}
     * @param code code de la ligne, ou {@code null}
     * @param etat état du trafic, ou {@code null}
     * @return la chaîne de requête, vide si aucun filtre
     */
    static String parametres(String mode, String code, String etat) {
        StringBuilder sb = new StringBuilder();
        ajouter(sb, "mode", mode);
        ajouter(sb, "code", code);
        ajouter(sb, "etat", etat);
        return sb.toString();
    }

    private static void ajouter(StringBuilder sb, String nom, String valeur) {
        if (valeur != null) {
            sb.append(sb.length() == 0 ? '?' : '&').append(nom).append('=')
              .append(URLEncoder.encode(valeur, StandardCharsets.UTF_8));
        }
    }

    /**
     * Lit la liste XML renvoyée par le service :
     * {@code <lignes><ligne><code>A</code><mode>RER</mode><etatTrafic>RALENTI</etatTrafic>...</ligne>...</lignes>}.
     * Les DTD sont refusées (protection XXE).
     *
     * @param xml document reçu
     * @return les lignes lues
     */
    static List<LigneTrafic> lireLignes(String xml) {
        try {
            DocumentBuilderFactory fabrique = DocumentBuilderFactory.newInstance();
            fabrique.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            fabrique.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder lecteur = fabrique.newDocumentBuilder();
            lecteur.setErrorHandler(SILENCIEUX); // l'erreur remonte en exception, pas sur la console
            Document document = lecteur.parse(new InputSource(new StringReader(xml)));
            NodeList noeuds = document.getElementsByTagName("ligne");
            List<LigneTrafic> lignes = new ArrayList<>();
            for (int i = 0; i < noeuds.getLength(); i++) {
                Element ligne = (Element) noeuds.item(i);
                lignes.add(new LigneTrafic(texte(ligne, "code"), texte(ligne, "mode"), texte(ligne, "etatTrafic")));
            }
            return lignes;
        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new IllegalStateException("Réponse XML illisible : " + xml, e);
        }
    }

    private static String texte(Element parent, String balise) {
        NodeList noeuds = parent.getElementsByTagName(balise);
        return noeuds.getLength() == 0 ? "" : noeuds.item(0).getTextContent();
    }

    @Override
    public void close() {
        client.close();
    }
}
