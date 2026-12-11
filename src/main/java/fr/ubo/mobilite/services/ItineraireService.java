package fr.ubo.mobilite.services;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.ubo.mobilite.dto.ItineraireDTO;
import fr.ubo.mobilite.dto.TrajetDTO;
import fr.ubo.mobilite.entities.Arret;
import fr.ubo.mobilite.entities.Ligne;
import fr.ubo.mobilite.entities.LigneArret;
import fr.ubo.mobilite.entities.enums.EtatTrafic;
import fr.ubo.mobilite.entities.enums.TypeJour;
import fr.ubo.mobilite.exceptions.RequeteInvalideException;
import fr.ubo.mobilite.exceptions.RessourceIntrouvableException;
import fr.ubo.mobilite.metier.Calendrier;
import fr.ubo.mobilite.metier.ParametresRequete;
import fr.ubo.mobilite.metier.RechercheCourse;
import fr.ubo.mobilite.repositories.ArretRepository;
import fr.ubo.mobilite.repositories.CourseRepository;
import fr.ubo.mobilite.repositories.LigneArretRepository;

/**
 * itinéraire.2 - Recherche d'itinéraire selon l'heure : départ immédiat,
 * départ à une heure donnée ou arrivée souhaitée à une heure précise.
 * <ul>
 * <li>sans {@code heure} : départ immédiat (ou premiers départs de la journée si la date n'est pas aujourd'hui) ;</li>
 * <li>{@code heure} seule ou avec {@code type=depart} : premier départ à partir de cette heure ;</li>
 * <li>{@code heure} avec {@code type=arrivee} : dernier trajet arrivant au plus tard à cette heure.</li>
 * </ul>
 * Hypothèses simplificatrices : trajets directs uniquement, pas de report sur le jour voisin,
 * lignes interrompues écartées, lignes ralenties proposées avec leur état sans recalcul des temps.
 *
 * @author Liutwin / Claude
 */
@Service
@Transactional(readOnly = true)
public class ItineraireService {

    private final ArretRepository arrets;
    private final LigneArretRepository dessertes;
    private final CourseRepository courses;
    private final HoraireService horaires;
    private final Clock horloge;

    /**
     * @param arrets dépôt des arrêts
     * @param dessertes dépôt des dessertes
     * @param courses dépôt des courses
     * @param horaires service horaire (calendrier de circulation)
     * @param horloge horloge (départ immédiat)
     */
    public ItineraireService(ArretRepository arrets, LigneArretRepository dessertes, CourseRepository courses,
                             HoraireService horaires, Clock horloge) {
        this.arrets = arrets;
        this.dessertes = dessertes;
        this.courses = courses;
        this.horaires = horaires;
        this.horloge = horloge;
    }

    /**
     * Recherche les trajets directs entre deux arrêts selon l'heure demandée.
     * Un trajet est proposé par ligne directe, le meilleur en premier :
     * arrivée la plus tôt pour un départ, départ le plus tard pour une arrivée.
     *
     * @param depart identifiant de l'arrêt de départ (obligatoire)
     * @param arrivee identifiant de l'arrêt d'arrivée (obligatoire)
     * @param date date du trajet (AAAA-MM-JJ), aujourd'hui par défaut
     * @param heure heure de départ ou d'arrivée souhaitée (HH:mm), maintenant par défaut
     * @param type {@code depart} (par défaut) ou {@code arrivee}
     * @return les trajets trouvés
     * @throws RequeteInvalideException 400 si un paramètre est absent ou invalide
     * @throws RessourceIntrouvableException 404 si un arrêt est inconnu, sans ligne directe
     *                                       ou sans passage à l'heure demandée
     */
    public ItineraireDTO rechercher(String depart, String arrivee, String date, String heure, String type) {
        // 1. Arrêts
        int departId = ParametresRequete.lireIdentifiantObligatoire(depart, "depart");
        int arriveeId = ParametresRequete.lireIdentifiantObligatoire(arrivee, "arrivee");
        if (departId == arriveeId) {
            throw new RequeteInvalideException("Les arrêts de départ et d'arrivée sont identiques.");
        }
        Arret arretDepart = trouverArret(departId);
        Arret arretArrivee = trouverArret(arriveeId);

        // 2. Type de recherche, date et heure de référence
        boolean rechercheArrivee = ParametresRequete.lireTypeArrivee(type);
        Integer heureDemandee = ParametresRequete.lireHeure(heure);
        LocalDate jour = ParametresRequete.lireDate(date, "Date");
        LocalDate aujourdhui = LocalDate.now(horloge);
        String typeRecherche;
        int reference;
        if (heureDemandee == null) {
            if (rechercheArrivee) {
                throw new RequeteInvalideException(
                        "Une recherche par heure d'arrivée exige le paramètre 'heure' (HH:mm).");
            }
            if (jour == null || jour.equals(aujourdhui)) {
                jour = aujourdhui;
                reference = Calendrier.minutesDepuisMinuit(LocalTime.now(horloge));
                typeRecherche = ItineraireDTO.DEPART_IMMEDIAT;
            } else {
                reference = 0; // autre jour sans heure : premiers départs de la journée
                typeRecherche = ItineraireDTO.DEPART_A;
            }
        } else {
            if (jour == null) {
                jour = aujourdhui;
            }
            reference = heureDemandee;
            typeRecherche = rechercheArrivee ? ItineraireDTO.ARRIVEE_AVANT : ItineraireDTO.DEPART_A;
        }
        TypeJour typeJour = horaires.typeDeJour(jour);

        // 3. Lignes directes : même ligne, même sens, départ avant l'arrivée dans l'ordre de desserte
        boolean ligneDirecte = false;
        List<String> lignesInterrompues = new ArrayList<>();
        List<TrajetDTO> trajets = new ArrayList<>();
        List<LigneArret> passagesArrivee = dessertes.passagesA(arriveeId);
        for (LigneArret a : dessertes.passagesA(departId)) {
            for (LigneArret b : passagesArrivee) {
                if (a.getLigneArretPK().getLigneId() != b.getLigneArretPK().getLigneId()
                        || a.getLigneArretPK().getSens() != b.getLigneArretPK().getSens()
                        || a.getOrdre() >= b.getOrdre()) {
                    continue;
                }
                ligneDirecte = true;
                Ligne ligne = a.getLigne();
                if (ligne.getEtatTrafic() == EtatTrafic.INTERROMPU) {
                    lignesInterrompues.add(ligne.getMode() + " " + ligne.getCode());
                    continue;
                }
                meilleurTrajet(ligne, a, b, typeJour, reference, rechercheArrivee).ifPresent(trajets::add);
            }
        }

        // 4. Cas sans résultat
        if (!ligneDirecte) {
            throw new RessourceIntrouvableException("Aucune ligne directe ne relie " + arretDepart.getNom()
                    + " à " + arretArrivee.getNom() + " (les correspondances ne sont pas prises en charge).");
        }
        if (trajets.isEmpty()) {
            StringBuilder message = new StringBuilder("Aucun trajet trouvé de ")
                    .append(arretDepart.getNom()).append(" à ").append(arretArrivee.getNom());
            if (!lignesInterrompues.isEmpty()) {
                message.append(". Trafic interrompu sur : ").append(String.join(", ", lignesInterrompues));
            } else if (rechercheArrivee) {
                message.append(" : aucune arrivée avant ").append(Calendrier.formater(reference));
            } else {
                message.append(" : plus aucun départ après ").append(Calendrier.formater(reference));
            }
            message.append(" (").append(jour).append(", calendrier ").append(typeJour).append(").");
            throw new RessourceIntrouvableException(message.toString());
        }

        // 5. Le meilleur trajet en premier
        if (rechercheArrivee) {
            trajets.sort(Comparator.comparingInt(TrajetDTO::minutesDepart).reversed()
                    .thenComparingInt(TrajetDTO::minutesArrivee));
        } else {
            trajets.sort(Comparator.comparingInt(TrajetDTO::minutesArrivee)
                    .thenComparing(Comparator.comparingInt(TrajetDTO::minutesDepart).reversed()));
        }
        return new ItineraireDTO(arretDepart.getNom(), arretArrivee.getNom(), jour.toString(), typeJour,
                typeRecherche, Calendrier.formater(reference), trajets, lignesInterrompues);
    }

    /**
     * Cherche, sur une ligne et un sens, la course qui répond le mieux à l'heure demandée.
     */
    private Optional<TrajetDTO> meilleurTrajet(Ligne ligne, LigneArret a, LigneArret b,
                                               TypeJour typeJour, int reference, boolean rechercheArrivee) {
        short sens = a.getLigneArretPK().getSens();
        List<Integer> departs = courses.grille(ligne, sens, typeJour).stream()
                .map(c -> Calendrier.minutesDepuisMinuit(c.getHeureDepart()))
                .toList();
        return RechercheCourse.choisir(departs, a.getTempsDepuisOrigine(), b.getTempsDepuisOrigine(),
                        reference, rechercheArrivee)
                .map(p -> TrajetDTO.de(ligne, sens, terminus(ligne.getId(), sens),
                        p.depart(), p.arrivee(), b.getOrdre() - a.getOrdre()));
    }

    /**
     * Nom du dernier arrêt de la ligne dans un sens.
     */
    private String terminus(int ligneId, short sens) {
        List<LigneArret> desserte = dessertes.desserte(ligneId, sens);
        return desserte.isEmpty() ? null : desserte.get(desserte.size() - 1).getArret().getNom();
    }

    private Arret trouverArret(int id) {
        return arrets.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Arrêt " + id + " introuvable."));
    }
}
