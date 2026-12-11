package fr.ubo.mobilite.dto;

/**
 * Données saisies à l'inscription ou à la modification du profil (espace.1).
 * Le statut tarifaire reste une chaîne pour accepter « reduit » comme « REDUIT ».
 *
 * @author Liutwin / Claude
 */
public class SaisieProfilDTO {

    private String email;
    private String motDePasse;
    private String nom;
    private String prenom;
    private String statutTarifaire;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getStatutTarifaire() {
        return statutTarifaire;
    }

    public void setStatutTarifaire(String statutTarifaire) {
        this.statutTarifaire = statutTarifaire;
    }
}
