package fr.ubo.mobilite.entities;

import java.io.Serializable;
import java.util.Collection;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Arrêt (station ou point d'arrêt) du réseau. Table ARRET.
 *
 * @author Liutwin / Claude
 */
@Entity
@Table(name = "ARRET")
public class Arret implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "NOM", nullable = false)
    private String nom;

    @Size(max = 255)
    @Column(name = "ADRESSE")
    private String adresse;

    /** Desserte de l'arrêt ; ignorée en JSON (équivalent du @XmlTransient d'origine). */
    @JsonIgnore
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "arret")
    private Collection<LigneArret> ligneArretCollection;

    public Arret() {
    }

    public Arret(Integer id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public Collection<LigneArret> getLigneArretCollection() {
        return ligneArretCollection;
    }

    public void setLigneArretCollection(Collection<LigneArret> ligneArretCollection) {
        this.ligneArretCollection = ligneArretCollection;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Arret autre && id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Arret[id=" + id + "]";
    }
}
