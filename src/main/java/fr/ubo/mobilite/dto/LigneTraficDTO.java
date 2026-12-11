package fr.ubo.mobilite.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import fr.ubo.mobilite.entities.Ligne;
import fr.ubo.mobilite.entities.enums.EtatTrafic;
import fr.ubo.mobilite.entities.enums.ModeTransport;

/**
 * Une ligne et son état de trafic (trafic.1). Mêmes champs que l'entité Ligne renvoyée
 * par le service d'origine, sans exposer l'entité JPA elle-même.
 *
 * @param id identifiant de la ligne
 * @param code code commercial (A, 1, 4, T2...)
 * @param mode mode de transport
 * @param etatTrafic NORMAL, RALENTI ou INTERROMPU
 * @author Liutwin / Claude
 */
@JsonPropertyOrder({"id", "code", "mode", "etatTrafic"})
public record LigneTraficDTO(Integer id, String code, ModeTransport mode, EtatTrafic etatTrafic) {

    /**
     * @param l ligne
     * @return son état de trafic
     */
    public static LigneTraficDTO de(Ligne l) {
        return new LigneTraficDTO(l.getId(), l.getCode(), l.getMode(), l.getEtatTrafic());
    }
}
