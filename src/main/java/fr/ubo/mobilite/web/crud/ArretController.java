package fr.ubo.mobilite.web.crud;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.ubo.mobilite.entities.Arret;
import fr.ubo.mobilite.repositories.ArretRepository;
import fr.ubo.mobilite.web.Api;

/**
 * CRUD des arrêts : {@code /webresources/arret}.
 *
 * @author Liutwin / Claude
 */
@RestController
@RequestMapping(Api.RACINE + "/arret")
public class ArretController extends AbstractCrudController<Arret> {

    /**
     * @param depot dépôt des arrêts
     */
    public ArretController(ArretRepository depot) {
        super(Arret.class, depot);
    }
}
