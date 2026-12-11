package fr.ubo.mobilite.entities;

import java.io.Serializable;
import java.util.Collection;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import fr.ubo.mobilite.entities.enums.CategorieTitre;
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
 * Type de titre du catalogue (ticket, forfait) et ses deux tarifs, en centimes. Table TYPE_TITRE.
 *
 * @author Liutwin / Claude
 */
@Entity
@Table(name = "TYPE_TITRE")
public class TypeTitre implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "LIBELLE", nullable = false)
    private String libelle;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "CATEGORIE", nullable = false)
    private CategorieTitre categorie;

    @Column(name = "PRIX_PLEIN", nullable = false)
    private int prixPlein;

    @Column(name = "PRIX_REDUIT", nullable = false)
    private int prixReduit;

    @JsonIgnore
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "typeTitreId")
    private Collection<Titre> titreCollection;

    public TypeTitre() {
    }

    public TypeTitre(Integer id, String libelle, CategorieTitre categorie, int prixPlein, int prixReduit) {
        this.id = id;
        this.libelle = libelle;
        this.categorie = categorie;
        this.prixPlein = prixPlein;
        this.prixReduit = prixReduit;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public CategorieTitre getCategorie() {
        return categorie;
    }

    public void setCategorie(CategorieTitre categorie) {
        this.categorie = categorie;
    }

    public int getPrixPlein() {
        return prixPlein;
    }

    public void setPrixPlein(int prixPlein) {
        this.prixPlein = prixPlein;
    }

    public int getPrixReduit() {
        return prixReduit;
    }

    public void setPrixReduit(int prixReduit) {
        this.prixReduit = prixReduit;
    }

    public Collection<Titre> getTitreCollection() {
        return titreCollection;
    }

    public void setTitreCollection(Collection<Titre> titreCollection) {
        this.titreCollection = titreCollection;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof TypeTitre autre && id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "TypeTitre[id=" + id + "]";
    }
}
