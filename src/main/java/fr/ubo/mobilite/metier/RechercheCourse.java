package fr.ubo.mobilite.metier;

import java.util.List;
import java.util.Optional;

/**
 * Choix de la course qui répond le mieux à l'heure demandée (itinéraire.2), sur une ligne et un sens.
 *
 * @author Liutwin / Claude
 */
public final class RechercheCourse {

    /**
     * Passage retenu : heures (minutes depuis minuit) au départ et à l'arrivée du trajet.
     *
     * @param depart passage à l'arrêt de départ
     * @param arrivee passage à l'arrêt d'arrivée
     */
    public record Passage(int depart, int arrivee) {
    }

    private RechercheCourse() {
    }

    /**
     * Cherche la course à retenir.
     * <ul>
     * <li>recherche par départ : première course qui passe à l'arrêt de départ à partir de {@code reference} ;</li>
     * <li>recherche par arrivée : dernière course qui arrive au plus tard à {@code reference}.</li>
     * </ul>
     *
     * @param departsOrigine heures de départ du terminus (minutes), triées par ordre croissant
     * @param tempsDepart temps de parcours du terminus à l'arrêt de départ
     * @param tempsArrivee temps de parcours du terminus à l'arrêt d'arrivée
     * @param reference heure demandée (minutes depuis minuit)
     * @param rechercheArrivee {@code true} pour une recherche par heure d'arrivée
     * @return le passage retenu, ou vide si aucune course ne convient
     */
    public static Optional<Passage> choisir(List<Integer> departsOrigine, int tempsDepart, int tempsArrivee,
                                            int reference, boolean rechercheArrivee) {
        Passage retenu = null;
        for (int origine : departsOrigine) {
            int tA = origine + tempsDepart;
            int tB = origine + tempsArrivee;
            if (rechercheArrivee) {
                if (tB > reference) {
                    break; // courses triées : les suivantes arrivent encore plus tard
                }
                retenu = new Passage(tA, tB);
            } else if (tA >= reference) {
                retenu = new Passage(tA, tB);
                break;
            }
        }
        return Optional.ofNullable(retenu);
    }
}
