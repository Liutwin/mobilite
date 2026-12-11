package fr.ubo.mobilite.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ubo.mobilite.dto.AchatDTO;
import fr.ubo.mobilite.dto.TitreDTO;
import fr.ubo.mobilite.entities.Titre;
import fr.ubo.mobilite.entities.TypeTitre;
import fr.ubo.mobilite.entities.Utilisateur;
import fr.ubo.mobilite.entities.enums.CategorieTitre;
import fr.ubo.mobilite.entities.enums.StatutTarifaire;
import fr.ubo.mobilite.exceptions.RequeteInvalideException;
import fr.ubo.mobilite.exceptions.RessourceIntrouvableException;
import fr.ubo.mobilite.metier.RegleValidite;
import fr.ubo.mobilite.repositories.TitreRepository;
import fr.ubo.mobilite.repositories.TypeTitreRepository;

/**
 * Tests unitaires de {@link PortefeuilleService}, sans Spring ni base : dépôts simulés par Mockito
 * et horloge fixée au mercredi 9 décembre 2026, 10:00 (Paris).
 *
 * @author Liutwin / Claude
 */
class PortefeuilleServiceTest {

    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    private static final LocalDateTime MAINTENANT = LocalDateTime.of(2026, 12, 9, 10, 0);
    private static final String AUTH = "Basic xxx";

    private AuthentificationService authentification;
    private TypeTitreRepository typesTitre;
    private TitreRepository titres;
    private PortefeuilleService service;
    private Utilisateur karim;

    @BeforeEach
    void preparer() {
        authentification = mock(AuthentificationService.class);
        typesTitre = mock(TypeTitreRepository.class);
        titres = mock(TitreRepository.class);
        service = new PortefeuilleService(authentification, typesTitre, titres,
                Clock.fixed(MAINTENANT.atZone(PARIS).toInstant(), PARIS));

        karim = new Utilisateur();
        karim.setId(2);
        karim.setStatutTarifaire(StatutTarifaire.REDUIT);
        when(authentification.authentifier(AUTH)).thenReturn(karim);
        when(typesTitre.findById(6)).thenReturn(Optional.of(
                new TypeTitre(6, "Forfait Navigo Mois", CategorieTitre.MOIS, 9000, 4500)));
        when(typesTitre.findById(1)).thenReturn(Optional.of(
                new TypeTitre(1, "Ticket Métro-Train-RER", CategorieTitre.UNITAIRE, 250, 125)));
        when(typesTitre.findById(99)).thenReturn(Optional.empty());
        when(titres.saveAndFlush(any(Titre.class))).thenAnswer(appel -> {
            Titre t = appel.getArgument(0);
            t.setId(42);
            return t;
        });
    }

    private static AchatDTO achat(Integer typeTitreId, String date) {
        AchatDTO a = new AchatDTO();
        a.setTypeTitreId(typeTitreId);
        a.setDateValidite(date);
        return a;
    }

    @Test
    @DisplayName("Forfait mois au tarif réduit, période de juin 2027, état A_VENIR")
    void forfaitReduit() {
        TitreDTO t = service.acheter(AUTH, achat(6, "2027-06-15"));
        assertEquals(42, t.id());
        assertEquals(4500, t.prixPaye());
        assertEquals(LocalDateTime.of(2027, 6, 1, 0, 0), t.dateDebutValidite());
        assertEquals(LocalDateTime.of(2027, 6, 30, 23, 59, 59), t.dateFinValidite());
        assertEquals(RegleValidite.A_VENIR, t.etat());
        assertEquals(MAINTENANT, t.dateAchat());
    }

    @Test
    @DisplayName("Ticket unitaire : sans dates, NON_VALIDE")
    void ticketUnitaire() {
        TitreDTO t = service.acheter(AUTH, achat(1, null));
        assertEquals(125, t.prixPaye());
        assertNull(t.dateDebutValidite());
        assertEquals(RegleValidite.NON_VALIDE, t.etat());
    }

    @Test
    @DisplayName("Demande invalide : rien n'est enregistré")
    void rienEnregistre() {
        assertThrows(RequeteInvalideException.class, () -> service.acheter(AUTH, null));
        assertThrows(RequeteInvalideException.class, () -> service.acheter(AUTH, achat(99, null)));
        assertThrows(RequeteInvalideException.class, () -> service.acheter(AUTH, achat(6, "2026-12-01")));
        verify(titres, never()).saveAndFlush(any(Titre.class));
    }

    @Test
    @DisplayName("Le titre d'un autre usager est introuvable")
    void titreDUnAutre() {
        Utilisateur alice = new Utilisateur();
        alice.setId(1);
        Titre titre = new Titre();
        titre.setId(1);
        titre.setUtilisateurId(alice);
        when(titres.findById(1)).thenReturn(Optional.of(titre));
        when(titres.findById(500)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class, () -> service.consulter(AUTH, 1));
        assertThrows(RessourceIntrouvableException.class, () -> service.consulter(AUTH, 500));
    }
}
