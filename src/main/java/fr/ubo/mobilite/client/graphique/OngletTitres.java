package fr.ubo.mobilite.client.graphique;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * titres.2 : achat d'un titre et rattachement au portefeuille de l'usager connecté,
 * consultation d'un titre ({@code POST /portefeuille/titres}, {@code GET /portefeuille/titres/{id}}).
 *
 * @author Liutwin / Claude
 */
final class OngletTitres extends Onglet {

    private static final long serialVersionUID = 1L;

    /**
     * Type de titre du catalogue.
     *
     * @param id identifiant (type_titre)
     * @param libelle libellé
     * @param categorie UNITAIRE, JOUR, SEMAINE ou MOIS
     * @param plein prix plein tarif en centimes
     * @param reduit prix tarif réduit en centimes
     */
    record TypeTitre(int id, String libelle, String categorie, int plein, int reduit) {
        @Override
        public String toString() {
            return libelle + " – " + euros(plein) + " / réduit " + euros(reduit);
        }
    }

    /** Catalogue de MobiliteDonnees.sql : le service n'expose pas de ressource catalogue. */
    private static final TypeTitre[] CATALOGUE = {
        new TypeTitre(1, "Ticket Métro-Train-RER", "UNITAIRE", 250, 125),
        new TypeTitre(2, "Ticket Bus-Tram", "UNITAIRE", 200, 100),
        new TypeTitre(3, "Billet Aéroport de Paris", "UNITAIRE", 1300, 650),
        new TypeTitre(4, "Forfait Navigo Jour", "JOUR", 1200, 600),
        new TypeTitre(5, "Forfait Navigo Semaine", "SEMAINE", 3200, 1600),
        new TypeTitre(6, "Forfait Navigo Mois", "MOIS", 9000, 4500)};

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.FRANCE);

    private final JComboBox<TypeTitre> type = new JComboBox<>(CATALOGUE);
    private final JTextField dateValidite = new JTextField(9);
    private final JButton acheter = new JButton("Acheter");
    private final JTextField numero = new JTextField(6);
    private final JButton consulter = new JButton("Consulter");
    private final JLabel connexion = new JLabel();
    private final DefaultTableModel titres =
            modele("Origine", "N°", "Titre", "Acheté le", "Prix payé", "Validité", "État");

    OngletTitres(ClientMobilite fenetre) {
        super(fenetre);
        type.addActionListener(e -> majDate());
        acheter.addActionListener(e -> acheter());
        consulter.addActionListener(e -> consulter());
        numero.addActionListener(e -> consulter());
        fenetre.session().surChangement(this::majConnexion);

        JPanel achat = ligneFormulaire("Titre :", type, "Début de validité (AAAA-MM-JJ) :", dateValidite, acheter);
        achat.setBorder(BorderFactory.createTitledBorder("Acheter un titre"));
        JPanel consultation = ligneFormulaire("Numéro du titre :", numero, consulter);
        consultation.setBorder(BorderFactory.createTitledBorder("Consulter un titre"));
        JPanel formulaires = new JPanel(new GridLayout(3, 1, 0, 6));
        formulaires.add(connexion);
        formulaires.add(achat);
        formulaires.add(consultation);

        JPanel haut = new JPanel(new BorderLayout(0, 6));
        haut.add(formulaires, BorderLayout.NORTH);
        haut.add(new JLabel("<html><small>Prix indicatif : le service applique le tarif du profil connecté. "
                + "Un ticket unitaire n'a pas de date (il est validé plus tard) ; un forfait semaine ou mois "
                + "est calé sur le lundi ou le 1er du mois.</small></html>"), BorderLayout.CENTER);
        haut.add(zoneStatut(), BorderLayout.SOUTH);
        add(haut, BorderLayout.NORTH);
        javax.swing.JTable table = tableau(titres);
        int[] largeurs = {90, 40, 260, 120, 80, 280, 90};
        for (int i = 0; i < largeurs.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }
        add(new JScrollPane(table), BorderLayout.CENTER);
        majDate();
        majConnexion();
    }

    @Override
    String titre() {
        return "Titres (titres.2)";
    }

    private void majDate() {
        boolean forfait = !"UNITAIRE".equals(((TypeTitre) type.getSelectedItem()).categorie());
        dateValidite.setEnabled(forfait);
        if (!forfait) {
            dateValidite.setText("");
        }
    }

    private void majConnexion() {
        Map<String, Object> p = fenetre.session().profil();
        connexion.setForeground(p == null ? ORANGE : VERT);
        connexion.setText(p == null
                ? "Non connecté : connectez-vous dans « Mon espace » (sinon le service répond 401)."
                : "Portefeuille de " + Json.texte(p, "email") + " (" + Json.texte(p, "statutTarifaire") + ")");
    }

    private void acheter() {
        Map<String, Object> achat = new LinkedHashMap<>();
        achat.put("typeTitreId", ((TypeTitre) type.getSelectedItem()).id());
        if (!dateValidite.getText().isBlank()) {
            achat.put("dateValidite", dateValidite.getText().trim());
        }
        appeler(acheter, "POST", "/portefeuille/titres", achat, true, json -> {
            Map<String, Object> t = Json.objet(json);
            completerStatut("titre n° " + Json.texte(t, "id") + " acheté (" + euros(Json.entier(t, "prixPaye")) + ")");
            ajouter("achat", t);
        });
    }

    private void consulter() {
        appeler(consulter, "GET", "/portefeuille/titres/" + numero.getText().trim(), null, true,
                json -> ajouter("consultation", Json.objet(json)));
    }

    private void ajouter(String origine, Map<String, Object> t) {
        String validite = t.containsKey("dateDebutValidite")
                ? date(Json.texte(t, "dateDebutValidite")) + " → " + date(Json.texte(t, "dateFinValidite"))
                : "à valider";
        titres.insertRow(0, new Object[] {origine, Json.texte(t, "id"),
            Json.texte(t, "libelle") + " (" + Json.texte(t, "categorie") + ")", date(Json.texte(t, "dateAchat")),
            euros(Json.entier(t, "prixPaye")), validite, Json.texte(t, "etat")});
    }

    /** Date ISO du service (avec ou sans décalage horaire) au format jj/mm/aaaa hh:mm. */
    private static String date(String iso) {
        try {
            return LocalDateTime.parse(iso.length() > 19 ? iso.substring(0, 19) : iso).format(FORMAT);
        } catch (RuntimeException e) {
            return iso;
        }
    }

    private static String euros(long centimes) {
        return String.format(Locale.FRANCE, "%.2f €", centimes / 100.0);
    }
}
