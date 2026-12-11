package fr.ubo.mobilite.client;

import java.util.List;

/**
 * Réponse de trafic.1 : le code HTTP et, selon le cas, les lignes ou le message d'erreur.
 *
 * @param statut code HTTP
 * @param lignes lignes reçues (vide en cas d'erreur)
 * @param messageErreur message du service, ou {@code null} en cas de succès
 * @author Liutwin / Claude
 */
public record ReponseTrafic(int statut, List<LigneTrafic> lignes, String messageErreur) {
}
