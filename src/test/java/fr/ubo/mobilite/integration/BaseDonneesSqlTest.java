package fr.ubo.mobilite.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import fr.ubo.mobilite.entities.Course;
import fr.ubo.mobilite.entities.LigneArret;
import fr.ubo.mobilite.entities.enums.TypeJour;
import fr.ubo.mobilite.repositories.CourseRepository;
import fr.ubo.mobilite.repositories.JourFerieRepository;
import fr.ubo.mobilite.repositories.LigneArretRepository;
import fr.ubo.mobilite.repositories.LigneRepository;
import fr.ubo.mobilite.repositories.UtilisateurRepository;
import fr.ubo.mobilite.support.BaseIntegration;

/**
 * Tests SQL : contenu du jeu de données, contraintes du schéma MobiliteBDD.sql
 * et requêtes des dépôts Spring Data, sur Derby.
 * <p>
 * Le démarrage du contexte valide déjà la correspondance entités / tables
 * ({@code ddl-auto=validate}) : si une colonne manquait, tous les tests échoueraient.
 *
 * @author Liutwin / Claude
 */
@DisplayName("Base de données (SQL)")
class BaseDonneesSqlTest extends BaseIntegration {

    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private LigneArretRepository dessertes;
    @Autowired
    private CourseRepository courses;
    @Autowired
    private LigneRepository lignes;
    @Autowired
    private JourFerieRepository joursFeries;
    @Autowired
    private UtilisateurRepository utilisateurs;

    private int compter(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    @Test
    @DisplayName("Le jeu de données est chargé en entier")
    void jeuDeDonnees() {
        assertEquals(17, compter("arret"));
        assertEquals(4, compter("ligne"));
        assertEquals(48, compter("ligne_arret"));
        assertEquals(264, compter("course"));
        assertEquals(12, compter("jour_ferie"));
        assertEquals(6, compter("type_titre"));
        assertEquals(3, compter("utilisateur"));
        assertEquals(5, compter("titre"));
        assertEquals("Gare de l'Est",
                jdbc.queryForObject("SELECT nom FROM arret WHERE id = 11", String.class));
    }

    @Test
    @DisplayName("Contraintes CHECK : mode, état, statut, catégorie, sens, type de jour")
    void contraintesCheck() {
        assertThrows(DataAccessException.class,
                () -> jdbc.update("INSERT INTO ligne (code, mode) VALUES ('X', 'AVION')"));
        assertThrows(DataAccessException.class,
                () -> jdbc.update("INSERT INTO ligne (code, mode, etat_trafic) VALUES ('X', 'BUS', 'BLOQUE')"));
        assertThrows(DataAccessException.class, () -> jdbc.update(
                "INSERT INTO utilisateur (email, mot_de_passe, statut_tarifaire) VALUES ('x@y.fr', 'h', 'ETUDIANT')"));
        assertThrows(DataAccessException.class, () -> jdbc.update(
                "INSERT INTO type_titre (libelle, categorie, prix_plein, prix_reduit) VALUES ('X', 'ANNEE', 1, 1)"));
        assertThrows(DataAccessException.class, () -> jdbc.update(
                "INSERT INTO ligne_arret (ligne_id, arret_id, sens, ordre, temps_depuis_origine) VALUES (1, 8, 2, 9, 0)"));
        assertThrows(DataAccessException.class, () -> jdbc.update(
                "INSERT INTO course (ligne_id, sens, type_jour, heure_depart) VALUES (1, 0, 'NUIT', '01:00:00')"));
    }

    @Test
    @DisplayName("Valeurs par défaut : trafic NORMAL et statut PLEIN")
    void valeursParDefaut() {
        jdbc.update("INSERT INTO ligne (code, mode) VALUES ('91', 'BUS')");
        assertEquals("NORMAL", jdbc.queryForObject("SELECT etat_trafic FROM ligne WHERE code = '91'", String.class));
        jdbc.update("INSERT INTO utilisateur (email, mot_de_passe) VALUES ('defaut@example.com', 'h')");
        assertEquals("PLEIN", jdbc.queryForObject(
                "SELECT statut_tarifaire FROM utilisateur WHERE email = 'defaut@example.com'", String.class));
    }

    @Test
    @DisplayName("Unicité : email, adresse d'arrêt, date fériée, rang dans la desserte")
    void contraintesUnicite() {
        assertThrows(DataAccessException.class, () -> jdbc.update(
                "INSERT INTO utilisateur (email, mot_de_passe) VALUES ('alice.martin@example.com', 'h')"));
        assertThrows(DataAccessException.class, () -> jdbc.update(
                "INSERT INTO arret (nom, adresse) VALUES ('Doublon', 'Rue Auber, 75009 Paris')"));
        assertThrows(DataAccessException.class,
                () -> jdbc.update("INSERT INTO jour_ferie (date_ferie) VALUES ('2026-12-25')"));
        assertThrows(DataAccessException.class, () -> jdbc.update(
                "INSERT INTO ligne_arret (ligne_id, arret_id, sens, ordre, temps_depuis_origine) VALUES (1, 8, 0, 1, 0)"));
    }

    @Test
    @DisplayName("Clés étrangères : titre, desserte et course refusés vers des lignes inexistantes")
    void clesEtrangeres() {
        assertThrows(DataAccessException.class, () -> jdbc.update(
                "INSERT INTO titre (utilisateur_id, type_titre_id, date_achat, prix_paye)"
                + " VALUES (999, 1, CURRENT_TIMESTAMP, 250)"));
        assertThrows(DataAccessException.class, () -> jdbc.update(
                "INSERT INTO ligne_arret (ligne_id, arret_id, sens, ordre, temps_depuis_origine) VALUES (99, 1, 0, 1, 0)"));
        assertThrows(DataAccessException.class, () -> jdbc.update(
                "INSERT INTO course (ligne_id, sens, type_jour, heure_depart) VALUES (99, 0, 'SEMAINE', '05:00:00')"));
        assertThrows(DataAccessException.class, () -> jdbc.update("DELETE FROM ligne WHERE id = 1"));
    }

    @Test
    @DisplayName("Requêtes des dépôts : desserte ordonnée, grille triée, jours fériés, email")
    void requetesDesDepots() {
        List<LigneArret> rerA = dessertes.desserte(1, (short) 0);
        assertEquals(7, rerA.size());
        assertEquals("La Défense", rerA.get(0).getArret().getNom());
        assertEquals("Vincennes", rerA.get(6).getArret().getNom());

        List<Course> grille = courses.grille(lignes.findById(1).orElseThrow(), (short) 0, TypeJour.FERIE);
        assertEquals(7, grille.size());
        assertEquals(LocalTime.of(6, 30), grille.get(0).getHeureDepart());
        assertEquals(LocalTime.of(23, 0), grille.get(6).getHeureDepart());

        assertEquals(3, dessertes.passagesA(4).stream().map(la -> la.getLigneArretPK().getLigneId())
                .distinct().count()); // Châtelet : RER A, Métro 1, Métro 4

        assertTrue(joursFeries.existsByDateFerie(LocalDate.of(2026, 12, 25)));
        assertFalse(joursFeries.existsByDateFerie(LocalDate.of(2026, 12, 24)));
        assertTrue(utilisateurs.findByEmail("karim.benali@example.com").isPresent());
        assertTrue(utilisateurs.findByEmail("KARIM.BENALI@example.com").isEmpty());
    }
}
