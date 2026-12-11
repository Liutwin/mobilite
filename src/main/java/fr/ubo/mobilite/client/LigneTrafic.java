package fr.ubo.mobilite.client;

/**
 * État du trafic d'une ligne, tel que renvoyé par trafic.1 (vue côté client).
 *
 * @param code code de la ligne
 * @param mode mode de transport
 * @param etatTrafic état du trafic
 * @author Liutwin / Claude
 */
public record LigneTrafic(String code, String mode, String etatTrafic) {
}
