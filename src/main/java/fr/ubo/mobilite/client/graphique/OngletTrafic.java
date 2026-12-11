package fr.ubo.mobilite.client.graphique;

import java.awt.BorderLayout;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * trafic.1 : état du trafic par mode, par ligne ou par état ({@code GET /ligne/trafic}).
 *
 * @author Liutwin / Claude
 */
final class OngletTrafic extends Onglet {

    private static final long serialVersionUID = 1L;

    private final JComboBox<String> mode = new JComboBox<>(new String[] {"", "metro", "rer", "transilien", "tram", "bus"});
    private final JTextField code = new JTextField(6);
    private final JComboBox<String> etat = new JComboBox<>(new String[] {"", "normal", "ralenti", "interrompu"});
    private final JButton consulter = new JButton("Consulter");
    private final DefaultTableModel lignes = modele("Mode", "Ligne", "État du trafic");

    OngletTrafic(ClientMobilite fenetre) {
        super(fenetre);
        // Listes éditables : on peut saisir une valeur hors liste (ex. « avion ») pour tester les erreurs
        mode.setEditable(true);
        etat.setEditable(true);
        consulter.addActionListener(e -> consulter());
        code.addActionListener(e -> consulter());

        JPanel haut = new JPanel(new BorderLayout(0, 6));
        haut.add(ligneFormulaire("Mode :", mode, "Code ligne :", code, "État :", etat, consulter), BorderLayout.NORTH);
        haut.add(zoneStatut(), BorderLayout.SOUTH);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(tableau(lignes)), BorderLayout.CENTER);
    }

    @Override
    String titre() {
        return "Trafic (trafic.1)";
    }

    private void consulter() {
        lignes.setRowCount(0);
        String chemin = "/ligne/trafic" + ServiceMobilite.requete(
                "mode", String.valueOf(mode.getEditor().getItem()),
                "code", code.getText(),
                "etat", String.valueOf(etat.getEditor().getItem()));
        appeler(consulter, "GET", chemin, null, false, json -> {
            var liste = Json.tableau(json);
            completerStatut(liste.size() + " ligne(s)");
            for (Object o : liste) {
                Map<String, Object> l = Json.objet(o);
                lignes.addRow(new Object[] {Json.texte(l, "mode"), Json.texte(l, "code"), Json.texte(l, "etatTrafic")});
            }
        });
    }
}
