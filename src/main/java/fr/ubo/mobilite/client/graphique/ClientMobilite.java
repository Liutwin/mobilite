package fr.ubo.mobilite.client.graphique;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Client lourd graphique (Swing) de MobiliteServiceREST : un onglet par fonctionnalité
 * (trafic.1, itinéraire.2, horaire.3, espace.1, titres.2) et un onglet de scénarios de test
 * repris de la suite SoapUI.
 * <p>
 * Aucune dépendance hors JDK : les appels passent par {@link ServiceMobilite} (HttpClient)
 * et le JSON est lu par {@link Json}.
 * <p>
 * Lancement, l'application Spring Boot étant démarrée :
 * {@code java -cp target/classes fr.ubo.mobilite.client.graphique.ClientMobilite [racine REST]}
 * ou Run As &gt; Java Application sur cette classe.
 *
 * @author Liutwin / Claude
 */
public final class ClientMobilite extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String URL_PAR_DEFAUT = "http://localhost:8080/MobiliteServiceREST/webresources";

    /**
     * Usager connecté : en-tête Authorization et profil renvoyé par le service.
     */
    static final class Session {
        private String authorization;
        private Map<String, Object> profil;
        private final List<Runnable> ecouteurs = new ArrayList<>();

        String authorization() {
            return authorization;
        }

        Map<String, Object> profil() {
            return profil;
        }

        boolean connecte() {
            return profil != null;
        }

        void ouvrir(String authorization, Map<String, Object> profil) {
            this.authorization = authorization;
            this.profil = profil;
            ecouteurs.forEach(Runnable::run);
        }

        void fermer() {
            ouvrir(null, null);
        }

        void surChangement(Runnable ecouteur) {
            ecouteurs.add(ecouteur);
        }
    }

    private final transient ServiceMobilite service;
    private final transient Session session = new Session();
    private final JLabel barreEtat = new JLabel("Prêt.");
    private final JLabel libelleSession = new JLabel();
    private final JButton boutonDeconnexion = new JButton("Se déconnecter");

    /**
     * @param url racine REST du service
     */
    public ClientMobilite(String url) {
        super("MobiliteServiceREST – client Swing");
        service = new ServiceMobilite(url);

        JTextField champUrl = new JTextField(url, 38);
        champUrl.addActionListener(e -> appliquerRacine(champUrl.getText()));
        champUrl.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                appliquerRacine(champUrl.getText());
            }
        });

        JPanel haut = new JPanel(new BorderLayout());
        JPanel gauche = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        gauche.add(new JLabel("Racine REST :"));
        gauche.add(champUrl);
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        droite.add(libelleSession);
        droite.add(boutonDeconnexion);
        haut.add(gauche, BorderLayout.WEST);
        haut.add(droite, BorderLayout.EAST);
        boutonDeconnexion.addActionListener(e -> session.fermer());
        session.surChangement(this::majSession);

        OngletHoraire horaire = new OngletHoraire(this);
        OngletItineraire itineraire = new OngletItineraire(this);
        Onglet[] onglets = {new OngletTrafic(this), itineraire, horaire, new OngletEspace(this),
            new OngletTitres(this), new OngletScenarios(this)};
        JTabbedPane panneau = new JTabbedPane();
        for (Onglet o : onglets) {
            panneau.addTab(o.titre(), o);
        }
        // Les listes d'arrêts et de lignes sont chargées à l'ouverture de l'onglet concerné
        panneau.addChangeListener(e -> {
            if (panneau.getSelectedComponent() instanceof AvecListes a) {
                a.chargerListes(false);
            }
        });

        barreEtat.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        JPanel contenu = new JPanel(new BorderLayout(0, 6));
        contenu.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        contenu.add(haut, BorderLayout.NORTH);
        contenu.add(panneau, BorderLayout.CENTER);
        add(contenu, BorderLayout.CENTER);
        add(barreEtat, BorderLayout.SOUTH);

        majSession();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 620));
        pack();
        setLocationRelativeTo(null);
    }

    /** Onglet qui a besoin des listes d'arrêts ou de lignes du service. */
    interface AvecListes {
        /** @param forcer recharger même si les listes sont déjà remplies */
        void chargerListes(boolean forcer);
    }

    ServiceMobilite service() {
        return service;
    }

    Session session() {
        return session;
    }

    /** Message de la barre d'état. */
    void etat(String message) {
        barreEtat.setText(message);
    }

    private void appliquerRacine(String url) {
        service.setRacine(url);
        etat("Racine REST : " + url.trim());
    }

    private void majSession() {
        Map<String, Object> p = session.profil();
        boutonDeconnexion.setVisible(p != null);
        libelleSession.setText(p == null ? "Non connecté"
                : "Connecté : " + (Json.texte(p, "prenom") + " " + Json.texte(p, "nom")).trim()
                  + " (" + Json.texte(p, "statutTarifaire") + ")");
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
            new ClientMobilite(url).setVisible(true);
        });
    }
}
