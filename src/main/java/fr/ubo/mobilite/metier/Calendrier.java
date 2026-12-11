package fr.ubo.mobilite.metier;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import fr.ubo.mobilite.entities.enums.TypeJour;

/**
 * Règles de calendrier communes à horaire.3 et itinéraire.2.
 * <p>
 * Les heures sont manipulées en minutes depuis minuit. Une heure de passage peut dépasser
 * 24 h (1440 min) quand une course tardive passe minuit : l'ordre reste correct pour les
 * comparaisons, et {@link #formater(int)} affiche l'heure modulo 24 h.
 *
 * @author Liutwin / Claude
 */
public final class Calendrier {

    private static final int MINUTES_PAR_JOUR = 24 * 60;

    private Calendrier() {
    }

    /**
     * Calendrier de circulation d'une date : FERIE si c'est un jour férié (prioritaire,
     * même un week-end), WEEKEND le samedi et le dimanche, SEMAINE sinon.
     *
     * @param jour date à qualifier
     * @param ferie {@code true} si la date figure dans la table JOUR_FERIE
     * @return le type de jour
     */
    public static TypeJour typeDeJour(LocalDate jour, boolean ferie) {
        if (ferie) {
            return TypeJour.FERIE;
        }
        DayOfWeek j = jour.getDayOfWeek();
        return (j == DayOfWeek.SATURDAY || j == DayOfWeek.SUNDAY) ? TypeJour.WEEKEND : TypeJour.SEMAINE;
    }

    /**
     * @param heure heure lue en base
     * @return nombre de minutes depuis minuit
     */
    public static int minutesDepuisMinuit(LocalTime heure) {
        return heure.getHour() * 60 + heure.getMinute();
    }

    /**
     * Formate un nombre de minutes depuis minuit en HH:mm (modulo 24 h).
     *
     * @param minutes minutes depuis minuit, éventuellement au-delà de 24 h
     * @return l'heure au format HH:mm
     */
    public static String formater(int minutes) {
        int m = Math.floorMod(minutes, MINUTES_PAR_JOUR);
        return String.format("%02d:%02d", m / 60, m % 60);
    }
}
