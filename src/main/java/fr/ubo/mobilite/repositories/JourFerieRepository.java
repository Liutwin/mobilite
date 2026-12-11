package fr.ubo.mobilite.repositories;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.ubo.mobilite.entities.JourFerie;

/**
 * Accès au calendrier des jours fériés.
 *
 * @author Liutwin / Claude
 */
public interface JourFerieRepository extends JpaRepository<JourFerie, Integer> {

    /**
     * Requête dérivée du nom de la méthode par Spring Data.
     *
     * @param dateFerie date testée
     * @return {@code true} si la date est fériée
     */
    boolean existsByDateFerie(LocalDate dateFerie);
}
