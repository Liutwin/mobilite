package fr.ubo.mobilite.metier;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

import fr.ubo.mobilite.entities.enums.CategorieTitre;
import fr.ubo.mobilite.entities.enums.StatutTarifaire;
import fr.ubo.mobilite.exceptions.RequeteInvalideException;

/**
 * Règles de vente des titres (titres.2) : prix selon le statut, période de validité
 * selon la catégorie et état de validité d'un titre détenu.
 *
 * @author Liutwin / Claude
 */
public final class RegleValidite {

    /** Titre unitaire pas encore validé. */
    public static final String NON_VALIDE = "NON_VALIDE";
    /** Forfait dont la période n'a pas commencé. */
    public static final String A_VENIR = "A_VENIR";
    /** Titre utilisable maintenant. */
    public static final String VALIDE = "VALIDE";
    /** Titre dont la période est terminée. */
    public static final String EXPIRE = "EXPIRE";

    /**
     * Période de validité d'un forfait.
     *
     * @param debut premier instant de validité
     * @param fin dernier instant de validité
     */
    public record Periode(LocalDateTime debut, LocalDateTime fin) {
    }

    private RegleValidite() {
    }

    /**
     * Prix payé selon le statut tarifaire de l'usager : le prix est toujours fixé par le serveur.
     *
     * @param statut statut tarifaire de l'usager
     * @param prixPlein prix plein tarif, en centimes
     * @param prixReduit prix tarif réduit, en centimes
     * @return le prix à payer, en centimes
     */
    public static int prix(StatutTarifaire statut, int prixPlein, int prixReduit) {
        return statut == StatutTarifaire.REDUIT ? prixReduit : prixPlein;
    }

    /**
     * Calcule la période de validité selon la catégorie.
     * <ul>
     * <li>UNITAIRE : pas de dates, le ticket est validé à sa première utilisation ;</li>
     * <li>JOUR : le jour choisi, de 00:00:00 à 23:59:59 ;</li>
     * <li>SEMAINE : du lundi au dimanche de la semaine qui contient la date choisie ;</li>
     * <li>MOIS : du premier au dernier jour du mois qui contient la date choisie.</li>
     * </ul>
     *
     * @param categorie catégorie du titre
     * @param dateChoisie date demandée par l'usager, ou {@code null} pour aujourd'hui
     * @param aujourdhui date du jour
     * @return la période, ou {@code null} pour un ticket unitaire
     * @throws RequeteInvalideException si une date est fournie pour un ticket unitaire
     *                                  ou si la date choisie est dans le passé
     */
    public static Periode periode(CategorieTitre categorie, LocalDate dateChoisie, LocalDate aujourdhui) {
        if (categorie == CategorieTitre.UNITAIRE) {
            if (dateChoisie != null) {
                throw new RequeteInvalideException("Un ticket unitaire n'a pas de date de validité :"
                        + " il est validé à sa première utilisation.");
            }
            return null;
        }
        if (dateChoisie != null && dateChoisie.isBefore(aujourdhui)) {
            throw new RequeteInvalideException("La date de validité " + dateChoisie + " est dans le passé.");
        }
        LocalDate jour = dateChoisie != null ? dateChoisie : aujourdhui;
        LocalDate debut;
        LocalDate fin;
        switch (categorie) {
            case JOUR -> {
                debut = jour;
                fin = jour;
            }
            case SEMAINE -> {
                debut = jour.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                fin = debut.plusDays(6);
            }
            case MOIS -> {
                debut = jour.withDayOfMonth(1);
                fin = jour.with(TemporalAdjusters.lastDayOfMonth());
            }
            default -> throw new IllegalStateException("Catégorie non gérée : " + categorie);
        }
        return new Periode(debut.atStartOfDay(), fin.atTime(23, 59, 59));
    }

    /**
     * État de validité d'un titre à un instant donné.
     *
     * @param debut début de validité, {@code null} pour un ticket non validé
     * @param fin fin de validité, éventuellement {@code null}
     * @param maintenant instant de référence
     * @return NON_VALIDE, A_VENIR, VALIDE ou EXPIRE
     */
    public static String etat(LocalDateTime debut, LocalDateTime fin, LocalDateTime maintenant) {
        if (debut == null) {
            return NON_VALIDE;
        }
        if (maintenant.isBefore(debut)) {
            return A_VENIR;
        }
        if (fin != null && maintenant.isAfter(fin)) {
            return EXPIRE;
        }
        return VALIDE;
    }
}
