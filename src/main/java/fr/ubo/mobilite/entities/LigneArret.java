package fr.ubo.mobilite.entities;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Desserte d'un arrêt par une ligne dans un sens : rang dans la desserte
 * et temps de parcours depuis le terminus de départ. Table LIGNE_ARRET.
 *
 * @author Liutwin / Claude
 */
@Entity
@Table(name = "LIGNE_ARRET")
public class LigneArret implements Serializable {

    private static final long serialVersionUID = 1L;

    @EmbeddedId
    private LigneArretPK ligneArretPK;

    @Column(name = "ORDRE", nullable = false)
    private int ordre;

    /** Temps de parcours en minutes depuis le terminus de départ du sens. */
    @Column(name = "TEMPS_DEPUIS_ORIGINE", nullable = false)
    private int tempsDepuisOrigine;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ARRET_ID", referencedColumnName = "ID", insertable = false, updatable = false)
    private Arret arret;

    @ManyToOne(optional = false)
    @JoinColumn(name = "LIGNE_ID", referencedColumnName = "ID", insertable = false, updatable = false)
    private Ligne ligne;

    public LigneArret() {
    }

    public LigneArret(LigneArretPK ligneArretPK, int ordre, int tempsDepuisOrigine) {
        this.ligneArretPK = ligneArretPK;
        this.ordre = ordre;
        this.tempsDepuisOrigine = tempsDepuisOrigine;
    }

    public LigneArretPK getLigneArretPK() {
        return ligneArretPK;
    }

    public void setLigneArretPK(LigneArretPK ligneArretPK) {
        this.ligneArretPK = ligneArretPK;
    }

    public int getOrdre() {
        return ordre;
    }

    public void setOrdre(int ordre) {
        this.ordre = ordre;
    }

    public int getTempsDepuisOrigine() {
        return tempsDepuisOrigine;
    }

    public void setTempsDepuisOrigine(int tempsDepuisOrigine) {
        this.tempsDepuisOrigine = tempsDepuisOrigine;
    }

    public Arret getArret() {
        return arret;
    }

    public void setArret(Arret arret) {
        this.arret = arret;
    }

    public Ligne getLigne() {
        return ligne;
    }

    public void setLigne(Ligne ligne) {
        this.ligne = ligne;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof LigneArret autre && ligneArretPK != null && ligneArretPK.equals(autre.ligneArretPK);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(ligneArretPK);
    }

    @Override
    public String toString() {
        return "LigneArret[" + ligneArretPK + "]";
    }
}
