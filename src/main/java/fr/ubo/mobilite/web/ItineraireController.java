package fr.ubo.mobilite.web;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.ubo.mobilite.dto.ItineraireDTO;
import fr.ubo.mobilite.services.ItineraireService;

/**
 * itinéraire.2 - Recherche d'itinéraire selon l'heure.
 * <p>
 * {@code GET /itineraire?depart={arretId}&arrivee={arretId}[&date=AAAA-MM-JJ][&heure=HH:mm][&type=depart|arrivee]}
 *
 * @author Liutwin / Claude
 */
@RestController
@RequestMapping(Api.RACINE + "/itineraire")
public class ItineraireController {

    private final ItineraireService service;

    /**
     * @param service service itinéraire.2
     */
    public ItineraireController(ItineraireService service) {
        this.service = service;
    }

    /**
     * @param depart identifiant de l'arrêt de départ
     * @param arrivee identifiant de l'arrêt d'arrivée
     * @param date date du trajet, optionnelle
     * @param heure heure (HH:mm), optionnelle
     * @param type depart ou arrivee, optionnel
     * @return les trajets trouvés, le meilleur en premier
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ItineraireDTO rechercher(@RequestParam(value = "depart", required = false) String depart,
                                    @RequestParam(value = "arrivee", required = false) String arrivee,
                                    @RequestParam(value = "date", required = false) String date,
                                    @RequestParam(value = "heure", required = false) String heure,
                                    @RequestParam(value = "type", required = false) String type) {
        return service.rechercher(depart, arrivee, date, heure, type);
    }
}
