package fr.ubo.mobilite.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import fr.ubo.mobilite.entities.enums.TypeJour;

/**
 * Résultat d'une recherche d'itinéraire (itinéraire.2).
 *
 * @param depart nom de l'arrêt de départ
 * @param arrivee nom de l'arrêt d'arrivée
 * @param date date du trajet (AAAA-MM-JJ)
 * @param typeJour calendrier appliqué
 * @param typeRecherche DEPART_IMMEDIAT, DEPART_A ou ARRIVEE_AVANT
 * @param heureReference heure de référence de la recherche (HH:mm)
 * @param trajets trajets trouvés, le meilleur en premier
 * @param lignesInterrompues lignes directes écartées car interrompues
 * @author Liutwin / Claude
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"depart", "arrivee", "date", "typeJour", "typeRecherche", "heureReference",
    "trajets", "lignesInterrompues"})
public record ItineraireDTO(String depart, String arrivee, String date, TypeJour typeJour,
                            String typeRecherche, String heureReference,
                            List<TrajetDTO> trajets, List<String> lignesInterrompues) {

    /** Départ immédiat (aucune heure fournie, date du jour). */
    public static final String DEPART_IMMEDIAT = "DEPART_IMMEDIAT";
    /** Premier départ à partir d'une heure donnée. */
    public static final String DEPART_A = "DEPART_A";
    /** Dernier trajet arrivant au plus tard à une heure donnée. */
    public static final String ARRIVEE_AVANT = "ARRIVEE_AVANT";
}
