package fr.ubo.mobilite.client.graphique;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * itinéraire.2 : trajet direct entre deux arrêts, en départ immédiat, à une heure de départ
 * ou pour une heure d'arrivée ({@code GET /itineraire}).
 *
 * @author Liutwin / Claude
 */
final class OngletItineraire extends Onglet implements ClientMobilite.AvecListes {

    private static final long serialVersionUID = 1L;

    private static final Choix IMMEDIAT = new Choix("immediat", "Départ immédiat");
    private static final Choix DEPART = new Choix("depart", "Partir à");
    private static final Choix ARRIVEE = new Choix("arrivee", "Arriver avant");

    private final JComboBox<Choix> depart = new JComboBox<>();
    private final JComboBox<Choix> arrivee = new JComboBox<>();
    private final JComboBox<Choix> type = new JComboBox<>(new Choix[] {IMMEDIAT, DEPART, ARRIVEE});
    private final JTextField date = new JTextField("2026-12-08", 9);
    private final JTextField heure = new JTextField("07:10", 5);
    private final JButton rechercher = new JButton("Rechercher");
    private final JLabel resume = new JLabel(" ");
    private final JLabel interrompues = new JLabel(" ");
    private final DefaultTableModel trajets =
            modele("Ligne", "État", "Direction", "Départ", "Arrivée", "Durée", "Arrêts");

    OngletItineraire(ClientMobilite fenetre) {
        super(fenetre);
        type.setSelectedItem(DEPART);
        type.addActionListener(e -> {
            boolean immediat = type.getSelectedItem() == IMMEDIAT;
            date.setEnabled(!immediat);
            heure.setEnabled(!immediat);
        });
        rechercher.addActionListener(e -> rechercher());
        interrompues.setForeground(ROUGE);

        JPanel formulaire = new JPanel(new GridLayout(2, 1, 0, 4));
        formulaire.add(ligneFormulaire("Départ :", depart, "Arrivée :", arrivee));
        formulaire.add(ligneFormulaire("Recherche :", type, "Date (AAAA-MM-JJ) :", date, "Heure (HH:mm) :", heure,
                rechercher));
        JPanel haut = new JPanel(new BorderLayout(0, 6));
        haut.add(formulaire, BorderLayout.NORTH);
        haut.add(new JLabel("Trajets directs uniquement : le service ne gère pas les correspondances."),
                BorderLayout.CENTER);
        JPanel statut = new JPanel(new BorderLayout());
        statut.add(zoneStatut(), BorderLayout.NORTH);
        statut.add(resume, BorderLayout.SOUTH);
        haut.add(statut, BorderLayout.SOUTH);

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(tableau(trajets)), BorderLayout.CENTER);
        add(interrompues, BorderLayout.SOUTH);
    }

    @Override
    String titre() {
        return "Itinéraire (itinéraire.2)";
    }

    @Override
    public void chargerListes(boolean forcer) {
        if (!forcer && depart.getItemCount() > 0) {
            return;
        }
        Listes.arrets(this, fenetre, arrets -> {
            Listes.remplir(depart, arrets, "1");
            Listes.remplir(arrivee, arrets, "5");
        });
    }

    private void rechercher() {
        trajets.setRowCount(0);
        resume.setText(" ");
        interrompues.setText(" ");
        Choix t = (Choix) type.getSelectedItem();
        String chemin = "/itineraire" + ServiceMobilite.requete(
                "depart", Listes.valeur(depart),
                "arrivee", Listes.valeur(arrivee),
                "date", t == IMMEDIAT ? null : date.getText(),
                "heure", t == IMMEDIAT ? null : heure.getText(),
                "type", t == ARRIVEE ? "arrivee" : null);
        appeler(rechercher, "GET", chemin, null, false, json -> {
            Map<String, Object> it = Json.objet(json);
            String recherche = switch (Json.texte(it, "typeRecherche")) {
                case "DEPART_IMMEDIAT" -> "départ immédiat";
                case "ARRIVEE_AVANT" -> "arrivée avant";
                default -> "départ à";
            };
            resume.setText("De " + Json.texte(it, "depart") + " à " + Json.texte(it, "arrivee")
                    + " – " + Json.texte(it, "date") + ", calendrier " + Json.texte(it, "typeJour")
                    + " – " + recherche + " " + Json.texte(it, "heureReference"));
            for (Object o : Json.tableau(it.get("trajets"))) {
                Map<String, Object> tr = Json.objet(o);
                trajets.addRow(new Object[] {
                    Json.texte(tr, "mode") + " " + Json.texte(tr, "code"), Json.texte(tr, "etatTrafic"),
                    Json.texte(tr, "direction"), Json.texte(tr, "heureDepart"), Json.texte(tr, "heureArrivee"),
                    Json.texte(tr, "dureeMinutes") + " min", Json.texte(tr, "nombreArrets")});
            }
            List<Object> coupees = Json.tableau(it.get("lignesInterrompues"));
            if (!coupees.isEmpty()) {
                interrompues.setText("Lignes interrompues ignorées : " + String.join(", ",
                        coupees.stream().map(String::valueOf).toList()));
            }
        });
    }
}
