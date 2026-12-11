package fr.ubo.mobilite.web;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.ubo.mobilite.dto.GrilleHoraireDTO;
import fr.ubo.mobilite.services.HoraireService;

/**
 * horaire.3 - Grilles horaires.
 * <p>
 * {@code GET /horaire/lignes/{ligneId}[?date=AAAA-MM-JJ | ?typeJour=...][&sens=0|1][&arret={arretId}]}
 *
 * @author Liutwin / Claude
 */
@RestController
@RequestMapping(Api.RACINE + "/horaire")
public class HoraireController {

    private final HoraireService service;

    /**
     * @param service service horaire.3
     */
    public HoraireController(HoraireService service) {
        this.service = service;
    }

    /**
     * Les paramètres de requête sont reçus en chaînes : le service renvoie un 400 explicite
     * plutôt que l'erreur de conversion générique de Spring MVC.
     *
     * @param ligneId identifiant de la ligne
     * @param date date (AAAA-MM-JJ), optionnelle
     * @param typeJour calendrier (SEMAINE, WEEKEND, FERIE), optionnel
     * @param sens 0 ou 1, optionnel
     * @param arret identifiant de l'arrêt, optionnel
     * @return la grille horaire
     */
    @GetMapping(value = "/lignes/{ligneId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public GrilleHoraireDTO consulterGrille(@PathVariable("ligneId") Integer ligneId,
                                            @RequestParam(value = "date", required = false) String date,
                                            @RequestParam(value = "typeJour", required = false) String typeJour,
                                            @RequestParam(value = "sens", required = false) String sens,
                                            @RequestParam(value = "arret", required = false) String arret) {
        return service.consulterGrille(ligneId, date, typeJour, sens, arret);
    }
}
