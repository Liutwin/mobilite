package fr.ubo.mobilite.entities;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Objects;

import fr.ubo.mobilite.entities.enums.TypeJour;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/**
 * Course : un départ du terminus d'une ligne, dans un sens, pour un calendrier. Table COURSE.
 * <p>
 * Migration : {@code java.util.Date} + {@code @Temporal(TIME)} remplacés par {@link LocalTime}
 * (plus de conversion par {@code Calendar}, plus de dépendance au fuseau de la JVM).
 *
 * @author Liutwin / Claude
 */
@Entity
@Table(name = "COURSE")
public class Course implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @Column(name = "SENS", nullable = false)
    private short sens;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "TYPE_JOUR", nullable = false)
    private TypeJour typeJour;

    @NotNull
    @Column(name = "HEURE_DEPART", nullable = false)
    private LocalTime heureDepart;

    /** Nom conservé du code généré par NetBeans (ligneId) pour ne pas changer le JSON du CRUD. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "LIGNE_ID", referencedColumnName = "ID")
    private Ligne ligneId;

    public Course() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public short getSens() {
        return sens;
    }

    public void setSens(short sens) {
        this.sens = sens;
    }

    public TypeJour getTypeJour() {
        return typeJour;
    }

    public void setTypeJour(TypeJour typeJour) {
        this.typeJour = typeJour;
    }

    public LocalTime getHeureDepart() {
        return heureDepart;
    }

    public void setHeureDepart(LocalTime heureDepart) {
        this.heureDepart = heureDepart;
    }

    public Ligne getLigneId() {
        return ligneId;
    }

    public void setLigneId(Ligne ligneId) {
        this.ligneId = ligneId;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Course autre && id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Course[id=" + id + "]";
    }
}
