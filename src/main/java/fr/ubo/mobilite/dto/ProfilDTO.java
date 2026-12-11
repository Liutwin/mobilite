package fr.ubo.mobilite.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import fr.ubo.mobilite.entities.Utilisateur;
import fr.ubo.mobilite.entities.enums.StatutTarifaire;

/**
 * Profil renvoyé au client (espace.1), sans le mot de passe.
 *
 * @param id identifiant de l'usager
 * @param email email de connexion
 * @param nom nom, éventuellement absent
 * @param prenom prénom, éventuellement absent
 * @param statutTarifaire PLEIN ou REDUIT
 * @author Liutwin / Claude
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"id", "email", "nom", "prenom", "statutTarifaire"})
public record ProfilDTO(Integer id, String email, String nom, String prenom, StatutTarifaire statutTarifaire) {

    /**
     * @param u usager
     * @return son profil
     */
    public static ProfilDTO de(Utilisateur u) {
        return new ProfilDTO(u.getId(), u.getEmail(), u.getNom(), u.getPrenom(), u.getStatutTarifaire());
    }
}
