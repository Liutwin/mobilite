package fr.ubo.mobilite.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.ubo.mobilite.entities.TypeTitre;

/**
 * Accès au catalogue des titres.
 *
 * @author Liutwin / Claude
 */
public interface TypeTitreRepository extends JpaRepository<TypeTitre, Integer> {
}
