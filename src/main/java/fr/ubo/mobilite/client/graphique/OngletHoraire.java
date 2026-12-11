package fr.ubo.mobilite.client.graphique;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * horaire.3 : grille horaire d'une ligne (premiers et derniers départs) selon le calendrier
 * de circulation ({@code GET /horaire/lignes/{ligneId}}).
 *
 * @author Liutwin / Claude
 */
final class OngletHoraire extends Onglet implements ClientMobilite.AvecListes {

    private static final long serialVersionUID = 1L;

    private static final Choix SELON_DATE = new Choix("", "Selon une date");

    private final JComboBox<Choix> ligne = new JComboBox<>();
    private final JComboBox<Choix> calendrier = new JComboBox<>(new Choix[] {SELON_DATE,
        new Choix("SEMAINE", "Semaine"), new Choix("WEEKEND", "Week-end"), new Choix("FERIE", "Jour férié")});
    private final JTextField date = new JTextField("2026-12-08", 9);
    private final JComboBox<Choix> sens = new JComboBox<>(new Choix[] {new Choix("", "les deux"),
        new Choix("0", "aller (0)"), new Choix("1", "retour (1)")});
    private final JComboBox<Choix> arret = new JComboBox<>();
    private final JButton consulter = new JButton("Consulter");
    private final JLabel resume = new JLabel(" ");
    private final DefaultTableModel grilles =
            modele("Sens", "Parcours", "Arrêt", "Premier", "Dernier", "Nombre", "Départs");

    OngletHoraire(ClientMobilite fenetre) {
        super(fenetre);
        calendrier.addActionListener(e -> date.setEnabled(calendrier.getSelectedItem() == SELON_DATE));
        consulter.addActionListener(e -> consulter());

        JPanel formulaire = new JPanel(new GridLayout(2, 1, 0, 4));
        formulaire.add(ligneFormulaire("Ligne :", ligne, "Calendrier :", calendrier, "Date (AAAA-MM-JJ) :", date));
        formulaire.add(ligneFormulaire("Sens :", sens, "Arrêt :", arret, consulter));
        JPanel statut = new JPanel(new BorderLayout());
        statut.add(zoneStatut(), BorderLayout.NORTH);
        statut.add(resume, BorderLayout.SOUTH);
        JPanel haut = new JPanel(new BorderLayout(0, 6));
        haut.add(formulaire, BorderLayout.NORTH);
        haut.add(statut, BorderLayout.SOUTH);

        JTable table = tableau(grilles);
        int[] largeurs = {45, 230, 170, 60, 60, 60, 420};
        for (int i = 0; i < largeurs.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(new JLabel("Survolez la colonne « Départs » pour voir toute la liste."), BorderLayout.SOUTH);
    }

    @Override
    String titre() {
        return "Horaires (horaire.3)";
    }

    @Override
    public void chargerListes(boolean forcer) {
        if (!forcer && ligne.getItemCount() > 0) {
            return;
        }
        Listes.lignes(this, fenetre, lignes -> Listes.remplir(ligne, lignes, "1"));
        Listes.arrets(this, fenetre, arrets -> {
            List<Choix> avecTerminus = new ArrayList<>();
            avecTerminus.add(new Choix("", "terminus"));
            avecTerminus.addAll(arrets);
            Listes.remplir(arret, avecTerminus, "");
        });
    }

    private void consulter() {
        grilles.setRowCount(0);
        resume.setText(" ");
        String typeJour = Listes.valeur(calendrier);
        String chemin = "/horaire/lignes/" + Listes.valeur(ligne) + ServiceMobilite.requete(
                "date", typeJour.isEmpty() ? date.getText() : null,
                "typeJour", typeJour,
                "sens", Listes.valeur(sens),
                "arret", Listes.valeur(arret));
        appeler(consulter, "GET", chemin, null, false, json -> {
            Map<String, Object> g = Json.objet(json);
            resume.setText("Ligne " + Json.texte(g, "mode") + " " + Json.texte(g, "code")
                    + (g.containsKey("date") ? " – " + Json.texte(g, "date") : "")
                    + " – calendrier " + Json.texte(g, "typeJour"));
            for (Object o : Json.tableau(g.get("grilles"))) {
                Map<String, Object> s = Json.objet(o);
                grilles.addRow(new Object[] {
                    Json.texte(s, "sens"), Json.texte(s, "origine") + " → " + Json.texte(s, "direction"),
                    Json.texte(s, "arret"), Json.texte(s, "premierDepart"), Json.texte(s, "dernierDepart"),
                    Json.texte(s, "nombreDeparts"),
                    String.join("  ", Json.tableau(s.get("departs")).stream().map(String::valueOf).toList())});
            }
        });
    }
}
