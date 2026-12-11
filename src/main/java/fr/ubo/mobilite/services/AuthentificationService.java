package fr.ubo.mobilite.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.ubo.mobilite.entities.Utilisateur;
import fr.ubo.mobilite.exceptions.NonAuthentifieException;
import fr.ubo.mobilite.metier.IdentifiantsBasic;
import fr.ubo.mobilite.repositories.UtilisateurRepository;

/**
 * espace.1 - Authentification HTTP Basic des usagers.
 * <p>
 * Dans le service Java EE, c'était une classe utilitaire statique recevant l'{@code EntityManager}
 * de la ressource appelante. Ici, c'est un bean Spring injecté dans les autres services :
 * il participe à leur transaction et renvoie donc une entité gérée.
 *
 * @author Liutwin / Claude
 */
@Service
public class AuthentificationService {

    private final UtilisateurRepository utilisateurs;

    /**
     * @param utilisateurs dépôt des usagers
     */
    public AuthentificationService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    /**
     * Vérifie l'en-tête Authorization et renvoie l'usager correspondant.
     *
     * @param authorization valeur de l'en-tête (peut être {@code null})
     * @return l'usager authentifié
     * @throws NonAuthentifieException 401 si l'en-tête est absent, mal formé ou si les identifiants sont faux
     */
    @Transactional(readOnly = true)
    public Utilisateur authentifier(String authorization) {
        IdentifiantsBasic identifiants = IdentifiantsBasic.lire(authorization);
        Utilisateur utilisateur = utilisateurs.findByEmail(identifiants.email()).orElse(null);
        // Même message dans les deux cas : on ne révèle pas si l'email existe.
        if (utilisateur == null || !identifiants.correspondA(utilisateur.getMotDePasse())) {
            throw new NonAuthentifieException("Email ou mot de passe incorrect.");
        }
        return utilisateur;
    }
}
