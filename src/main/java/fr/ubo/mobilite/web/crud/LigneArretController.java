package fr.ubo.mobilite.web.crud;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.ubo.mobilite.entities.LigneArret;
import fr.ubo.mobilite.entities.LigneArretPK;
import fr.ubo.mobilite.exceptions.RessourceIntrouvableException;
import fr.ubo.mobilite.repositories.LigneArretRepository;
import fr.ubo.mobilite.web.Api;

/**
 * CRUD de la desserte : {@code /webresources/lignearret}.
 * <p>
 * Clé composée : NetBeans l'avait exposée en paramètres matriciels
 * ({@code /lignearret/id;ligneId=1;arretId=4;sens=0}). La migration utilise trois segments de chemin,
 * plus simples à appeler : {@code /lignearret/{ligneId}/{arretId}/{sens}}.
 *
 * @author Liutwin / Claude
 */
@RestController
@RequestMapping(Api.RACINE + "/lignearret")
public class LigneArretController {

    private final LigneArretRepository depot;

    /**
     * @param depot dépôt des dessertes
     */
    public LigneArretController(LigneArretRepository depot) {
        this.depot = depot;
    }

    /**
     * @param entite desserte à créer
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void create(@RequestBody LigneArret entite) {
        depot.save(entite);
    }

    /**
     * @param ligneId identifiant de la ligne
     * @param arretId identifiant de l'arrêt
     * @param sens sens de circulation
     * @param entite desserte modifiée
     */
    @PutMapping(value = "/{ligneId}/{arretId}/{sens}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void edit(@PathVariable("ligneId") int ligneId, @PathVariable("arretId") int arretId,
                     @PathVariable("sens") short sens, @RequestBody LigneArret entite) {
        entite.setLigneArretPK(new LigneArretPK(ligneId, arretId, sens));
        depot.save(entite);
    }

    /**
     * @param ligneId identifiant de la ligne
     * @param arretId identifiant de l'arrêt
     * @param sens sens de circulation
     */
    @DeleteMapping("/{ligneId}/{arretId}/{sens}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable("ligneId") int ligneId, @PathVariable("arretId") int arretId,
                       @PathVariable("sens") short sens) {
        LigneArretPK cle = new LigneArretPK(ligneId, arretId, sens);
        depot.delete(depot.findById(cle).orElseThrow(
                () -> new RessourceIntrouvableException("Desserte " + cle + " introuvable.")));
    }

    /**
     * @param ligneId identifiant de la ligne
     * @param arretId identifiant de l'arrêt
     * @param sens sens de circulation
     * @return 200 et la desserte, ou 204 si elle n'existe pas
     */
    @GetMapping(value = "/{ligneId}/{arretId}/{sens}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LigneArret> find(@PathVariable("ligneId") int ligneId,
                                           @PathVariable("arretId") int arretId,
                                           @PathVariable("sens") short sens) {
        return depot.findById(new LigneArretPK(ligneId, arretId, sens))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /**
     * @return toutes les dessertes
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<LigneArret> findAll() {
        return depot.findAll();
    }

    /**
     * @param from rang de la première desserte (à partir de 0)
     * @param to rang de la dernière desserte
     * @return les dessertes de la plage, bornes incluses
     */
    @GetMapping(value = "/{from}/{to}", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<LigneArret> findRange(@PathVariable("from") Integer from, @PathVariable("to") Integer to) {
        return depot.findAll().stream().skip(from).limit((long) to - from + 1).toList();
    }

    /**
     * @return le nombre de dessertes, en texte brut
     */
    @GetMapping(value = "/count", produces = MediaType.TEXT_PLAIN_VALUE)
    public String countREST() {
        return String.valueOf(depot.count());
    }
}
