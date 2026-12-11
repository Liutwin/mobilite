package fr.ubo.mobilite.web.crud;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.ubo.mobilite.entities.JourFerie;
import fr.ubo.mobilite.repositories.JourFerieRepository;
import fr.ubo.mobilite.web.Api;

/**
 * CRUD généré de l'entité JourFerie : {@code /webresources/jourferie}.
 *
 * @author Liutwin / Claude
 */
@RestController
@RequestMapping(Api.RACINE + "/jourferie")
public class JourFerieController extends AbstractCrudController<JourFerie> {

    /**
     * @param depot dépôt de l'entité
     */
    public JourFerieController(JourFerieRepository depot) {
        super(JourFerie.class, depot);
    }
}
