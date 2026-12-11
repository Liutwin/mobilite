package fr.ubo.mobilite.metier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ubo.mobilite.entities.enums.CategorieTitre;
import fr.ubo.mobilite.entities.enums.StatutTarifaire;
import fr.ubo.mobilite.exceptions.RequeteInvalideException;

/**
 * Tests unitaires des règles de vente des titres (titres.2).
 *
 * @author Liutwin / Claude
 */
class RegleValiditeTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 9);

    @Test
    @DisplayName("Le prix dépend du statut tarifaire")
    void prix() {
        assertEquals(9000, RegleValidite.prix(StatutTarifaire.PLEIN, 9000, 4500));
        assertEquals(4500, RegleValidite.prix(StatutTarifaire.REDUIT, 9000, 4500));
    }

    @Test
    @DisplayName("Ticket unitaire : pas de période, et pas de date acceptée")
    void unitaire() {
        assertNull(RegleValidite.periode(CategorieTitre.UNITAIRE, null, AUJOURDHUI));
        RequeteInvalideException e = assertThrows(RequeteInvalideException.class,
                () -> RegleValidite.periode(CategorieTitre.UNITAIRE, LocalDate.of(2027, 6, 15), AUJOURDHUI));
        assertTrue(e.getMessage().contains("ticket unitaire"));
    }

    @Test
    @DisplayName("Forfait jour : le jour choisi, aujourd'hui par défaut")
    void jour() {
        RegleValidite.Periode p = RegleValidite.periode(CategorieTitre.JOUR, null, AUJOURDHUI);
        assertEquals(LocalDateTime.of(2026, 12, 9, 0, 0), p.debut());
        assertEquals(LocalDateTime.of(2026, 12, 9, 23, 59, 59), p.fin());
    }

    @Test
    @DisplayName("Forfait semaine : du lundi au dimanche de la semaine choisie")
    void semaine() {
        RegleValidite.Periode p = RegleValidite.periode(CategorieTitre.SEMAINE, LocalDate.of(2027, 6, 16), AUJOURDHUI);
        assertEquals(LocalDateTime.of(2027, 6, 14, 0, 0), p.debut());
        assertEquals(LocalDateTime.of(2027, 6, 20, 23, 59, 59), p.fin());
        // un lundi est son propre début de semaine
        assertEquals(LocalDateTime.of(2027, 6, 14, 0, 0),
                RegleValidite.periode(CategorieTitre.SEMAINE, LocalDate.of(2027, 6, 14), AUJOURDHUI).debut());
    }

    @Test
    @DisplayName("Forfait mois : du premier au dernier jour, février bissextile compris")
    void mois() {
        RegleValidite.Periode p = RegleValidite.periode(CategorieTitre.MOIS, LocalDate.of(2027, 6, 15), AUJOURDHUI);
        assertEquals(LocalDateTime.of(2027, 6, 1, 0, 0), p.debut());
        assertEquals(LocalDateTime.of(2027, 6, 30, 23, 59, 59), p.fin());
        assertEquals(LocalDateTime.of(2028, 2, 29, 23, 59, 59),
                RegleValidite.periode(CategorieTitre.MOIS, LocalDate.of(2028, 2, 10), AUJOURDHUI).fin());
    }

    @Test
    @DisplayName("Date dans le passé refusée, date du jour acceptée")
    void passe() {
        RequeteInvalideException e = assertThrows(RequeteInvalideException.class,
                () -> RegleValidite.periode(CategorieTitre.JOUR, LocalDate.of(2026, 12, 1), AUJOURDHUI));
        assertTrue(e.getMessage().contains("dans le passé"));
        assertEquals(AUJOURDHUI.atStartOfDay(),
                RegleValidite.periode(CategorieTitre.JOUR, AUJOURDHUI, AUJOURDHUI).debut());
    }

    @Test
    @DisplayName("État : non validé, à venir, valide (bornes incluses), expiré")
    void etats() {
        LocalDateTime debut = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime fin = LocalDateTime.of(2026, 12, 31, 23, 59, 59);
        assertEquals(RegleValidite.NON_VALIDE, RegleValidite.etat(null, null, debut));
        assertEquals(RegleValidite.A_VENIR, RegleValidite.etat(debut, fin, debut.minusSeconds(1)));
        assertEquals(RegleValidite.VALIDE, RegleValidite.etat(debut, fin, debut));
        assertEquals(RegleValidite.VALIDE, RegleValidite.etat(debut, fin, fin));
        assertEquals(RegleValidite.EXPIRE, RegleValidite.etat(debut, fin, fin.plusSeconds(1)));
        assertEquals(RegleValidite.VALIDE, RegleValidite.etat(debut, null, fin.plusYears(1)));
    }
}
