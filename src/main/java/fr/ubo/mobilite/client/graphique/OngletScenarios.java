package fr.ubo.mobilite.client.graphique;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Joue les scénarios de {@link Scenarios} contre le service et affiche le verdict de chacun.
 *
 * @author Liutwin / Claude
 */
final class OngletScenarios extends Onglet {

    private static final long serialVersionUID = 1L;

    private final JButton jouer = new JButton("Jouer les " + Scenarios.TOUS.size() + " scénarios");
    private final JLabel bilan = new JLabel(" ");
    private final DefaultTableModel resultats =
            modele("Fonction", "Scénario", "Requête", "Attendu", "Obtenu", "Verdict");

    OngletScenarios(ClientMobilite fenetre) {
        super(fenetre);
        jouer.addActionListener(e -> jouer());
        bilan.setFont(bilan.getFont().deriveFont(java.awt.Font.BOLD));

        JPanel haut = new JPanel(new BorderLayout(0, 6));
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        boutons.add(jouer);
        haut.add(boutons, BorderLayout.NORTH);
        haut.add(new JLabel("Principaux cas de la suite SoapUI : code HTTP attendu et texte attendu dans la "
                + "réponse. Les achats et l'inscription écrivent réellement en base."), BorderLayout.SOUTH);
        JTable table = tableau(resultats);
        int[] largeurs = {80, 200, 330, 190, 330, 60};
        for (int i = 0; i < largeurs.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bilan, BorderLayout.SOUTH);
    }

    @Override
    String titre() {
        return "Scénarios";
    }

    private void jouer() {
        resultats.setRowCount(0);
        bilan.setText(" ");
        jouer.setEnabled(false);
        String email = "client" + System.currentTimeMillis() + "@example.com";

        new SwingWorker<Integer, Object[]>() {
            @Override
            protected Integer doInBackground() throws IOException, InterruptedException {
                int echecs = 0;
                for (Scenarios.Scenario s : Scenarios.TOUS) {
                    Map<String, Object> corps = null;
                    if (s.corps() != null) {
                        corps = new LinkedHashMap<>(s.corps());
                        corps.replaceAll((k, v) -> Scenarios.EMAIL.equals(v) ? email : v);
                    }
                    ServiceMobilite.Reponse r = fenetre.service().appeler(s.methode(), s.chemin(), corps, s.auth());
                    boolean conforme = r.statut() == s.statut()
                            && (s.contient() == null || r.corps().contains(s.contient()));
                    if (!conforme) {
                        echecs++;
                    }
                    String extrait = r.corps().length() > 90 ? r.corps().substring(0, 90) + "…" : r.corps();
                    publish(new Object[] {s.fonction(), s.titre(), s.methode() + " " + s.chemin(),
                        s.statut() + (s.contient() != null ? " + « " + s.contient() + " »" : ""),
                        r.statut() + " " + extrait, conforme ? "OK" : "ÉCHEC"});
                }
                return echecs;
            }

            @Override
            protected void process(List<Object[]> lignes) {
                lignes.forEach(resultats::addRow);
            }

            @Override
            protected void done() {
                try {
                    int echecs = get();
                    int total = Scenarios.TOUS.size();
                    bilan.setForeground(echecs == 0 ? VERT : ROUGE);
                    bilan.setText(echecs == 0
                            ? "Bilan : " + total + " scénarios sur " + total + " réussis."
                            : "Bilan : " + echecs + " scénario(s) en échec sur " + total + ".");
                    fenetre.etat("Scénarios terminés.");
                } catch (ExecutionException e) {
                    bilan.setForeground(ROUGE);
                    bilan.setText(message(e.getCause()));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    jouer.setEnabled(true);
                }
            }
        }.execute();
    }
}
