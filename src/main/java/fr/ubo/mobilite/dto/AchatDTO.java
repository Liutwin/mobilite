package fr.ubo.mobilite.dto;

/**
 * Corps de la requête d'achat (titres.2) : {@code {"typeTitreId":6,"dateValidite":"2027-06-15"}}.
 * <p>
 * La date reste une chaîne pour pouvoir renvoyer un message explicite si son format est faux.
 *
 * @author Liutwin / Claude
 */
public class AchatDTO {

    private Integer typeTitreId;
    private String dateValidite;

    public Integer getTypeTitreId() {
        return typeTitreId;
    }

    public void setTypeTitreId(Integer typeTitreId) {
        this.typeTitreId = typeTitreId;
    }

    public String getDateValidite() {
        return dateValidite;
    }

    public void setDateValidite(String dateValidite) {
        this.dateValidite = dateValidite;
    }
}
