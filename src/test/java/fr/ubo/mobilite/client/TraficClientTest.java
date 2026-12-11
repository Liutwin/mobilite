package fr.ubo.mobilite.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.ubo.mobilite.dto.LigneTraficDTO;
import fr.ubo.mobilite.entities.enums.EtatTrafic;
import fr.ubo.mobilite.entities.enums.ModeTransport;
import fr.ubo.mobilite.web.XmlTrafic;

/**
 * Vérifie que le XML produit par le service (trafic.1) est bien celui que lit le client lourd.
 *
 * @author Liutwin / Claude
 */
class TraficClientTest {

    @Test
    @DisplayName("Aller-retour : XML écrit par le service, relu par le client")
    void allerRetour() {
        String xml = XmlTrafic.ecrire(List.of(
                new LigneTraficDTO(1, "A", ModeTransport.RER, EtatTrafic.RALENTI),
                new LigneTraficDTO(4, "T2", ModeTransport.TRAM, EtatTrafic.INTERROMPU)));
        List<LigneTrafic> lignes = TraficClient.lireLignes(xml);
        assertEquals(List.of(new LigneTrafic("A", "RER", "RALENTI"), new LigneTrafic("T2", "TRAM", "INTERROMPU")),
                lignes);
    }

    @Test
    @DisplayName("Liste vide et XML illisible")
    void casLimites() {
        assertEquals(List.of(), TraficClient.lireLignes(XmlTrafic.ecrire(List.of())));
        assertThrows(IllegalStateException.class, () -> TraficClient.lireLignes("pas du xml"));
    }

    @Test
    @DisplayName("Chaîne de requête construite avec les seuls filtres présents")
    void parametres() {
        assertEquals("", TraficClient.parametres(null, null, null));
        assertEquals("?mode=tram&code=t2", TraficClient.parametres("tram", "t2", null));
        assertEquals("?etat=ralenti", TraficClient.parametres(null, null, "ralenti"));
    }
}
