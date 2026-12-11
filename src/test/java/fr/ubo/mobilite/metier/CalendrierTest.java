package fr.ubo.mobilite.metier;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ubo.mobilite.entities.enums.TypeJour;

/**
 * Tests unitaires des règles de calendrier (horaire.3, itinéraire.2).
 *
 * @author Liutwin / Claude
 */
class CalendrierTest {

    @Test
    @DisplayName("Un mardi ordinaire suit la grille SEMAINE")
    void mardiSemaine() {
        assertEquals(TypeJour.SEMAINE, Calendrier.typeDeJour(LocalDate.of(2026, 12, 8), false));
    }

    @Test
    @DisplayName("Le samedi et le dimanche suivent la grille WEEKEND")
    void weekEnd() {
        assertEquals(TypeJour.WEEKEND, Calendrier.typeDeJour(LocalDate.of(2026, 12, 12), false));
        assertEquals(TypeJour.WEEKEND, Calendrier.typeDeJour(LocalDate.of(2026, 12, 13), false));
    }

    @Test
    @DisplayName("Un jour férié l'emporte, même un samedi")
    void ferieAvantWeekEnd() {
        assertEquals(TypeJour.FERIE, Calendrier.typeDeJour(LocalDate.of(2026, 12, 25), true));
        assertEquals(TypeJour.FERIE, Calendrier.typeDeJour(LocalDate.of(2027, 5, 8), true)); // samedi
    }

    @Test
    @DisplayName("Formatage HH:mm, modulo 24 h pour les passages après minuit")
    void formatage() {
        assertEquals("00:00", Calendrier.formater(0));
        assertEquals("07:15", Calendrier.formater(7 * 60 + 15));
        assertEquals("23:59", Calendrier.formater(24 * 60 - 1));
        assertEquals("00:05", Calendrier.formater(24 * 60 + 5));
    }

    @Test
    @DisplayName("Conversion d'une heure en minutes depuis minuit")
    void minutes() {
        assertEquals(0, Calendrier.minutesDepuisMinuit(LocalTime.MIDNIGHT));
        assertEquals(23 * 60 + 45, Calendrier.minutesDepuisMinuit(LocalTime.of(23, 45, 30)));
    }
}
