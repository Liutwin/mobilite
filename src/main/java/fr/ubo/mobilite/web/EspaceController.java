package fr.ubo.mobilite.web;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.ubo.mobilite.dto.ProfilDTO;
import fr.ubo.mobilite.dto.SaisieProfilDTO;
import fr.ubo.mobilite.services.EspaceService;

/**
 * espace.1 - Création de compte, authentification et profil.
 * <ul>
 * <li>{@code POST /espace/inscription} : création de compte (sans authentification)</li>
 * <li>{@code GET /espace/profil} : authentification et consultation du profil</li>
 * <li>{@code PUT /espace/profil} : modification du profil</li>
 * </ul>
 * Les routes {@code /espace/profil} exigent {@code Authorization: Basic base64(email:motDePasse)}.
 *
 * @author Liutwin / Claude
 */
@RestController
@RequestMapping(Api.RACINE + "/espace")
public class EspaceController {

    private final EspaceService service;

    /**
     * @param service service espace.1
     */
    public EspaceController(EspaceService service) {
        this.service = service;
    }

    /**
     * @param saisie données du compte
     * @return 201 Created, Location vers le profil, et le profil créé
     */
    @PostMapping(value = "/inscription", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProfilDTO> inscrire(@RequestBody(required = false) SaisieProfilDTO saisie) {
        ProfilDTO profil = service.inscrire(saisie);
        return ResponseEntity.created(Api.emplacement("/espace/profil")).body(profil);
    }

    /**
     * @param authorization en-tête Authorization
     * @return le profil de l'usager authentifié
     */
    @GetMapping(value = "/profil", produces = MediaType.APPLICATION_JSON_VALUE)
    public ProfilDTO consulterProfil(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return service.consulterProfil(authorization);
    }

    /**
     * @param authorization en-tête Authorization
     * @param saisie champs à modifier
     * @return le profil mis à jour
     */
    @PutMapping(value = "/profil", produces = MediaType.APPLICATION_JSON_VALUE)
    public ProfilDTO modifierProfil(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody(required = false) SaisieProfilDTO saisie) {
        return service.modifierProfil(authorization, saisie);
    }
}
