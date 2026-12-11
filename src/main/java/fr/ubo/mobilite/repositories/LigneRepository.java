package fr.ubo.mobilite.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.ubo.mobilite.entities.Ligne;

/**
 * Accès aux lignes. Le filtrage dynamique de trafic.1 est fait en Criteria
 * dans {@link fr.ubo.mobilite.services.TraficService}.
 *
 * @author Liutwin / Claude
 */
public interface LigneRepository extends JpaRepository<Ligne, Integer> {
}
