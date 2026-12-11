package fr.ubo.mobilite.web;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.ubo.mobilite.dto.AchatDTO;
import fr.ubo.mobilite.dto.TitreDTO;
import fr.ubo.mobilite.services.PortefeuilleService;

/**
 * titres.2 - Achat d'un titre et consultation du portefeuille.
 * <ul>
 * <li>{@code POST /portefeuille/titres} : achat d'un titre</li>
 * <li>{@code GET /portefeuille/titres/{id}} : consultation d'un titre de son portefeuille</li>
 * </ul>
 *
 * @author Liutwin / Claude
 */
@RestController
@RequestMapping(Api.RACINE + "/portefeuille")
public class PortefeuilleController {

    private final PortefeuilleService service;

    /**
     * @param service service titres.2
     */
    public PortefeuilleController(PortefeuilleService service) {
        this.service = service;
    }

    /**
     * @param authorization en-tête Authorization
     * @param achat type de titre et date de validité
     * @return 201 Created, Location vers le titre, et le titre acheté
     */
    @PostMapping(value = "/titres", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TitreDTO> acheter(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody(required = false) AchatDTO achat) {
        TitreDTO titre = service.acheter(authorization, achat);
        return ResponseEntity.created(Api.emplacement("/portefeuille/titres/" + titre.id())).body(titre);
    }

    /**
     * @param authorization en-tête Authorization
     * @param id identifiant du titre
     * @return le titre et son état de validité
     */
    @GetMapping(value = "/titres/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public TitreDTO consulter(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable("id") Integer id) {
        return service.consulter(authorization, id);
    }
}
