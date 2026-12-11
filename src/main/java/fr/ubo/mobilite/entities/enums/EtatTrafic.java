package fr.ubo.mobilite.entities.enums;

/**
 * État du trafic d'une ligne (colonne LIGNE.ETAT_TRAFIC).
 * Les noms des constantes sont ceux stockés en base (@Enumerated(EnumType.STRING)).
 *
 * @author Liutwin / Claude
 */
public enum EtatTrafic {
    NORMAL, RALENTI, INTERROMPU
}
