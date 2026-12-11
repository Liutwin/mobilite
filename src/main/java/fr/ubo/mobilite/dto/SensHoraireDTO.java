package fr.ubo.mobilite.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Grille horaire d'un sens de circulation à un arrêt (horaire.3).
 *
 * @param sens 0 (aller) ou 1 (retour)
 * @param origine terminus de départ
 * @param direction terminus d'arrivée
 * @param arret arrêt auquel les heures de passage sont calculées
 * @param premierDepart premier passage (HH:mm), absent s'il n'y a aucune course
 * @param dernierDepart dernier passage (HH:mm), absent s'il n'y a aucune course
 * @param nombreDeparts nombre de passages
 * @param departs passages dans l'ordre chronologique
 * @author Liutwin / Claude
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"sens", "origine", "direction", "arret", "premierDepart", "dernierDepart",
    "nombreDeparts", "departs"})
public record SensHoraireDTO(short sens, String origine, String direction, String arret,
                             String premierDepart, String dernierDepart, int nombreDeparts,
                             List<String> departs) {

    /**
     * Construit la grille en déduisant premier et dernier départ de la liste des passages.
     *
     * @param sens sens de circulation
     * @param origine terminus de départ
     * @param direction terminus d'arrivée
     * @param arret arrêt de calcul
     * @param departs passages triés
     * @return la grille
     */
    public static SensHoraireDTO de(short sens, String origine, String direction, String arret,
                                    List<String> departs) {
        return new SensHoraireDTO(sens, origine, direction, arret,
                departs.isEmpty() ? null : departs.get(0),
                departs.isEmpty() ? null : departs.get(departs.size() - 1),
                departs.size(), departs);
    }
}
