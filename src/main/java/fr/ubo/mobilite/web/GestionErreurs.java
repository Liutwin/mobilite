package fr.ubo.mobilite.web;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import fr.ubo.mobilite.exceptions.ErreurMetierException;
import fr.ubo.mobilite.exceptions.NonAuthentifieException;

/**
 * Conversion des exceptions en réponses HTTP, au même format que le service JAX-RS :
 * code HTTP + message en {@code text/plain;charset=UTF-8}.
 * <p>
 * Le type de contenu est fixé explicitement dans la réponse : Spring MVC l'utilise même si le
 * client a demandé du JSON ou du XML, ce qui évite un 406 sur les réponses d'erreur.
 *
 * @author Liutwin / Claude
 */
@RestControllerAdvice
public class GestionErreurs {

    private static final MediaType TEXTE_UTF8 = new MediaType(MediaType.TEXT_PLAIN, java.nio.charset.StandardCharsets.UTF_8);

    /**
     * Erreurs métier (400, 401, 404, 409). Un 401 annonce le schéma Basic dans WWW-Authenticate.
     *
     * @param e erreur levée par un service
     * @return la réponse d'erreur
     */
    @ExceptionHandler(ErreurMetierException.class)
    public ResponseEntity<String> erreurMetier(ErreurMetierException e) {
        ResponseEntity.BodyBuilder reponse = ResponseEntity.status(e.getStatutHttp()).contentType(TEXTE_UTF8);
        if (e instanceof NonAuthentifieException) {
            reponse.header(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"" + NonAuthentifieException.DOMAINE + "\"");
        }
        return reponse.body(e.getMessage());
    }

    /**
     * Corps JSON illisible (syntaxe, type de champ incompatible).
     *
     * @param e erreur de lecture du corps
     * @return 400 avec un message
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> corpsIllisible(HttpMessageNotReadableException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(TEXTE_UTF8)
                .body("Corps de requête invalide : JSON attendu.");
    }

    /**
     * Paramètre de chemin de mauvais type (ex. {@code /horaire/lignes/abc}).
     *
     * @param e erreur de conversion
     * @return 400 avec un message
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<String> typeInvalide(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).contentType(TEXTE_UTF8)
                .body("Valeur invalide pour '" + e.getName() + "' : " + e.getValue() + ".");
    }
}
