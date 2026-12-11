package fr.ubo.mobilite.exceptions;

/**
 * 409 Conflict : la création entre en conflit avec une donnée existante (email déjà utilisé).
 *
 * @author Liutwin / Claude
 */
public class ConflitException extends ErreurMetierException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message explication affichée au client
     */
    public ConflitException(String message) {
        super(409, message);
    }
}
