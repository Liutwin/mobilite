package fr.ubo.mobilite.web;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.ubo.mobilite.dto.LigneTraficDTO;
import fr.ubo.mobilite.entities.Ligne;
import fr.ubo.mobilite.repositories.LigneRepository;
import fr.ubo.mobilite.services.TraficService;
import fr.ubo.mobilite.web.crud.AbstractCrudController;

/**
 * Ressource {@code /webresources/ligne} : CRUD généré et trafic.1.
 * <p>
 * {@code GET /ligne/trafic[?mode=...][&code=...][&etat=...]}, en JSON ou en XML selon l'en-tête Accept.
 * Deux méthodes portent le même chemin : celle qui déclare {@code produces = application/xml}
 * est choisie quand le client demande explicitement du XML (client lourd) ; dans tous les autres cas
 * (SoapUI avec {@code Accept: application/json}, en-tête absent), c'est la méthode JSON.
 * C'est l'équivalent du {@code @Produces({XML, JSON})} de JAX-RS.
 *
 * @author Liutwin / Claude
 */
@RestController
@RequestMapping(Api.RACINE + "/ligne")
public class LigneController extends AbstractCrudController<Ligne> {

    private final TraficService trafic;

    /**
     * @param depot dépôt des lignes
     * @param trafic service trafic.1
     */
    public LigneController(LigneRepository depot, TraficService trafic) {
        super(Ligne.class, depot);
        this.trafic = trafic;
    }

    /**
     * trafic.1 en JSON.
     *
     * @param mode mode de transport, optionnel
     * @param code code de la ligne, optionnel
     * @param etat état du trafic, optionnel
     * @return les lignes, triées par mode puis par code
     */
    @GetMapping("/trafic")
    public List<LigneTraficDTO> etatTrafic(@RequestParam(value = "mode", required = false) String mode,
                                           @RequestParam(value = "code", required = false) String code,
                                           @RequestParam(value = "etat", required = false) String etat) {
        return trafic.etatTrafic(mode, code, etat);
    }

    /**
     * trafic.1 en XML : {@code <lignes><ligne>...</ligne></lignes>}.
     *
     * @param mode mode de transport, optionnel
     * @param code code de la ligne, optionnel
     * @param etat état du trafic, optionnel
     * @return le document XML
     */
    @GetMapping(value = "/trafic", produces = MediaType.APPLICATION_XML_VALUE + ";charset=UTF-8")
    public String etatTraficXml(@RequestParam(value = "mode", required = false) String mode,
                                @RequestParam(value = "code", required = false) String code,
                                @RequestParam(value = "etat", required = false) String etat) {
        return XmlTrafic.ecrire(trafic.etatTrafic(mode, code, etat));
    }
}
