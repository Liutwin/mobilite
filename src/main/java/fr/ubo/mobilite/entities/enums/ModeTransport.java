package fr.ubo.mobilite.entities.enums;

/**
 * Mode de transport d'une ligne (colonne LIGNE.MODE).
 * Les noms des constantes sont ceux stockés en base (@Enumerated(EnumType.STRING)).
 *
 * @author Liutwin / Claude
 */
public enum ModeTransport {
    METRO, RER, TRANSILIEN, TRAM, BUS
}
