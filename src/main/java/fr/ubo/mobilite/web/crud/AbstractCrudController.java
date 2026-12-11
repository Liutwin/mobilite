package fr.ubo.mobilite.web.crud;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import fr.ubo.mobilite.exceptions.RessourceIntrouvableException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

/**
 * Méthodes de base générées par NetBeans pour chaque entité (« RESTful Web Services from Entity Classes »),
 * regroupées dans un contrôleur générique.
 * <p>
 * Équivaut au couple {@code AbstractFacade<T>} + {@code XxxFacadeREST} du service Java EE.
 * Mêmes URL et mêmes codes : 204 pour la création, la modification et la suppression,
 * 204 aussi pour un GET d'un identifiant inexistant (JAX-RS renvoie 204 quand la ressource vaut null).
 * <ul>
 * <li>{@code POST /xxx}, {@code PUT /xxx/{id}}, {@code DELETE /xxx/{id}}</li>
 * <li>{@code GET /xxx/{id}}, {@code GET /xxx}, {@code GET /xxx/{from}/{to}}, {@code GET /xxx/count}</li>
 * </ul>
 * Les sous-classes portent le {@code @RequestMapping} ; Spring MVC détecte les méthodes héritées.
 *
 * @param <T> type de l'entité (identifiant entier)
 * @author Liutwin / Claude
 */
public abstract class AbstractCrudController<T> {

    private final Class<T> classeEntite;
    private final JpaRepository<T, Integer> depot;

    @PersistenceContext
    private EntityManager em;

    /**
     * @param classeEntite classe de l'entité (pour les requêtes Criteria de findRange)
     * @param depot dépôt Spring Data de l'entité
     */
    protected AbstractCrudController(Class<T> classeEntite, JpaRepository<T, Integer> depot) {
        this.classeEntite = classeEntite;
        this.depot = depot;
    }

    /**
     * @param entite entité à créer (identifiant ignoré, généré par Derby)
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void create(@RequestBody T entite) {
        depot.save(entite);
    }

    /**
     * Comme le code généré d'origine, l'identifiant du chemin n'est pas utilisé :
     * c'est celui du corps qui désigne l'entité modifiée.
     *
     * @param id identifiant (non utilisé)
     * @param entite entité modifiée
     */
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void edit(@PathVariable("id") Integer id, @RequestBody T entite) {
        depot.save(entite);
    }

    /**
     * @param id identifiant de l'entité à supprimer
     * @throws RessourceIntrouvableException 404 si l'entité n'existe pas (le code d'origine levait une erreur 500)
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable("id") Integer id) {
        T entite = depot.findById(id).orElseThrow(
                () -> new RessourceIntrouvableException(classeEntite.getSimpleName() + " " + id + " introuvable."));
        depot.delete(entite);
    }

    /**
     * @param id identifiant
     * @return 200 et l'entité, ou 204 si elle n'existe pas
     */
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<T> find(@PathVariable("id") Integer id) {
        return depot.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }

    /**
     * @return toutes les entités
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<T> findAll() {
        return depot.findAll();
    }

    /**
     * Plage d'entités, bornes incluses, comme {@code AbstractFacade.findRange}, triée par identifiant.
     *
     * @param from rang de la première entité (à partir de 0)
     * @param to rang de la dernière entité
     * @return les entités de la plage
     */
    @GetMapping(value = "/{from}/{to}", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<T> findRange(@PathVariable("from") Integer from, @PathVariable("to") Integer to) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<T> cq = cb.createQuery(classeEntite);
        Root<T> racine = cq.from(classeEntite);
        cq.select(racine).orderBy(cb.asc(racine.get("id"))); // ordre stable d'un appel à l'autre
        return em.createQuery(cq)
                .setFirstResult(from)
                .setMaxResults(to - from + 1)
                .getResultList();
    }

    /**
     * @return le nombre d'entités, en texte brut
     */
    @GetMapping(value = "/count", produces = MediaType.TEXT_PLAIN_VALUE)
    public String countREST() {
        return String.valueOf(depot.count());
    }
}
