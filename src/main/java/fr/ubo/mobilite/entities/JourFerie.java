package fr.ubo.mobilite.entities;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/**
 * Jour férié : la grille horaire FERIE s'y applique. Table JOUR_FERIE.
 *
 * @author Liutwin / Claude
 */
@Entity
@Table(name = "JOUR_FERIE")
public class JourFerie implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @NotNull
    @Column(name = "DATE_FERIE", nullable = false)
    private LocalDate dateFerie;

    public JourFerie() {
    }

    public JourFerie(LocalDate dateFerie) {
        this.dateFerie = dateFerie;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDate getDateFerie() {
        return dateFerie;
    }

    public void setDateFerie(LocalDate dateFerie) {
        this.dateFerie = dateFerie;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof JourFerie autre && id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "JourFerie[id=" + id + "]";
    }
}
