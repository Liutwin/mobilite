package fr.ubo.mobilite.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.ubo.mobilite.entities.Arret;

/**
 * Accès aux arrêts. Remplace la façade EJB {@code AbstractFacade<Arret>} générée par NetBeans.
 *
 * @author Liutwin / Claude
 */
public interface ArretRepository extends JpaRepository<Arret, Integer> {
}
