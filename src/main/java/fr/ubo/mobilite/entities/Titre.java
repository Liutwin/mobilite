package fr.ubo.mobilite.entities;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/**
 * Titre acheté par un usager (un achat = une ligne). Table TITRE.
 * <p>
 * Dates de validité nulles : ticket unitaire pas encore validé.
 * Migration : {@code java.util.Date} remplacé par {@link LocalDateTime} (heure locale du réseau).
 *
 * @author Liutwin / Claude
 */
@Entity
@Table(name = "TITRE")
public class Titre implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @NotNull
    @Column(name = "DATE_ACHAT", nullable = false)
    private LocalDateTime dateAchat;

    /** Prix réellement payé, en centimes, selon le statut tarifaire au moment de l'achat. */
    @Column(name = "PRIX_PAYE", nullable = false)
    private int prixPaye;

    @Column(name = "DATE_DEBUT_VALIDITE")
    private LocalDateTime dateDebutValidite;

    @Column(name = "DATE_FIN_VALIDITE")
    private LocalDateTime dateFinValidite;

    @ManyToOne(optional = false)
    @JoinColumn(name = "TYPE_TITRE_ID", referencedColumnName = "ID")
    private TypeTitre typeTitreId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "UTILISATEUR_ID", referencedColumnName = "ID")
    private Utilisateur utilisateurId;

    public Titre() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDateTime getDateAchat() {
        return dateAchat;
    }

    public void setDateAchat(LocalDateTime dateAchat) {
        this.dateAchat = dateAchat;
    }

    public int getPrixPaye() {
        return prixPaye;
    }

    public void setPrixPaye(int prixPaye) {
        this.prixPaye = prixPaye;
    }

    public LocalDateTime getDateDebutValidite() {
        return dateDebutValidite;
    }

    public void setDateDebutValidite(LocalDateTime dateDebutValidite) {
        this.dateDebutValidite = dateDebutValidite;
    }

    public LocalDateTime getDateFinValidite() {
        return dateFinValidite;
    }

    public void setDateFinValidite(LocalDateTime dateFinValidite) {
        this.dateFinValidite = dateFinValidite;
    }

    public TypeTitre getTypeTitreId() {
        return typeTitreId;
    }

    public void setTypeTitreId(TypeTitre typeTitreId) {
        this.typeTitreId = typeTitreId;
    }

    public Utilisateur getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(Utilisateur utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Titre autre && id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Titre[id=" + id + "]";
    }
}
