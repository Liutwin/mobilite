package fr.ubo.mobilite.client.graphique;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * espace.1 : connexion (authentification Basic), consultation et modification du profil,
 * création de compte ({@code /espace/profil}, {@code /espace/inscription}).
 *
 * @author Liutwin / Claude
 */
final class OngletEspace extends Onglet {

    private static final long serialVersionUID = 1L;

    private static final Choix[] STATUTS = {new Choix("PLEIN", "Plein tarif"), new Choix("REDUIT", "Tarif réduit")};

    private final JTextField cxEmail = new JTextField("alice.martin@example.com", 18);
    private final JPasswordField cxMotDePasse = new JPasswordField(18);
    private final JButton connecter = new JButton("Se connecter");

    private final JLabel pfInfo = new JLabel("Connectez-vous pour voir votre profil.");
    private final JTextField pfNom = new JTextField(16);
    private final JTextField pfPrenom = new JTextField(16);
    private final JComboBox<Choix> pfStatut = new JComboBox<>(STATUTS);
    private final JPasswordField pfMotDePasse = new JPasswordField(16);
    private final JButton enregistrer = new JButton("Enregistrer");

    private final JTextField inEmail = new JTextField(16);
    private final JPasswordField inMotDePasse = new JPasswordField(16);
    private final JTextField inNom = new JTextField(16);
    private final JTextField inPrenom = new JTextField(16);
    private final JComboBox<Choix> inStatut = new JComboBox<>(STATUTS);
    private final JButton inscrire = new JButton("Créer le compte");

    OngletEspace(ClientMobilite fenetre) {
        super(fenetre);
        connecter.addActionListener(e -> connecter());
        cxMotDePasse.addActionListener(e -> connecter());
        enregistrer.addActionListener(e -> enregistrer());
        inscrire.addActionListener(e -> inscrire());
        fenetre.session().surChangement(this::afficherProfil);

        JPanel colonnes = new JPanel(new GridLayout(1, 3, 10, 0));
        colonnes.add(colonneFormulaire("Connexion",
                "Email", cxEmail, "Mot de passe", cxMotDePasse, connecter,
                "<html><small>Comptes de test : alice.martin@example.com,<br>karim.benali@example.com,"
                + " sophie.legall@example.com<br>mot de passe Test1234!</small></html>"));
        colonnes.add(colonneFormulaire("Mon profil",
                pfInfo, "Nom", pfNom, "Prénom", pfPrenom, "Statut tarifaire", pfStatut,
                "Nouveau mot de passe", pfMotDePasse, "<html><small>(laisser vide pour le garder)</small></html>",
                enregistrer));
        colonnes.add(colonneFormulaire("Créer un compte",
                "Email", inEmail, "Mot de passe", inMotDePasse,
                "<html><small>8 caractères minimum</small></html>",
                "Nom", inNom, "Prénom", inPrenom, "Statut tarifaire", inStatut, inscrire));
        add(colonnes, BorderLayout.CENTER);
        add(zoneStatut(), BorderLayout.SOUTH);
        afficherProfil();
    }

    @Override
    String titre() {
        return "Mon espace (espace.1)";
    }

    private void connecter() {
        String auth = ServiceMobilite.basic(cxEmail.getText().trim(), new String(cxMotDePasse.getPassword()));
        // Connexion = lecture du profil avec les identifiants saisis
        appeler(connecter, "GET", "/espace/profil", null, auth, profil -> {
            fenetre.session().ouvrir(auth, Json.objet(profil));
            completerStatut("connecté");
        });
    }

    private void enregistrer() {
        Map<String, Object> saisie = new LinkedHashMap<>();
        saisie.put("nom", pfNom.getText());
        saisie.put("prenom", pfPrenom.getText());
        saisie.put("statutTarifaire", Listes.valeur(pfStatut));
        String nouveau = new String(pfMotDePasse.getPassword());
        if (!nouveau.isEmpty()) {
            saisie.put("motDePasse", nouveau);
        }
        appeler(enregistrer, "PUT", "/espace/profil", saisie, true, json -> {
            Map<String, Object> profil = Json.objet(json);
            String auth = nouveau.isEmpty() ? fenetre.session().authorization()
                    : ServiceMobilite.basic(Json.texte(profil, "email"), nouveau);
            fenetre.session().ouvrir(auth, profil);
            completerStatut("profil enregistré");
        });
    }

    private void inscrire() {
        Map<String, Object> saisie = new LinkedHashMap<>();
        saisie.put("email", inEmail.getText().trim());
        saisie.put("motDePasse", new String(inMotDePasse.getPassword()));
        saisie.put("nom", inNom.getText());
        saisie.put("prenom", inPrenom.getText());
        saisie.put("statutTarifaire", Listes.valeur(inStatut));
        appeler(inscrire, "POST", "/espace/inscription", saisie, false, json -> {
            Map<String, Object> profil = Json.objet(json);
            fenetre.session().ouvrir(ServiceMobilite.basic((String) saisie.get("email"),
                    (String) saisie.get("motDePasse")), profil);
            completerStatut("compte n° " + Json.texte(profil, "id") + " créé, vous êtes connecté");
        });
    }

    private void afficherProfil() {
        Map<String, Object> p = fenetre.session().profil();
        boolean connecte = p != null;
        for (var c : new javax.swing.JComponent[] {pfNom, pfPrenom, pfStatut, pfMotDePasse, enregistrer}) {
            c.setEnabled(connecte);
        }
        if (!connecte) {
            pfInfo.setText("Connectez-vous pour voir votre profil.");
            pfNom.setText("");
            pfPrenom.setText("");
            return;
        }
        pfInfo.setText("<html>N° " + Json.texte(p, "id") + " – " + Json.texte(p, "email")
                + "<br>Statut : " + Json.texte(p, "statutTarifaire") + "</html>");
        pfNom.setText(Json.texte(p, "nom"));
        pfPrenom.setText(Json.texte(p, "prenom"));
        pfStatut.setSelectedItem("REDUIT".equals(Json.texte(p, "statutTarifaire")) ? STATUTS[1] : STATUTS[0]);
        pfMotDePasse.setText("");
    }
}
