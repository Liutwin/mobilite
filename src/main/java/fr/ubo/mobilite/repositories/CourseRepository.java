package fr.ubo.mobilite.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import fr.ubo.mobilite.entities.Course;
import fr.ubo.mobilite.entities.Ligne;
import fr.ubo.mobilite.entities.enums.TypeJour;

/**
 * Accès aux courses (départs du terminus).
 *
 * @author Liutwin / Claude
 */
public interface CourseRepository extends JpaRepository<Course, Integer> {

    /**
     * Courses d'une ligne, dans un sens, pour un calendrier, par heure de départ croissante.
     *
     * @param ligne ligne
     * @param sens 0 ou 1
     * @param typeJour calendrier
     * @return les courses triées
     */
    @Query("SELECT c FROM Course c"
            + " WHERE c.ligneId = :ligne AND c.sens = :sens AND c.typeJour = :typeJour"
            + " ORDER BY c.heureDepart")
    List<Course> grille(@Param("ligne") Ligne ligne, @Param("sens") short sens,
                        @Param("typeJour") TypeJour typeJour);
}
