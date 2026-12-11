package fr.ubo.mobilite.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import fr.ubo.mobilite.entities.Titre;
import fr.ubo.mobilite.entities.enums.CategorieTitre;
import fr.ubo.mobilite.metier.RegleValidite;

/**
 * Titre du portefeuille renvoyé au client (titres.2), avec son état de validité.
 * Les dates absentes (ticket non validé) ne figurent pas dans le JSON ; les autres sont écrites
 * en heure locale avec les secondes ({@code 2027-06-14T00:00:00}), format attendu par la suite SoapUI.
 *
 * @param id identifiant du titre
 * @param typeTitreId identifiant du type de titre
 * @param libelle libellé du type
 * @param categorie catégorie du type
 * @param dateAchat date et heure d'achat
 * @param prixPaye prix payé en centimes
 * @param dateDebutValidite début de validité
 * @param dateFinValidite fin de validité
 * @param etat NON_VALIDE, A_VENIR, VALIDE ou EXPIRE
 * @author Liutwin / Claude
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"id", "typeTitreId", "libelle", "categorie", "dateAchat", "prixPaye",
    "dateDebutValidite", "dateFinValidite", "etat"})
public record TitreDTO(Integer id, Integer typeTitreId, String libelle, CategorieTitre categorie,
                       @JsonFormat(pattern = FORMAT_DATE) LocalDateTime dateAchat, int prixPaye,
                       @JsonFormat(pattern = FORMAT_DATE) LocalDateTime dateDebutValidite,
                       @JsonFormat(pattern = FORMAT_DATE) LocalDateTime dateFinValidite, String etat) {

    /** Format JSON des dates : heure locale, secondes toujours présentes. */
    public static final String FORMAT_DATE = "yyyy-MM-dd'T'HH:mm:ss";

    /**
     * @param t titre acheté
     * @param maintenant instant de référence pour l'état de validité
     * @return la vue client du titre
     */
    public static TitreDTO de(Titre t, LocalDateTime maintenant) {
        return new TitreDTO(t.getId(), t.getTypeTitreId().getId(), t.getTypeTitreId().getLibelle(),
                t.getTypeTitreId().getCategorie(), t.getDateAchat(), t.getPrixPaye(),
                t.getDateDebutValidite(), t.getDateFinValidite(),
                RegleValidite.etat(t.getDateDebutValidite(), t.getDateFinValidite(), maintenant));
    }
}
