package fr.ubo.mobilite.exceptions;

/**
 * 401 Unauthorized : en-tête Authorization absent, mal formé ou identifiants faux.
 * La réponse porte l'en-tête {@code WWW-Authenticate: Basic realm="MobiliteServiceREST"}.
 *
 * @author Liutwin / Claude
 */
public class NonAuthentifieException extends ErreurMetierException {

    private static final long serialVersionUID = 1L;

    /** Domaine annoncé au client dans l'en-tête WWW-Authenticate. */
    public static final String DOMAINE = "MobiliteServiceREST";

    /**
     * @param message raison du refus, affichée au client
     */
    public NonAuthentifieException(String message) {
        super(401, message);
    }
}
