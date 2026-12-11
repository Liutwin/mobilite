package fr.ubo.mobilite.services;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.ubo.mobilite.dto.GrilleHoraireDTO;
import fr.ubo.mobilite.dto.SensHoraireDTO;
import fr.ubo.mobilite.entities.Course;
import fr.ubo.mobilite.entities.Ligne;
import fr.ubo.mobilite.entities.LigneArret;
import fr.ubo.mobilite.entities.enums.TypeJour;
import fr.ubo.mobilite.exceptions.RequeteInvalideException;
import fr.ubo.mobilite.exceptions.RessourceIntrouvableException;
import fr.ubo.mobilite.metier.Calendrier;
import fr.ubo.mobilite.metier.ParametresRequete;
import fr.ubo.mobilite.repositories.CourseRepository;
import fr.ubo.mobilite.repositories.JourFerieRepository;
import fr.ubo.mobilite.repositories.LigneArretRepository;
import fr.ubo.mobilite.repositories.LigneRepository;

/**
 * horaire.3 - Grilles horaires (premiers et derniers départs) selon le calendrier de circulation.
 * <p>
 * Le calendrier appliqué est déduit de la date : FERIE si la date figure dans JOUR_FERIE,
 * WEEKEND le samedi et le dimanche, SEMAINE sinon. Un jour férié tombant un week-end suit la grille FERIE.
 *
 * @author Liutwin / Claude
 */
@Service
@Transactional(readOnly = true)
public class HoraireService {

    private final LigneRepository lignes;
    private final LigneArretRepository dessertes;
    private final CourseRepository courses;
    private final JourFerieRepository joursFeries;
    private final Clock horloge;

    /**
     * @param lignes dépôt des lignes
     * @param dessertes dépôt des dessertes
     * @param courses dépôt des courses
     * @param joursFeries dépôt des jours fériés
     * @param horloge horloge (date du jour par défaut)
     */
    public HoraireService(LigneRepository lignes, LigneArretRepository dessertes, CourseRepository courses,
                          JourFerieRepository joursFeries, Clock horloge) {
        this.lignes = lignes;
        this.dessertes = dessertes;
        this.courses = courses;
        this.joursFeries = joursFeries;
        this.horloge = horloge;
    }

    /**
     * Calendrier de circulation d'une date (consulte la table des jours fériés).
     *
     * @param jour date
     * @return SEMAINE, WEEKEND ou FERIE
     */
    public TypeJour typeDeJour(LocalDate jour) {
        return Calendrier.typeDeJour(jour, joursFeries.existsByDateFerie(jour));
    }

    /**
     * Grille horaire d'une ligne : premier départ, dernier départ et passages, pour chaque sens.
     *
     * @param ligneId identifiant de la ligne
     * @param date date consultée (AAAA-MM-JJ), aujourd'hui par défaut ; incompatible avec {@code typeJour}
     * @param typeJour calendrier demandé directement (SEMAINE, WEEKEND, FERIE), optionnel
     * @param sens 0 ou 1, optionnel : les deux sens par défaut
     * @param arret identifiant de l'arrêt de calcul des passages, optionnel : terminus de départ par défaut
     * @return la grille horaire
     * @throws RequeteInvalideException 400 si un paramètre est invalide
     * @throws RessourceIntrouvableException 404 si la ligne n'existe pas ou ne dessert pas l'arrêt
     */
    public GrilleHoraireDTO consulterGrille(Integer ligneId, String date, String typeJour, String sens,
                                            String arret) {
        Ligne ligne = lignes.findById(ligneId)
                .orElseThrow(() -> new RessourceIntrouvableException("Ligne " + ligneId + " introuvable."));

        // 1. Lecture des paramètres
        TypeJour typeDemande = ParametresRequete.convertirEnum(TypeJour.class, typeJour, "typeJour");
        LocalDate jour = ParametresRequete.lireDate(date, "Date");
        if (typeDemande != null && jour != null) {
            throw new RequeteInvalideException("Indiquez soit 'date', soit 'typeJour', pas les deux.");
        }
        Short sensDemande = ParametresRequete.lireSens(sens);
        Integer arretId = ParametresRequete.lireEntier(arret, "arret");

        // 2. Calendrier de circulation
        TypeJour typeApplique;
        String dateAffichee = null;
        if (typeDemande != null) {
            typeApplique = typeDemande;
        } else {
            if (jour == null) {
                jour = LocalDate.now(horloge);
            }
            typeApplique = typeDeJour(jour);
            dateAffichee = jour.toString();
        }

        // 3. Une grille par sens
        List<SensHoraireDTO> grilles = new ArrayList<>();
        for (short s = 0; s <= 1; s++) {
            if (sensDemande != null && sensDemande != s) {
                continue;
            }
            List<LigneArret> desserte = dessertes.desserte(ligneId, s);
            if (desserte.isEmpty()) {
                continue; // sens non exploité
            }
            LigneArret pointDePassage = desserte.get(0);
            if (arretId != null) {
                pointDePassage = trouverArret(desserte, arretId);
                if (pointDePassage == null) {
                    continue; // arrêt non desservi dans ce sens
                }
            }
            List<String> passages = new ArrayList<>();
            for (Course course : courses.grille(ligne, s, typeApplique)) {
                passages.add(Calendrier.formater(Calendrier.minutesDepuisMinuit(course.getHeureDepart())
                        + pointDePassage.getTempsDepuisOrigine()));
            }
            grilles.add(SensHoraireDTO.de(s,
                    desserte.get(0).getArret().getNom(),
                    desserte.get(desserte.size() - 1).getArret().getNom(),
                    pointDePassage.getArret().getNom(),
                    passages));
        }
        if (arretId != null && grilles.isEmpty()) {
            throw new RessourceIntrouvableException("L'arrêt " + arretId + " n'est pas desservi par la ligne "
                    + ligne.getCode() + (sensDemande != null ? " dans le sens " + sensDemande : "") + ".");
        }
        return GrilleHoraireDTO.de(ligne, dateAffichee, typeApplique, grilles);
    }

    private static LigneArret trouverArret(List<LigneArret> desserte, int arretId) {
        return desserte.stream()
                .filter(la -> la.getLigneArretPK().getArretId() == arretId)
                .findFirst()
                .orElse(null);
    }
}
