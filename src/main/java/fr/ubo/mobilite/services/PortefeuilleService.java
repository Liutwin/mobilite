package fr.ubo.mobilite.services;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.ubo.mobilite.dto.AchatDTO;
import fr.ubo.mobilite.dto.TitreDTO;
import fr.ubo.mobilite.entities.Titre;
import fr.ubo.mobilite.entities.TypeTitre;
import fr.ubo.mobilite.entities.Utilisateur;
import fr.ubo.mobilite.exceptions.RequeteInvalideException;
import fr.ubo.mobilite.exceptions.RessourceIntrouvableException;
import fr.ubo.mobilite.metier.ParametresRequete;
import fr.ubo.mobilite.metier.RegleValidite;
import fr.ubo.mobilite.repositories.TitreRepository;
import fr.ubo.mobilite.repositories.TypeTitreRepository;

/**
 * titres.2 - Achat sécurisé d'un titre et rattachement au portefeuille de l'usager.
 * <p>
 * Ce qui rend l'achat « sécurisé » :
 * <ul>
 * <li>l'usager doit être authentifié ; le titre est rattaché à l'usager authentifié,
 * jamais à un identifiant envoyé par le client ;</li>
 * <li>le prix est calculé par le serveur (catalogue et statut tarifaire) ;</li>
 * <li>l'achat est transactionnel ({@code @Transactional} remplace la transaction EJB) :
 * en cas d'erreur, rien n'est enregistré.</li>
 * </ul>
 * Le paiement lui-même n'est pas simulé (hors périmètre du projet).
 *
 * @author Liutwin / Claude
 */
@Service
public class PortefeuilleService {

    private final AuthentificationService authentification;
    private final TypeTitreRepository typesTitre;
    private final TitreRepository titres;
    private final Clock horloge;

    /**
     * @param authentification service d'authentification
     * @param typesTitre catalogue
     * @param titres titres achetés
     * @param horloge horloge (date du jour, instant d'achat)
     */
    public PortefeuilleService(AuthentificationService authentification, TypeTitreRepository typesTitre,
                               TitreRepository titres, Clock horloge) {
        this.authentification = authentification;
        this.typesTitre = typesTitre;
        this.titres = titres;
        this.horloge = horloge;
    }

    /**
     * Achète un titre et le rattache au portefeuille de l'usager authentifié.
     *
     * @param authorization en-tête Authorization
     * @param achat type de titre et, pour un forfait, date de validité (AAAA-MM-JJ, aujourd'hui par défaut)
     * @return le titre acheté
     * @throws RequeteInvalideException 400 si la demande est incomplète ou invalide
     */
    @Transactional
    public TitreDTO acheter(String authorization, AchatDTO achat) {
        Utilisateur utilisateur = authentification.authentifier(authorization);
        if (achat == null || achat.getTypeTitreId() == null) {
            throw new RequeteInvalideException("Le champ 'typeTitreId' est obligatoire.");
        }
        TypeTitre type = typesTitre.findById(achat.getTypeTitreId())
                .orElseThrow(() -> new RequeteInvalideException(
                        "Type de titre inconnu : " + achat.getTypeTitreId() + "."));
        LocalDate dateChoisie = ParametresRequete.lireDate(achat.getDateValidite(), "Date de validité");
        LocalDateTime maintenant = LocalDateTime.now(horloge);

        RegleValidite.Periode periode = RegleValidite.periode(type.getCategorie(), dateChoisie,
                maintenant.toLocalDate());
        Titre titre = new Titre();
        titre.setUtilisateurId(utilisateur);
        titre.setTypeTitreId(type);
        titre.setDateAchat(maintenant.withNano(0));
        titre.setPrixPaye(RegleValidite.prix(utilisateur.getStatutTarifaire(),
                type.getPrixPlein(), type.getPrixReduit()));
        if (periode != null) {
            titre.setDateDebutValidite(periode.debut());
            titre.setDateFinValidite(periode.fin());
        }
        return TitreDTO.de(titres.saveAndFlush(titre), maintenant); // flush : id généré par Derby
    }

    /**
     * Renvoie un titre du portefeuille de l'usager authentifié.
     *
     * @param authorization en-tête Authorization
     * @param id identifiant du titre
     * @return le titre et son état de validité
     * @throws RessourceIntrouvableException 404 si le titre n'existe pas ou appartient à un autre usager
     */
    @Transactional(readOnly = true)
    public TitreDTO consulter(String authorization, Integer id) {
        Utilisateur utilisateur = authentification.authentifier(authorization);
        Titre titre = titres.findById(id).orElse(null);
        // 404 aussi pour le titre d'un autre usager : on ne révèle pas qu'il existe
        if (titre == null || !titre.getUtilisateurId().getId().equals(utilisateur.getId())) {
            throw new RessourceIntrouvableException("Titre " + id + " introuvable dans votre portefeuille.");
        }
        return TitreDTO.de(titre, LocalDateTime.now(horloge));
    }
}
