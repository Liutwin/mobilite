package fr.ubo.mobilite.entities;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Clé composée de LIGNE_ARRET : (ligne, arrêt, sens).
 *
 * @author Liutwin / Claude
 */
@Embeddable
public class LigneArretPK implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "LIGNE_ID", nullable = false)
    private int ligneId;

    @Column(name = "ARRET_ID", nullable = false)
    private int arretId;

    @Column(name = "SENS", nullable = false)
    private short sens;

    public LigneArretPK() {
    }

    public LigneArretPK(int ligneId, int arretId, short sens) {
        this.ligneId = ligneId;
        this.arretId = arretId;
        this.sens = sens;
    }

    public int getLigneId() {
        return ligneId;
    }

    public void setLigneId(int ligneId) {
        this.ligneId = ligneId;
    }

    public int getArretId() {
        return arretId;
    }

    public void setArretId(int arretId) {
        this.arretId = arretId;
    }

    public short getSens() {
        return sens;
    }

    public void setSens(short sens) {
        this.sens = sens;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof LigneArretPK autre
                && ligneId == autre.ligneId && arretId == autre.arretId && sens == autre.sens;
    }

    @Override
    public int hashCode() {
        return Objects.hash(ligneId, arretId, sens);
    }

    @Override
    public String toString() {
        return "LigneArretPK[ligneId=" + ligneId + ", arretId=" + arretId + ", sens=" + sens + "]";
    }
}
