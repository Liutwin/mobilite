package fr.ubo.mobilite.services;

import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.ubo.mobilite.dto.ProfilDTO;
import fr.ubo.mobilite.dto.SaisieProfilDTO;
import fr.ubo.mobilite.entities.Utilisateur;
import fr.ubo.mobilite.entities.enums.StatutTarifaire;
import fr.ubo.mobilite.exceptions.ConflitException;
import fr.ubo.mobilite.exceptions.RequeteInvalideException;
import fr.ubo.mobilite.metier.IdentifiantsBasic;
import fr.ubo.mobilite.metier.ParametresRequete;
import fr.ubo.mobilite.repositories.UtilisateurRepository;

/**
 * espace.1 - Création de compte, authentification et gestion du profil utilisateur.
 *
 * @author Liutwin / Claude
 */
@Service
public class EspaceService {

    private static final Pattern FORMAT_EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int LONGUEUR_MAX_EMAIL = 100;
    private static final int LONGUEUR_MIN_MOT_DE_PASSE = 8;
    private static final int LONGUEUR_MAX_NOM = 45;

    private final UtilisateurRepository utilisateurs;
    private final AuthentificationService authentification;

    /**
     * @param utilisateurs dépôt des usagers
     * @param authentification service d'authentification
     */
    public EspaceService(UtilisateurRepository utilisateurs, AuthentificationService authentification) {
        this.utilisateurs = utilisateurs;
        this.authentification = authentification;
    }

    /**
     * Crée un compte. Champs obligatoires : email, motDePasse (8 caractères minimum).
     * Champs optionnels : nom, prenom, statutTarifaire (PLEIN par défaut, ou REDUIT).
     *
     * @param saisie données du compte, éventuellement {@code null}
     * @return le profil créé
     * @throws RequeteInvalideException 400 si une donnée est absente ou invalide
     * @throws ConflitException 409 si l'email est déjà utilisé
     */
    @Transactional
    public ProfilDTO inscrire(SaisieProfilDTO saisie) {
        if (saisie == null) {
            throw new RequeteInvalideException("Corps de requête manquant.");
        }
        String email = IdentifiantsBasic.normaliserEmail(saisie.getEmail());
        verifierEmail(email);
        verifierMotDePasse(saisie.getMotDePasse());
        String nom = nettoyer(saisie.getNom(), "nom");
        String prenom = nettoyer(saisie.getPrenom(), "prenom");
        StatutTarifaire statut = ParametresRequete.convertirEnum(
                StatutTarifaire.class, saisie.getStatutTarifaire(), "statutTarifaire");

        if (utilisateurs.findByEmail(email).isPresent()) {
            throw new ConflitException("Un compte existe déjà avec l'email " + email + ".");
        }
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(IdentifiantsBasic.hacher(saisie.getMotDePasse()));
        utilisateur.setNom(nom);
        utilisateur.setPrenom(prenom);
        utilisateur.setStatutTarifaire(statut != null ? statut : StatutTarifaire.PLEIN);
        return ProfilDTO.de(utilisateurs.saveAndFlush(utilisateur)); // flush : id généré par Derby
    }

    /**
     * Authentifie l'usager et renvoie son profil (sert aussi de « connexion »).
     *
     * @param authorization en-tête Authorization
     * @return le profil
     */
    @Transactional(readOnly = true)
    public ProfilDTO consulterProfil(String authorization) {
        return ProfilDTO.de(authentification.authentifier(authorization));
    }

    /**
     * Modifie le profil de l'usager authentifié. Seuls les champs présents sont modifiés ;
     * un nom ou un prénom vide est effacé. L'email ne peut pas être modifié.
     *
     * @param authorization en-tête Authorization
     * @param saisie champs à modifier
     * @return le profil mis à jour
     * @throws RequeteInvalideException 400 si une donnée est invalide
     */
    @Transactional
    public ProfilDTO modifierProfil(String authorization, SaisieProfilDTO saisie) {
        Utilisateur utilisateur = authentification.authentifier(authorization);
        if (saisie == null) {
            throw new RequeteInvalideException("Corps de requête manquant.");
        }
        if (saisie.getEmail() != null
                && !IdentifiantsBasic.normaliserEmail(saisie.getEmail()).equals(utilisateur.getEmail())) {
            throw new RequeteInvalideException("L'email ne peut pas être modifié.");
        }
        // Validation complète avant toute modification
        String nom = nettoyer(saisie.getNom(), "nom");
        String prenom = nettoyer(saisie.getPrenom(), "prenom");
        StatutTarifaire statut = ParametresRequete.convertirEnum(
                StatutTarifaire.class, saisie.getStatutTarifaire(), "statutTarifaire");
        if (saisie.getMotDePasse() != null) {
            verifierMotDePasse(saisie.getMotDePasse());
        }
        // Entité gérée : les modifications sont écrites en base à la fin de la transaction
        if (saisie.getNom() != null) {
            utilisateur.setNom(nom);
        }
        if (saisie.getPrenom() != null) {
            utilisateur.setPrenom(prenom);
        }
        if (statut != null) {
            utilisateur.setStatutTarifaire(statut);
        }
        if (saisie.getMotDePasse() != null) {
            utilisateur.setMotDePasse(IdentifiantsBasic.hacher(saisie.getMotDePasse()));
        }
        return ProfilDTO.de(utilisateur);
    }

    // ----- Validation des saisies -----

    private static void verifierEmail(String email) {
        if (email == null || email.isEmpty()) {
            throw new RequeteInvalideException("L'email est obligatoire.");
        }
        if (email.length() > LONGUEUR_MAX_EMAIL || !FORMAT_EMAIL.matcher(email).matches()) {
            throw new RequeteInvalideException("Email invalide : " + email + ".");
        }
    }

    private static void verifierMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < LONGUEUR_MIN_MOT_DE_PASSE) {
            throw new RequeteInvalideException("Le mot de passe doit contenir au moins "
                    + LONGUEUR_MIN_MOT_DE_PASSE + " caractères.");
        }
    }

    /**
     * Retire les espaces autour d'un nom ou d'un prénom et vérifie sa longueur.
     *
     * @return la valeur nettoyée, ou {@code null} si elle est absente ou vide
     */
    private static String nettoyer(String valeur, String nomChamp) {
        if (ParametresRequete.estVide(valeur)) {
            return null;
        }
        String nettoyee = valeur.trim();
        if (nettoyee.length() > LONGUEUR_MAX_NOM) {
            throw new RequeteInvalideException("Le champ '" + nomChamp + "' dépasse "
                    + LONGUEUR_MAX_NOM + " caractères.");
        }
        return nettoyee;
    }
}
