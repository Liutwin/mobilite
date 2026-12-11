package fr.ubo.mobilite.web.crud;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.ubo.mobilite.entities.Titre;
import fr.ubo.mobilite.repositories.TitreRepository;
import fr.ubo.mobilite.web.Api;

/**
 * CRUD généré de l'entité Titre : {@code /webresources/titre}.
 *
 * @author Liutwin / Claude
 */
@RestController
@RequestMapping(Api.RACINE + "/titre")
public class TitreController extends AbstractCrudController<Titre> {

    /**
     * @param depot dépôt de l'entité
     */
    public TitreController(TitreRepository depot) {
        super(Titre.class, depot);
    }
}
