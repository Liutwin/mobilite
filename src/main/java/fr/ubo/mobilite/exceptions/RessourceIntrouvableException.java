package fr.ubo.mobilite.exceptions;

/**
 * 404 Not Found : ressource inexistante ou aucun résultat pour une recherche précise.
 *
 * @author Liutwin / Claude
 */
public class RessourceIntrouvableException extends ErreurMetierException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message explication affichée au client
     */
    public RessourceIntrouvableException(String message) {
        super(404, message);
    }
}
