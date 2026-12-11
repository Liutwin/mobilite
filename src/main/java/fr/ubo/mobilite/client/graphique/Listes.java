package fr.ubo.mobilite.client.graphique;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.JComboBox;
import javax.swing.SwingWorker;

/**
 * Chargement des listes d'arrêts ({@code GET /arret}) et de lignes ({@code GET /ligne/trafic})
 * pour les listes déroulantes.
 *
 * @author Liutwin / Claude
 */
final class Listes {

    private Listes() {
    }

    /** Charge les arrêts, triés par identifiant, puis appelle {@code suite} sur le thread graphique. */
    static void arrets(Onglet onglet, ClientMobilite fenetre, Consumer<List<Choix>> suite) {
        charger(onglet, fenetre, "/arret", a -> new Choix(Json.texte(a, "id"),
                Json.texte(a, "id") + " – " + Json.texte(a, "nom")), suite);
    }

    /** Charge les lignes, triées par identifiant, puis appelle {@code suite} sur le thread graphique. */
    static void lignes(Onglet onglet, ClientMobilite fenetre, Consumer<List<Choix>> suite) {
        charger(onglet, fenetre, "/ligne/trafic", l -> new Choix(Json.texte(l, "id"),
                Json.texte(l, "mode") + " " + Json.texte(l, "code") + " (id " + Json.texte(l, "id") + ")"), suite);
    }

    private static void charger(Onglet onglet, ClientMobilite fenetre, String chemin,
                                java.util.function.Function<Map<String, Object>, Choix> conversion,
                                Consumer<List<Choix>> suite) {
        new SwingWorker<List<Choix>, Void>() {
            @Override
            protected List<Choix> doInBackground() throws IOException, InterruptedException {
                ServiceMobilite.Reponse r = fenetre.service().appeler("GET", chemin, null, null);
                List<Choix> choix = new ArrayList<>();
                if (r.succes()) {
                    for (Object o : Json.tableau(r.json())) {
                        choix.add(conversion.apply(Json.objet(o)));
                    }
                }
                choix.sort(Comparator.comparingInt(c -> Integer.parseInt(c.valeur())));
                return choix;
            }

            @Override
            protected void done() {
                try {
                    suite.accept(get());
                } catch (ExecutionException e) {
                    onglet.statut(Onglet.ROUGE, Onglet.message(e.getCause()));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    /** Remplit une liste déroulante et sélectionne la valeur donnée si elle existe. */
    static void remplir(JComboBox<Choix> liste, List<Choix> choix, String selection) {
        Object avant = liste.getSelectedItem();
        liste.removeAllItems();
        choix.forEach(liste::addItem);
        String voulue = avant instanceof Choix c ? c.valeur() : selection;
        for (Choix c : choix) {
            if (c.valeur().equals(voulue)) {
                liste.setSelectedItem(c);
            }
        }
    }

    /** Valeur du choix sélectionné, ou {@code null}. */
    static String valeur(JComboBox<Choix> liste) {
        return liste.getSelectedItem() instanceof Choix c ? c.valeur() : null;
    }
}
