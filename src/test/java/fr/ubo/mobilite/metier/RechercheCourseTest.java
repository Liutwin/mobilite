package fr.ubo.mobilite.metier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ubo.mobilite.metier.RechercheCourse.Passage;

/**
 * Tests unitaires du choix de la course (itinéraire.2), sur les départs du RER A en semaine.
 *
 * @author Liutwin / Claude
 */
class RechercheCourseTest {

    /** 05:30, 07:00, 07:15, 07:30, 07:45, 08:00, 23:30 */
    private static final List<Integer> DEPARTS = List.of(330, 420, 435, 450, 465, 480, 1410);

    @Test
    @DisplayName("Départ à 07:10 de La Défense vers Gare de Lyon : course de 07:15, arrivée 07:24")
    void departA() {
        Passage p = RechercheCourse.choisir(DEPARTS, 0, 9, 430, false).orElseThrow();
        assertEquals(new Passage(435, 444), p);
    }

    @Test
    @DisplayName("Une course qui passe exactement à l'heure demandée est retenue")
    void departPile() {
        assertEquals(435, RechercheCourse.choisir(DEPARTS, 0, 9, 435, false).orElseThrow().depart());
    }

    @Test
    @DisplayName("Arrivée avant 08:00 : dernière course qui arrive à temps (07:45, arrivée 07:54)")
    void arriveeAvant() {
        Passage p = RechercheCourse.choisir(DEPARTS, 0, 9, 480, true).orElseThrow();
        assertEquals(new Passage(465, 474), p);
    }

    @Test
    @DisplayName("Plus aucun départ après 23:50 ; aucune arrivée avant 05:00")
    void aucuneCourse() {
        assertTrue(RechercheCourse.choisir(DEPARTS, 0, 9, 1430, false).isEmpty());
        assertTrue(RechercheCourse.choisir(DEPARTS, 0, 9, 300, true).isEmpty());
        assertTrue(RechercheCourse.choisir(List.of(), 0, 9, 0, false).isEmpty());
    }

    @Test
    @DisplayName("Un passage après minuit garde des minutes au-delà de 24 h")
    void apresMinuit() {
        Passage p = RechercheCourse.choisir(List.of(1435), 10, 20, 1440, false).orElseThrow();
        assertEquals(1445, p.depart());
        assertEquals("00:05", Calendrier.formater(p.depart()));
    }
}
