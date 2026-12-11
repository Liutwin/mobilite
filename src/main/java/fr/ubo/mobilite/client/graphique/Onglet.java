package fr.ubo.mobilite.client.graphique;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Base des onglets : affichage de la requête et du code HTTP, appel du service hors du thread
 * graphique, et petits utilitaires de mise en page communs.
 *
 * @author Liutwin / Claude
 */
abstract class Onglet extends JPanel {

    private static final long serialVersionUID = 1L;

    static final Color VERT = new Color(0x1E7B34);
    static final Color ORANGE = new Color(0xB86E00);
    static final Color ROUGE = new Color(0xB3261E);

    /** Fenêtre principale : service, session et barre d'état. */
    protected final transient ClientMobilite fenetre;

    /** Requête envoyée, affichée au-dessus du résultat. */
    protected final JLabel libelleRequete = new JLabel(" ");
    /** Code HTTP et message d'erreur éventuel. */
    protected final JLabel libelleStatut = new JLabel(" ");

    Onglet(ClientMobilite fenetre) {
        super(new BorderLayout(0, 8));
        this.fenetre = fenetre;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        libelleRequete.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        libelleStatut.setFont(libelleStatut.getFont().deriveFont(Font.BOLD));
    }

    /** Titre de l'onglet. */
    abstract String titre();

    // ------------------------------------------------------------------ appels

    /**
     * Appelle le service en arrière-plan puis, sur le thread graphique, affiche le code HTTP
     * et passe la réponse JSON à {@code siSucces} (2xx) ou affiche le message d'erreur.
     *
     * @param bouton bouton désactivé pendant l'appel (peut être {@code null})
     * @param methode méthode HTTP
     * @param chemin chemin relatif à la racine REST
     * @param corps objet à envoyer en JSON, ou {@code null}
     * @param avecSession vrai pour envoyer les identifiants de l'usager connecté
     * @param siSucces traitement de la réponse JSON en cas de succès
     */
    protected void appeler(JButton bouton, String methode, String chemin, Object corps, boolean avecSession,
                           Consumer<Object> siSucces) {
        appeler(bouton, methode, chemin, corps, avecSession ? fenetre.session().authorization() : null, siSucces);
    }

    /**
     * Variante avec un en-tête Authorization explicite (connexion avec les identifiants saisis).
     *
     * @param bouton bouton désactivé pendant l'appel (peut être {@code null})
     * @param methode méthode HTTP
     * @param chemin chemin relatif à la racine REST
     * @param corps objet à envoyer en JSON, ou {@code null}
     * @param auth valeur de l'en-tête Authorization, ou {@code null}
     * @param siSucces traitement de la réponse JSON en cas de succès
     */
    protected void appeler(JButton bouton, String methode, String chemin, Object corps, String auth,
                           Consumer<Object> siSucces) {
        libelleRequete.setText(methode + " " + URLDecoder.decode(chemin, StandardCharsets.UTF_8));
        statut(Color.DARK_GRAY, "Appel en cours…");
        if (bouton != null) {
            bouton.setEnabled(false);
        }
        new SwingWorker<ServiceMobilite.Reponse, Void>() {
            @Override
            protected ServiceMobilite.Reponse doInBackground() throws IOException, InterruptedException {
                return fenetre.service().appeler(methode, chemin, corps, auth);
            }

            @Override
            protected void done() {
                try {
                    ServiceMobilite.Reponse r = get();
                    if (r.succes()) {
                        statut(VERT, "HTTP " + r.statut());
                        siSucces.accept(r.json());
                    } else {
                        statut(ROUGE, "HTTP " + r.statut() + " – " + r.corps());
                    }
                    fenetre.etat("Réponse reçue.");
                } catch (ExecutionException e) {
                    statut(ROUGE, message(e.getCause()));
                    fenetre.etat("Échec de l'appel.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    if (bouton != null) {
                        bouton.setEnabled(true);
                    }
                }
            }
        }.execute();
    }

    /** Message lisible pour une erreur d'appel. */
    static String message(Throwable cause) {
        return cause instanceof IOException
                ? "Service injoignable : vérifiez que l'application Spring Boot est démarrée et la racine REST."
                : "Erreur : " + cause.getMessage();
    }

    /** Affiche un message dans la zone de statut. */
    protected void statut(Color couleur, String texte) {
        libelleStatut.setForeground(couleur);
        libelleStatut.setText(texte);
    }

    /** Ajoute un complément au statut affiché (ex. « – 4 ligne(s) »). */
    protected void completerStatut(String complement) {
        libelleStatut.setText(libelleStatut.getText() + " – " + complement);
    }

    // ------------------------------------------------------------------ mise en page

    /** Bloc « requête + statut ». */
    protected JComponent zoneStatut() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(libelleRequete, BorderLayout.NORTH);
        p.add(libelleStatut, BorderLayout.SOUTH);
        return p;
    }

    /** Formulaire en ligne : libellé, champ, libellé, champ... puis les composants restants. */
    protected static JPanel ligneFormulaire(Object... libellesEtChamps) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 4, 2, 4);
        c.anchor = GridBagConstraints.WEST;
        int x = 0;
        for (Object o : libellesEtChamps) {
            c.gridx = x++;
            p.add(o instanceof String s ? new JLabel(s) : (Component) o, c);
        }
        c.gridx = x;
        c.weightx = 1;
        p.add(new JLabel(), c);
        return p;
    }

    /** Formulaire vertical : une ligne par couple libellé / champ ; un texte seul ou un bouton occupe toute la ligne. */
    protected static JPanel colonneFormulaire(String titre, Object... libellesEtChamps) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(titre),
                BorderFactory.createEmptyBorder(4, 6, 6, 6)));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.anchor = GridBagConstraints.WEST;
        int y = 0;
        for (int i = 0; i < libellesEtChamps.length; i++) {
            Object o = libellesEtChamps[i];
            c.gridy = y++;
            if (o instanceof String s && i + 1 < libellesEtChamps.length && libellesEtChamps[i + 1] instanceof Component) {
                c.gridx = 0;
                c.gridwidth = 1;
                c.fill = GridBagConstraints.NONE;
                c.weightx = 0;
                p.add(new JLabel(s), c);
                c.gridx = 1;
                c.fill = GridBagConstraints.HORIZONTAL;
                c.weightx = 1;
                p.add((Component) libellesEtChamps[++i], c);
            } else {
                c.gridx = 0;
                c.gridwidth = 2;
                c.fill = GridBagConstraints.NONE;
                c.weightx = 0;
                p.add(o instanceof String s ? new JLabel(s) : (Component) o, c);
            }
        }
        c.gridy = y;
        c.weighty = 1;
        p.add(new JLabel(), c);
        return p;
    }

    /** Modèle de tableau en lecture seule. */
    protected static DefaultTableModel modele(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
    }

    /** Tableau dont les valeurs d'état (NORMAL, RALENTI, VALIDE, OK...) sont colorées. */
    protected static JTable tableau(DefaultTableModel modele) {
        JTable table = new JTable(modele);
        table.setDefaultRenderer(Object.class, new RenduEtat());
        table.setRowHeight(table.getRowHeight() + 4);
        return table;
    }

    /** Couleur d'une valeur d'état, ou {@code null} pour une valeur ordinaire. */
    static Color couleur(String valeur) {
        return switch (valeur) {
            case "NORMAL", "VALIDE", "OK" -> VERT;
            case "RALENTI", "A_VENIR", "NON_VALIDE" -> ORANGE;
            case "INTERROMPU", "EXPIRE", "ÉCHEC" -> ROUGE;
            default -> null;
        };
    }

    /** Rendu des cellules : valeurs d'état en couleur et en gras. */
    static final class RenduEtat extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selection,
                                                       boolean focus, int ligne, int colonne) {
            super.getTableCellRendererComponent(table, valeur, selection, focus, ligne, colonne);
            Color c = couleur(String.valueOf(valeur));
            setFont(getFont().deriveFont(c != null ? Font.BOLD : Font.PLAIN));
            if (!selection) {
                setForeground(c != null ? c : table.getForeground());
            }
            setToolTipText(valeur == null ? null : valeur.toString());
            return this;
        }
    }
}
