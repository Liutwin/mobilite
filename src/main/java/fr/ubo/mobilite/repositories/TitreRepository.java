package fr.ubo.mobilite.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.ubo.mobilite.entities.Titre;

/**
 * Accès aux titres achetés.
 *
 * @author Liutwin / Claude
 */
public interface TitreRepository extends JpaRepository<Titre, Integer> {
}
