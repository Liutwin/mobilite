package fr.ubo.mobilite.metier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ubo.mobilite.entities.enums.ModeTransport;
import fr.ubo.mobilite.entities.enums.StatutTarifaire;
import fr.ubo.mobilite.exceptions.RequeteInvalideException;

/**
 * Tests unitaires de la lecture des paramètres et des messages d'erreur 400.
 *
 * @author Liutwin / Claude
 */
class ParametresRequeteTest {

    @Test
    @DisplayName("Enum : insensible à la casse et aux espaces, absente = pas de filtre")
    void enumLue() {
        assertEquals(ModeTransport.METRO, ParametresRequete.convertirEnum(ModeTransport.class, " metro ", "mode"));
        assertEquals(StatutTarifaire.REDUIT, ParametresRequete.convertirEnum(StatutTarifaire.class, "Reduit", "s"));
        assertNull(ParametresRequete.convertirEnum(ModeTransport.class, null, "mode"));
        assertNull(ParametresRequete.convertirEnum(ModeTransport.class, "  ", "mode"));
    }

    @Test
    @DisplayName("Enum inconnue : 400 avec la liste des valeurs acceptées")
    void enumInconnue() {
        RequeteInvalideException e = assertThrows(RequeteInvalideException.class,
                () -> ParametresRequete.convertirEnum(StatutTarifaire.class, "etudiant", "statutTarifaire"));
        assertEquals(400, e.getStatutHttp());
        assertTrue(e.getMessage().contains("Valeur invalide pour 'statutTarifaire'"));
        assertTrue(e.getMessage().contains("PLEIN, REDUIT"));
    }

    @Test
    @DisplayName("Date AAAA-MM-JJ : valide, absente ou invalide")
    void dates() {
        assertEquals(LocalDate.of(2026, 12, 8), ParametresRequete.lireDate("2026-12-08", "Date"));
        assertNull(ParametresRequete.lireDate("", "Date"));
        RequeteInvalideException e = assertThrows(RequeteInvalideException.class,
                () -> ParametresRequete.lireDate("2026-13-01", "Date"));
        assertTrue(e.getMessage().contains("AAAA-MM-JJ"));
        assertTrue(assertThrows(RequeteInvalideException.class,
                () -> ParametresRequete.lireDate("15/06/2027", "Date de validité")).getMessage()
                .startsWith("Date de validité invalide"));
    }

    @Test
    @DisplayName("Heure HH:mm convertie en minutes, 25:00 refusée")
    void heures() {
        assertEquals(7 * 60 + 10, ParametresRequete.lireHeure("07:10"));
        assertNull(ParametresRequete.lireHeure(null));
        assertTrue(assertThrows(RequeteInvalideException.class, () -> ParametresRequete.lireHeure("25:00"))
                .getMessage().contains("HH:mm"));
    }

    @Test
    @DisplayName("Sens : 0 ou 1 seulement")
    void sens() {
        assertEquals((short) 0, ParametresRequete.lireSens("0"));
        assertEquals((short) 1, ParametresRequete.lireSens(" 1 "));
        assertNull(ParametresRequete.lireSens(null));
        assertTrue(assertThrows(RequeteInvalideException.class, () -> ParametresRequete.lireSens("2"))
                .getMessage().contains("'sens'"));
    }

    @Test
    @DisplayName("Identifiants numériques, obligatoires ou non")
    void identifiants() {
        assertEquals(4, ParametresRequete.lireEntier("4", "arret"));
        assertNull(ParametresRequete.lireEntier(null, "arret"));
        assertTrue(assertThrows(RequeteInvalideException.class, () -> ParametresRequete.lireEntier("abc", "arret"))
                .getMessage().contains("'arret'"));
        assertEquals(5, ParametresRequete.lireIdentifiantObligatoire("5", "depart"));
        assertTrue(assertThrows(RequeteInvalideException.class,
                () -> ParametresRequete.lireIdentifiantObligatoire(null, "depart")).getMessage().contains("'depart'"));
    }

    @Test
    @DisplayName("Type de recherche d'itinéraire : depart par défaut, arrivee, sinon 400")
    void typeRecherche() {
        assertFalse(ParametresRequete.lireTypeArrivee(null));
        assertFalse(ParametresRequete.lireTypeArrivee("DEPART"));
        assertTrue(ParametresRequete.lireTypeArrivee("arrivee"));
        assertTrue(assertThrows(RequeteInvalideException.class, () -> ParametresRequete.lireTypeArrivee("xyz"))
                .getMessage().contains("'type'"));
    }
}
