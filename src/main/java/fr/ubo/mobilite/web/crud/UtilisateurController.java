package fr.ubo.mobilite.web.crud;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.ubo.mobilite.entities.Utilisateur;
import fr.ubo.mobilite.repositories.UtilisateurRepository;
import fr.ubo.mobilite.web.Api;

/**
 * CRUD généré de l'entité Utilisateur : {@code /webresources/utilisateur}.
 *
 * @author Liutwin / Claude
 */
@RestController
@RequestMapping(Api.RACINE + "/utilisateur")
public class UtilisateurController extends AbstractCrudController<Utilisateur> {

    /**
     * @param depot dépôt de l'entité
     */
    public UtilisateurController(UtilisateurRepository depot) {
        super(Utilisateur.class, depot);
    }
}
