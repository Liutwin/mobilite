package fr.ubo.mobilite.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import fr.ubo.mobilite.entities.Ligne;
import fr.ubo.mobilite.entities.enums.EtatTrafic;
import fr.ubo.mobilite.entities.enums.ModeTransport;
import fr.ubo.mobilite.metier.Calendrier;

/**
 * Trajet direct proposé par itinéraire.2.
 *
 * @param ligneId identifiant de la ligne
 * @param code code de la ligne
 * @param mode mode de transport
 * @param etatTrafic état du trafic (une ligne ralentie est proposée avec son état)
 * @param sens sens de circulation
 * @param direction terminus vers lequel circule la course
 * @param heureDepart passage à l'arrêt de départ (HH:mm)
 * @param heureArrivee passage à l'arrêt d'arrivée (HH:mm)
 * @param dureeMinutes durée du trajet
 * @param nombreArrets nombre d'arrêts parcourus
 * @param minutesDepart passage au départ en minutes depuis minuit (tri interne, non exposé)
 * @param minutesArrivee passage à l'arrivée en minutes depuis minuit (tri interne, non exposé)
 * @author Liutwin / Claude
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"ligneId", "code", "mode", "etatTrafic", "sens", "direction", "heureDepart",
    "heureArrivee", "dureeMinutes", "nombreArrets"})
public record TrajetDTO(Integer ligneId, String code, ModeTransport mode, EtatTrafic etatTrafic,
                        short sens, String direction, String heureDepart, String heureArrivee,
                        int dureeMinutes, int nombreArrets,
                        @JsonIgnore int minutesDepart, @JsonIgnore int minutesArrivee) {

    /**
     * @param ligne ligne empruntée
     * @param sens sens de circulation
     * @param direction terminus
     * @param minutesDepart passage au départ (minutes depuis minuit)
     * @param minutesArrivee passage à l'arrivée (minutes depuis minuit)
     * @param nombreArrets nombre d'arrêts parcourus
     * @return le trajet
     */
    public static TrajetDTO de(Ligne ligne, short sens, String direction,
                               int minutesDepart, int minutesArrivee, int nombreArrets) {
        return new TrajetDTO(ligne.getId(), ligne.getCode(), ligne.getMode(), ligne.getEtatTrafic(),
                sens, direction, Calendrier.formater(minutesDepart), Calendrier.formater(minutesArrivee),
                minutesArrivee - minutesDepart, nombreArrets, minutesDepart, minutesArrivee);
    }
}
