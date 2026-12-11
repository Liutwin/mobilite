package fr.ubo.mobilite.client.graphique;

/**
 * Élément d'une liste déroulante : la valeur envoyée au service et le libellé affiché.
 *
 * @param valeur valeur envoyée (identifiant, code...), vide pour « aucun »
 * @param libelle texte affiché
 * @author Liutwin / Claude
 */
record Choix(String valeur, String libelle) {

    @Override
    public String toString() {
        return libelle;
    }
}
