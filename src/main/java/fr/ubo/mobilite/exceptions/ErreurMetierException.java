package fr.ubo.mobilite.exceptions;

/**
 * Erreur métier destinée au client : un code HTTP et un message en texte brut.
 * <p>
 * Remplace les {@code WebApplicationException} de JAX-RS construites avec une {@code Response}.
 * Les services lèvent ces exceptions sans dépendre de la couche web ; le
 * {@link fr.ubo.mobilite.web.GestionErreurs} les convertit en réponses HTTP.
 * <p>
 * Avec les EJB, une exception levée dans un EJB appelé par un autre EJB arrivait enveloppée
 * dans une {@code EJBException} (500 au lieu de 401) : ce piège n'existe plus avec Spring.
 *
 * @author Liutwin / Claude
 */
public abstract class ErreurMetierException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int statutHttp;

    /**
     * @param statutHttp code HTTP de la réponse
     * @param message message affiché au client
     */
    protected ErreurMetierException(int statutHttp, String message) {
        super(message);
        this.statutHttp = statutHttp;
    }

    /**
     * @return le code HTTP à renvoyer
     */
    public int getStatutHttp() {
        return statutHttp;
    }
}
