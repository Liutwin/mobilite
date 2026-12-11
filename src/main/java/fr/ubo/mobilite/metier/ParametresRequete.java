package fr.ubo.mobilite.metier;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Locale;

import fr.ubo.mobilite.exceptions.RequeteInvalideException;

/**
 * Lecture et validation des paramètres reçus du client (chaînes de requête ou champs JSON).
 * <p>
 * Les paramètres restent reçus sous forme de chaînes, comme dans le service JAX-RS,
 * pour renvoyer des messages d'erreur explicites plutôt que l'erreur de conversion générique du framework.
 *
 * @author Liutwin / Claude
 */
public final class ParametresRequete {

    private ParametresRequete() {
    }

    /**
     * Convertit une chaîne en constante d'enum, sans tenir compte de la casse.
     *
     * @param <E> type de l'enum
     * @param type classe de l'enum
     * @param valeur valeur reçue
     * @param nomParametre nom affiché dans le message d'erreur
     * @return la constante, ou {@code null} si la valeur est absente ou vide
     * @throws RequeteInvalideException si la valeur ne correspond à aucune constante
     */
    public static <E extends Enum<E>> E convertirEnum(Class<E> type, String valeur, String nomParametre) {
        if (estVide(valeur)) {
            return null;
        }
        try {
            return Enum.valueOf(type, valeur.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new RequeteInvalideException("Valeur invalide pour '" + nomParametre + "' : " + valeur
                    + ". Valeurs acceptées : " + Arrays.toString(type.getEnumConstants()) + ".");
        }
    }

    /**
     * Lit une date au format AAAA-MM-JJ.
     *
     * @param valeur valeur reçue
     * @param libelle début du message d'erreur (ex. « Date », « Date de validité »)
     * @return la date, ou {@code null} si la valeur est absente ou vide
     * @throws RequeteInvalideException si le format est invalide
     */
    public static LocalDate lireDate(String valeur, String libelle) {
        if (estVide(valeur)) {
            return null;
        }
        try {
            return LocalDate.parse(valeur.trim());
        } catch (DateTimeParseException e) {
            throw new RequeteInvalideException(libelle + " invalide : " + valeur + ". Format attendu : AAAA-MM-JJ.");
        }
    }

    /**
     * Lit une heure au format HH:mm.
     *
     * @param valeur valeur reçue
     * @return l'heure en minutes depuis minuit, ou {@code null} si absente
     * @throws RequeteInvalideException si le format est invalide
     */
    public static Integer lireHeure(String valeur) {
        if (estVide(valeur)) {
            return null;
        }
        try {
            LocalTime h = LocalTime.parse(valeur.trim());
            return h.getHour() * 60 + h.getMinute();
        } catch (DateTimeParseException e) {
            throw new RequeteInvalideException("Heure invalide : " + valeur + ". Format attendu : HH:mm.");
        }
    }

    /**
     * Lit un identifiant numérique facultatif.
     *
     * @param valeur valeur reçue
     * @param nomParametre nom affiché dans le message d'erreur
     * @return l'entier, ou {@code null} si absent
     * @throws RequeteInvalideException si la valeur n'est pas un entier
     */
    public static Integer lireEntier(String valeur, String nomParametre) {
        if (estVide(valeur)) {
            return null;
        }
        try {
            return Integer.valueOf(valeur.trim());
        } catch (NumberFormatException e) {
            throw new RequeteInvalideException("Valeur invalide pour '" + nomParametre + "' : "
                    + valeur + ". Un identifiant numérique est attendu.");
        }
    }

    /**
     * Lit un identifiant d'arrêt obligatoire.
     *
     * @param valeur valeur reçue
     * @param nomParametre nom affiché dans le message d'erreur
     * @return l'identifiant
     * @throws RequeteInvalideException si la valeur est absente ou non numérique
     */
    public static int lireIdentifiantObligatoire(String valeur, String nomParametre) {
        if (estVide(valeur)) {
            throw new RequeteInvalideException("Le paramètre '" + nomParametre
                    + "' (identifiant d'arrêt) est obligatoire.");
        }
        return lireEntier(valeur, nomParametre);
    }

    /**
     * Lit un sens de circulation facultatif.
     *
     * @param valeur valeur reçue
     * @return 0, 1, ou {@code null} si absent
     * @throws RequeteInvalideException si la valeur n'est ni 0 ni 1
     */
    public static Short lireSens(String valeur) {
        if (estVide(valeur)) {
            return null;
        }
        String v = valeur.trim();
        if (!"0".equals(v) && !"1".equals(v)) {
            throw new RequeteInvalideException("Valeur invalide pour 'sens' : " + valeur
                    + ". Valeurs acceptées : 0 (aller) ou 1 (retour).");
        }
        return Short.valueOf(v);
    }

    /**
     * Lit le type de recherche d'itinéraire.
     *
     * @param valeur {@code depart} (défaut) ou {@code arrivee}
     * @return {@code true} pour une recherche par heure d'arrivée
     * @throws RequeteInvalideException si la valeur est inconnue
     */
    public static boolean lireTypeArrivee(String valeur) {
        if (estVide(valeur)) {
            return false;
        }
        String v = valeur.trim().toLowerCase(Locale.ROOT);
        if ("depart".equals(v)) {
            return false;
        }
        if ("arrivee".equals(v)) {
            return true;
        }
        throw new RequeteInvalideException("Valeur invalide pour 'type' : " + valeur
                + ". Valeurs acceptées : depart, arrivee.");
    }

    /**
     * @param valeur chaîne à tester
     * @return {@code true} si la chaîne est nulle ou ne contient que des espaces
     */
    public static boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }
}
