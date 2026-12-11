package fr.ubo.mobilite.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import fr.ubo.mobilite.entities.Ligne;
import fr.ubo.mobilite.entities.enums.ModeTransport;
import fr.ubo.mobilite.entities.enums.TypeJour;

/**
 * Grille horaire d'une ligne (horaire.3) : un {@link SensHoraireDTO} par sens.
 *
 * @param ligneId identifiant de la ligne
 * @param code code de la ligne
 * @param mode mode de transport
 * @param date date consultée (absente si le calendrier a été demandé directement)
 * @param typeJour calendrier appliqué
 * @param grilles une grille par sens desservi
 * @author Liutwin / Claude
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"ligneId", "code", "mode", "date", "typeJour", "grilles"})
public record GrilleHoraireDTO(Integer ligneId, String code, ModeTransport mode, String date,
                               TypeJour typeJour, List<SensHoraireDTO> grilles) {

    /**
     * @param ligne ligne consultée
     * @param date date affichée, ou {@code null}
     * @param typeJour calendrier appliqué
     * @param grilles grilles par sens
     * @return la grille horaire
     */
    public static GrilleHoraireDTO de(Ligne ligne, String date, TypeJour typeJour, List<SensHoraireDTO> grilles) {
        return new GrilleHoraireDTO(ligne.getId(), ligne.getCode(), ligne.getMode(), date, typeJour, grilles);
    }
}
