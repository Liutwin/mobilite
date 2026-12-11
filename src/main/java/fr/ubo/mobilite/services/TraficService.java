package fr.ubo.mobilite.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.ubo.mobilite.dto.LigneTraficDTO;
import fr.ubo.mobilite.entities.Ligne;
import fr.ubo.mobilite.entities.enums.EtatTrafic;
import fr.ubo.mobilite.entities.enums.ModeTransport;
import fr.ubo.mobilite.exceptions.RessourceIntrouvableException;
import fr.ubo.mobilite.metier.ParametresRequete;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

/**
 * trafic.1 - État du trafic par mode de transport et par ligne.
 * <p>
 * La requête Criteria du service d'origine est conservée telle quelle : un prédicat par filtre
 * présent. Une requête JPQL avec {@code :param IS NULL} serait plus courte, mais Derby refuse
 * les paramètres non typés dans ce type d'expression.
 *
 * @author Liutwin / Claude
 */
@Service
@Transactional(readOnly = true)
public class TraficService {

    @PersistenceContext
    private EntityManager em;

    /**
     * Lignes correspondant aux filtres, triées par mode puis par code.
     * Les trois filtres sont optionnels, combinables et insensibles à la casse.
     *
     * @param mode mode de transport (METRO, RER, TRANSILIEN, TRAM, BUS), optionnel
     * @param code code de la ligne (ex. 4, A, T2), optionnel
     * @param etat état du trafic (NORMAL, RALENTI, INTERROMPU), optionnel
     * @return les lignes et leur état
     * @throws fr.ubo.mobilite.exceptions.RequeteInvalideException 400 si {@code mode} ou {@code etat} est inconnu
     * @throws RessourceIntrouvableException 404 si un {@code code} est demandé et qu'aucune ligne ne correspond
     */
    public List<LigneTraficDTO> etatTrafic(String mode, String code, String etat) {
        ModeTransport modeEnum = ParametresRequete.convertirEnum(ModeTransport.class, mode, "mode");
        EtatTrafic etatEnum = ParametresRequete.convertirEnum(EtatTrafic.class, etat, "etat");
        String codeFiltre = ParametresRequete.estVide(code) ? null : code.trim().toUpperCase(Locale.ROOT);

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Ligne> cq = cb.createQuery(Ligne.class);
        Root<Ligne> l = cq.from(Ligne.class);
        List<Predicate> predicats = new ArrayList<>();
        if (modeEnum != null) {
            predicats.add(cb.equal(l.get("mode"), modeEnum));
        }
        if (codeFiltre != null) {
            predicats.add(cb.equal(cb.upper(l.<String>get("code")), codeFiltre)); // ?code=t2 trouve "T2"
        }
        if (etatEnum != null) {
            predicats.add(cb.equal(l.get("etatTrafic"), etatEnum));
        }
        cq.select(l)
          .where(predicats.toArray(new Predicate[0]))
          .orderBy(cb.asc(l.get("mode")), cb.asc(l.get("code")));
        List<Ligne> lignes = em.createQuery(cq).getResultList();

        if (codeFiltre != null && lignes.isEmpty()) {
            throw new RessourceIntrouvableException("Aucune ligne trouvée pour le code '" + code.trim() + "'"
                    + (modeEnum != null ? " en mode " + modeEnum : "")
                    + (etatEnum != null ? " avec l'état " + etatEnum : "") + ".");
        }
        return lignes.stream().map(LigneTraficDTO::de).toList();
    }
}
