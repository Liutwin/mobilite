package fr.ubo.mobilite.web;

import java.net.URI;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Constantes et outils communs aux contrôleurs REST.
 * <p>
 * {@code /webresources} remplace l'{@code @ApplicationPath("webresources")} de JAX-RS :
 * avec le contexte {@code /MobiliteServiceREST}, les URL restent identiques à celles du
 * service GlassFish, donc la suite SoapUI et le client lourd fonctionnent sans modification.
 *
 * @author Liutwin / Claude
 */
public final class Api {

    /** Racine des ressources REST, sous le contexte de l'application. */
    public static final String RACINE = "/webresources";

    private Api() {
    }

    /**
     * Construit l'URI absolue d'une ressource, pour l'en-tête Location d'une réponse 201
     * (équivalent de {@code uriInfo.getBaseUriBuilder()} en JAX-RS).
     *
     * @param chemin chemin sous la racine REST, ex. {@code /espace/profil}
     * @return l'URI absolue
     */
    public static URI emplacement(String chemin) {
        return ServletUriComponentsBuilder.fromCurrentContextPath().path(RACINE + chemin).build().toUri();
    }
}
