package fr.ubo.mobilite.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import fr.ubo.mobilite.entities.LigneArret;
import fr.ubo.mobilite.entities.LigneArretPK;

/**
 * Accès à la desserte des lignes (LIGNE_ARRET).
 *
 * @author Liutwin / Claude
 */
public interface LigneArretRepository extends JpaRepository<LigneArret, LigneArretPK> {

    /**
     * Desserte d'une ligne dans un sens, dans l'ordre de passage.
     *
     * @param ligneId identifiant de la ligne
     * @param sens 0 ou 1
     * @return les arrêts desservis, triés par ordre
     */
    @Query("SELECT la FROM LigneArret la"
            + " WHERE la.ligneArretPK.ligneId = :ligneId AND la.ligneArretPK.sens = :sens"
            + " ORDER BY la.ordre")
    List<LigneArret> desserte(@Param("ligneId") int ligneId, @Param("sens") short sens);

    /**
     * Toutes les dessertes d'un arrêt (toutes lignes, tous sens).
     *
     * @param arretId identifiant de l'arrêt
     * @return les dessertes de l'arrêt
     */
    @Query("SELECT la FROM LigneArret la WHERE la.ligneArretPK.arretId = :arretId")
    List<LigneArret> passagesA(@Param("arretId") int arretId);
}
