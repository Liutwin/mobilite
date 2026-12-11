package fr.ubo.mobilite.entities.enums;

/**
 * Calendrier de circulation d'une course (colonne COURSE.TYPE_JOUR).
 * Les noms des constantes sont ceux stockés en base (@Enumerated(EnumType.STRING)).
 *
 * @author Liutwin / Claude
 */
public enum TypeJour {
    SEMAINE, WEEKEND, FERIE
}
