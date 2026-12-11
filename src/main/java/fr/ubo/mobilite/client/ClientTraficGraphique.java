package fr.ubo.mobilite.client;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Client lourd graphique (Swing) de test de trafic.1, pour la version Spring Boot du service.
 * <p>
 * Deux onglets :
 * <ul>
 * <li><b>Consultation</b> : on choisit les filtres (mode, code, état), on appelle
 * {@code GET /ligne/trafic} et on affiche le code HTTP puis les lignes ou le message d'erreur ;</li>
 * <li><b>Scénarios</b> : on rejoue les six scénarios du client console {@link ClientTrafic}
 * et on affiche le verdict de chacun. Les résultats attendus correspondent au jeu de données
 * MobiliteDonnees.sql.</li>
 * </ul>
 * Les appels passent par {@link TraficClient} (HttpClient du JDK, réponse en XML) et sont faits
 * hors du thread graphique ({@link SwingWorker}) pour que la fenêtre reste réactive.
 * <p>
 * Lancement, l'application Spring Boot étant démarrée :
 * {@code java -cp target/classes fr.ubo.mobilite.client.ClientTraficGraphique [racine REST]}
 * ou, sous Eclipse, Run As &gt; Java Application sur cette classe.
 *
 * @author Liutwin / Claude
 */
public final class ClientTraficGraphique extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String URL_PAR_DEFAUT = "http://localhost:8080/MobiliteServiceREST/webresources";

    private static final Color VERT = new Color(0x1E7B34);
    private static final Color ORANGE = new Color(0xB86E00);
    private static final Color ROUGE = new Color(0xB3261E);

    /** Scénarios rejoués dans l'onglet « Scénarios » (mêmes valeurs que le client console). */
    private static final List<Scenario> SCENARIOS = List.of(
            new Scenario("Toutes les lignes", null, null, null, 200, 4),
            new Scenario("Lignes de métro", "metro", null, null, 200, 2),
            new Scenario("Tram T2 (casse ignorée)", "tram", "t2", null, 200, 1),
            new Scenario("Lignes ralenties", null, null, "ralenti", 200, 1),
            new Scenario("Erreur : mode inconnu", "avion", null, null, 400, 0),
            new Scenario("Erreur : ligne inexistante", "metro", "99", null, 404, 0));

    private final JTextField champUrl = new JTextField(URL_PAR_DEFAUT, 40);
    private final JComboBox<String> choixMode =
            new JComboBox<>(new String[] {"", "metro", "rer", "transilien", "tram", "bus"});
    private final JTextField champCode = new JTextField(6);
    private final JComboBox<String> choixEtat =
            new JComboBox<>(new String[] {"", "normal", "ralenti", "interrompu"});
    private final JButton boutonConsulter = new JButton("Consulter");
    private final JButton boutonScenarios = new JButton("Jouer les 6 scénarios");

    private final JLabel libelleRequete = new JLabel(" ");
    private final JLabel libelleStatut = new JLabel(" ");
    private final DefaultTableModel modeleLignes = modele("Mode", "Ligne", "État du trafic");

    private final DefaultTableModel modeleScenarios =
            modele("Scénario", "Requête", "Attendu", "Obtenu", "Verdict");
    private final JLabel libelleBilan = new JLabel(" ");

    private final JLabel barreEtat = new JLabel("Prêt.");

    /**
     * @param url racine REST du service affichée au démarrage
     */
    public ClientTraficGraphique(String url) {
        super("Client trafic.1 – MobiliteServiceREST (Spring Boot)");
        champUrl.setText(url);
        // Combos éditables : on peut saisir une valeur hors liste (ex. « avion ») pour tester les erreurs
        choixMode.setEditable(true);
        choixEtat.setEditable(true);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Consultation", ongletConsultation());
        onglets.addTab("Scénarios", ongletScenarios());

        barreEtat.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JPanel contenu = new JPanel(new BorderLayout(0, 6));
        contenu.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        contenu.add(panneauService(), BorderLayout.NORTH);
        contenu.add(onglets, BorderLayout.CENTER);
        add(contenu, BorderLayout.CENTER);
        add(barreEtat, BorderLayout.SOUTH);

        boutonConsulter.addActionListener(e -> consulter());
        boutonScenarios.addActionListener(e -> jouerScenarios(onglets));
        getRootPane().setDefaultButton(boutonConsulter);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 480));
        pack();
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------ construction de l'écran

    private JComponent panneauService() {
        JPanel panneau = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panneau.add(new JLabel("Racine REST :"));
        panneau.add(champUrl);
        return panneau;
    }

    private JComponent ongletConsultation() {
        JPanel filtres = new JPanel(new GridBagLayout());
        filtres.setBorder(BorderFactory.createTitledBorder("Filtres (vides = tous)"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 4, 2, 4);
        c.anchor = GridBagConstraints.WEST;
        ajouter(filtres, c, 0, new JLabel("Mode :"), choixMode);
        ajouter(filtres, c, 2, new JLabel("Code ligne :"), champCode);
        ajouter(filtres, c, 4, new JLabel("État :"), choixEtat);
        c.gridx = 6;
        filtres.add(boutonConsulter, c);

        libelleRequete.setFont(libelleRequete.getFont().deriveFont(Font.PLAIN));
        libelleStatut.setFont(libelleStatut.getFont().deriveFont(Font.BOLD));
        JPanel reponse = new JPanel(new BorderLayout(0, 4));
        JPanel entete = new JPanel(new BorderLayout());
        entete.add(libelleRequete, BorderLayout.NORTH);
        entete.add(libelleStatut, BorderLayout.SOUTH);
        reponse.add(entete, BorderLayout.NORTH);
        JTable table = new JTable(modeleLignes);
        table.getColumnModel().getColumn(2).setCellRenderer(new RenduEtat());
        reponse.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel onglet = new JPanel(new BorderLayout(0, 8));
        onglet.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        onglet.add(filtres, BorderLayout.NORTH);
        onglet.add(reponse, BorderLayout.CENTER);
        return onglet;
    }

    private JComponent ongletScenarios() {
        JTable table = new JTable(modeleScenarios);
        int[] largeurs = {170, 230, 110, 300, 60};
        for (int i = 0; i < largeurs.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }
        table.getColumnModel().getColumn(4).setCellRenderer(new RenduVerdict());

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        haut.add(boutonScenarios);
        libelleBilan.setFont(libelleBilan.getFont().deriveFont(Font.BOLD));

        JPanel onglet = new JPanel(new BorderLayout(0, 8));
        onglet.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        onglet.add(haut, BorderLayout.NORTH);
        onglet.add(new JScrollPane(table), BorderLayout.CENTER);
        onglet.add(libelleBilan, BorderLayout.SOUTH);
        return onglet;
    }

    private static void ajouter(JPanel panneau, GridBagConstraints c, int colonne, JComponent libelle,
                                JComponent champ) {
        c.gridx = colonne;
        panneau.add(libelle, c);
        c.gridx = colonne + 1;
        panneau.add(champ, c);
    }

    private static DefaultTableModel modele(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
    }

    // ------------------------------------------------------------------ actions

    /** Appelle trafic.1 avec les filtres saisis et affiche la réponse. */
    private void consulter() {
        String mode = valeur(choixMode.getEditor().getItem());
        String code = valeur(champCode.getText());
        String etat = valeur(choixEtat.getEditor().getItem());
        String url = champUrl.getText().trim();

        libelleRequete.setText("GET /ligne/trafic" + TraficClient.parametres(mode, code, etat));
        libelleStatut.setText(" ");
        modeleLignes.setRowCount(0);
        occupe(true, "Appel du service…");

        new SwingWorker<ReponseTrafic, Void>() {
            @Override
            protected ReponseTrafic doInBackground() throws IOException, InterruptedException {
                try (TraficClient client = new TraficClient(url)) {
                    return client.etatTrafic(mode, code, etat);
                }
            }

            @Override
            protected void done() {
                try {
                    afficher(get());
                    barreEtat.setText("Réponse reçue.");
                } catch (ExecutionException e) {
                    erreurAppel(e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    occupe(false, null);
                }
            }
        }.execute();
    }

    private void afficher(ReponseTrafic reponse) {
        if (reponse.messageErreur() != null) {
            libelleStatut.setForeground(ROUGE);
            libelleStatut.setText("HTTP " + reponse.statut() + " – " + reponse.messageErreur());
            return;
        }
        libelleStatut.setForeground(VERT);
        libelleStatut.setText("HTTP " + reponse.statut() + " – " + reponse.lignes().size() + " ligne(s)");
        for (LigneTrafic ligne : reponse.lignes()) {
            modeleLignes.addRow(new Object[] {ligne.mode(), ligne.code(), ligne.etatTrafic()});
        }
    }

    /** Rejoue les six scénarios et remplit le tableau des verdicts. */
    private void jouerScenarios(JTabbedPane onglets) {
        String url = champUrl.getText().trim();
        modeleScenarios.setRowCount(0);
        libelleBilan.setText(" ");
        onglets.setSelectedIndex(1);
        occupe(true, "Scénarios en cours…");

        new SwingWorker<Integer, Object[]>() {
            @Override
            protected Integer doInBackground() throws IOException, InterruptedException {
                int echecs = 0;
                try (TraficClient client = new TraficClient(url)) {
                    for (Scenario s : SCENARIOS) {
                        ReponseTrafic r = client.etatTrafic(s.mode(), s.code(), s.etat());
                        boolean conforme = r.statut() == s.statutAttendu()
                                && r.lignes().size() == s.nombreAttendu();
                        if (!conforme) {
                            echecs++;
                        }
                        String obtenu = r.messageErreur() != null
                                ? r.statut() + " – " + r.messageErreur()
                                : r.statut() + ", " + r.lignes().size() + " ligne(s)";
                        publish(new Object[] {s.titre(),
                                "GET /ligne/trafic" + TraficClient.parametres(s.mode(), s.code(), s.etat()),
                                s.statutAttendu() + ", " + s.nombreAttendu() + " ligne(s)",
                                obtenu, conforme ? "OK" : "ÉCHEC"});
                    }
                }
                return echecs;
            }

            @Override
            protected void process(List<Object[]> lignes) {
                lignes.forEach(modeleScenarios::addRow);
            }

            @Override
            protected void done() {
                try {
                    int echecs = get();
                    int total = SCENARIOS.size();
                    libelleBilan.setForeground(echecs == 0 ? VERT : ROUGE);
                    libelleBilan.setText(echecs == 0
                            ? "Bilan : " + total + " scénarios sur " + total + " réussis."
                            : "Bilan : " + echecs + " scénario(s) en échec sur " + total + ".");
                    barreEtat.setText("Scénarios terminés.");
                } catch (ExecutionException e) {
                    erreurAppel(e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    occupe(false, null);
                }
            }
        }.execute();
    }

    // ------------------------------------------------------------------ utilitaires

    private void occupe(boolean occupe, String message) {
        boutonConsulter.setEnabled(!occupe);
        boutonScenarios.setEnabled(!occupe);
        if (message != null) {
            barreEtat.setText(message);
        }
    }

    private void erreurAppel(Throwable cause) {
        String texte = cause instanceof IOException
                ? "Service injoignable (" + cause.getClass().getSimpleName() + ") : vérifiez que "
                  + "l'application Spring Boot est démarrée et que la racine REST est correcte."
                : "Erreur : " + cause.getMessage();
        libelleStatut.setForeground(ROUGE);
        libelleStatut.setText(texte);
        libelleBilan.setForeground(ROUGE);
        libelleBilan.setText(texte);
        barreEtat.setText("Échec de l'appel.");
    }

    /** Valeur d'un champ, ou {@code null} si vide (le filtre n'est alors pas envoyé). */
    private static String valeur(Object saisie) {
        if (saisie == null) {
            return null;
        }
        String texte = saisie.toString().trim();
        return texte.isEmpty() ? null : texte;
    }

    /** Colore l'état du trafic : normal en vert, ralenti en orange, interrompu en rouge. */
    private static final class RenduEtat extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selection,
                                                       boolean focus, int ligne, int colonne) {
            super.getTableCellRendererComponent(table, valeur, selection, focus, ligne, colonne);
            String etat = String.valueOf(valeur).toUpperCase();
            setForeground(switch (etat) {
                case "NORMAL" -> VERT;
                case "RALENTI" -> ORANGE;
                case "INTERROMPU" -> ROUGE;
                default -> table.getForeground();
            });
            setFont(getFont().deriveFont(Font.BOLD));
            return this;
        }
    }

    /** Colore le verdict d'un scénario. */
    private static final class RenduVerdict extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selection,
                                                       boolean focus, int ligne, int colonne) {
            super.getTableCellRendererComponent(table, valeur, selection, focus, ligne, colonne);
            setForeground("OK".equals(valeur) ? VERT : ROUGE);
            setFont(getFont().deriveFont(Font.BOLD));
            setHorizontalAlignment(CENTER);
            return this;
        }
    }

    /**
     * Scénario de test de trafic.1.
     *
     * @param titre libellé affiché
     * @param mode filtre mode, ou {@code null}
     * @param code filtre code, ou {@code null}
     * @param etat filtre état, ou {@code null}
     * @param statutAttendu code HTTP attendu
     * @param nombreAttendu nombre de lignes attendu
     */
    private record Scenario(String titre, String mode, String code, String etat,
                            int statutAttendu, int nombreAttendu) {
    }

    /**
     * @param args racine REST du service, optionnelle
     *             (par défaut http://localhost:8080/MobiliteServiceREST/webresources)
     */
    public static void main(String[] args) {
        String url = args.length > 0 ? args[0] : URL_PAR_DEFAUT;
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
                // look and feel par défaut conservé
            }
            new ClientTraficGraphique(url).setVisible(true);
        });
    }
}
