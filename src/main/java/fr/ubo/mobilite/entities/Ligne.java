package fr.ubo.mobilite.entities;

import java.io.Serializable;
import java.util.Collection;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import fr.ubo.mobilite.entities.enums.EtatTrafic;
import fr.ubo.mobilite.entities.enums.ModeTransport;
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
 * Ligne du réseau (RER A, Métro 4, Tram T2...) et son état de trafic. Table LIGNE.
 *
 * @author Liutwin / Claude
 */
@Entity
@Table(name = "LIGNE")
public class Ligne implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @NotNull
    @Size(min = 1, max = 10)
    @Column(name = "CODE", nullable = false)
    private String code;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "MODE", nullable = false)
    private ModeTransport mode;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "ETAT_TRAFIC", nullable = false)
    private EtatTrafic etatTrafic;

    @JsonIgnore
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "ligne")
    private Collection<LigneArret> ligneArretCollection;

    @JsonIgnore
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "ligneId")
    private Collection<Course> courseCollection;

    public Ligne() {
    }

    public Ligne(Integer id, String code, ModeTransport mode, EtatTrafic etatTrafic) {
        this.id = id;
        this.code = code;
        this.mode = mode;
        this.etatTrafic = etatTrafic;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public ModeTransport getMode() {
        return mode;
    }

    public void setMode(ModeTransport mode) {
        this.mode = mode;
    }

    public EtatTrafic getEtatTrafic() {
        return etatTrafic;
    }

    public void setEtatTrafic(EtatTrafic etatTrafic) {
        this.etatTrafic = etatTrafic;
    }

    public Collection<LigneArret> getLigneArretCollection() {
        return ligneArretCollection;
    }

    public void setLigneArretCollection(Collection<LigneArret> ligneArretCollection) {
        this.ligneArretCollection = ligneArretCollection;
    }

    public Collection<Course> getCourseCollection() {
        return courseCollection;
    }

    public void setCourseCollection(Collection<Course> courseCollection) {
        this.courseCollection = courseCollection;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Ligne autre && id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Ligne[id=" + id + "]";
    }
}
