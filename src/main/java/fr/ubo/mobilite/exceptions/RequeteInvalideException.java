package fr.ubo.mobilite.exceptions;

/**
 * 400 Bad Request : paramètre absent, mal formé ou incohérent.
 *
 * @author Liutwin / Claude
 */
public class RequeteInvalideException extends ErreurMetierException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message raison du refus, affichée au client
     */
    public RequeteInvalideException(String message) {
        super(400, message);
    }
}
