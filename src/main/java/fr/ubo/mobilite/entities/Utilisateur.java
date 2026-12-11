package fr.ubo.mobilite.entities;

import java.io.Serializable;
import java.util.Collection;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import fr.ubo.mobilite.entities.enums.StatutTarifaire;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Usager inscrit (espace.1). Table UTILISATEUR.
 * <p>
 * Le mot de passe est stocké en SHA-256 hexadécimal. Il reste accepté en entrée par le CRUD
 * généré mais n'est plus jamais renvoyé en JSON (le service d'origine l'exposait).
 *
 * @author Liutwin / Claude
 */
@Entity
@Table(name = "UTILISATEUR")
public class Utilisateur implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "EMAIL", nullable = false)
    private String email;

    @NotNull
    @Size(min = 1, max = 255)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "MOT_DE_PASSE", nullable = false)
    private String motDePasse;

    @Size(max = 45)
    @Column(name = "NOM")
    private String nom;

    @Size(max = 45)
    @Column(name = "PRENOM")
    private String prenom;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "STATUT_TARIFAIRE", nullable = false)
    private StatutTarifaire statutTarifaire;

    @JsonIgnore
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "utilisateurId")
    private Collection<Titre> titreCollection;

    public Utilisateur() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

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

    public StatutTarifaire getStatutTarifaire() {
        return statutTarifaire;
    }

    public void setStatutTarifaire(StatutTarifaire statutTarifaire) {
        this.statutTarifaire = statutTarifaire;
    }

    public Collection<Titre> getTitreCollection() {
        return titreCollection;
    }

    public void setTitreCollection(Collection<Titre> titreCollection) {
        this.titreCollection = titreCollection;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Utilisateur autre && id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Utilisateur[id=" + id + "]";
    }
}
