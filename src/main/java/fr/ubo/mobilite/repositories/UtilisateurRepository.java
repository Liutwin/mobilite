package fr.ubo.mobilite.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.ubo.mobilite.entities.Utilisateur;

/**
 * Accès aux usagers.
 *
 * @author Liutwin / Claude
 */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Integer> {

    /**
     * @param email email normalisé (minuscules)
     * @return l'usager, s'il existe
     */
    Optional<Utilisateur> findByEmail(String email);
}
