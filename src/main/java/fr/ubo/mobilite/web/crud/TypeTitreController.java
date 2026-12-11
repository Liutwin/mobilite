package fr.ubo.mobilite.web.crud;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.ubo.mobilite.entities.TypeTitre;
import fr.ubo.mobilite.repositories.TypeTitreRepository;
import fr.ubo.mobilite.web.Api;

/**
 * CRUD généré de l'entité TypeTitre : {@code /webresources/typetitre}.
 *
 * @author Liutwin / Claude
 */
@RestController
@RequestMapping(Api.RACINE + "/typetitre")
public class TypeTitreController extends AbstractCrudController<TypeTitre> {

    /**
     * @param depot dépôt de l'entité
     */
    public TypeTitreController(TypeTitreRepository depot) {
        super(TypeTitre.class, depot);
    }
}
