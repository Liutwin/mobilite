package fr.ubo.mobilite.client.graphique;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lecture et écriture JSON minimales, pour que le client ne dépende que du JDK.
 * <p>
 * Un objet JSON devient une {@code Map<String, Object>} (ordre des clés conservé), un tableau une
 * {@code List<Object>}, un nombre un {@code Long} ou un {@code Double}, et {@code null} reste {@code null}.
 *
 * @author Liutwin / Claude
 */
public final class Json {

    private final String texte;
    private int position;

    private Json(String texte) {
        this.texte = texte;
    }

    /**
     * @param texte document JSON
     * @return la valeur lue
     * @throws IllegalArgumentException si le document est mal formé
     */
    public static Object lire(String texte) {
        Json lecteur = new Json(texte);
        lecteur.espaces();
        Object valeur = lecteur.valeur();
        lecteur.espaces();
        if (lecteur.position != texte.length()) {
            throw lecteur.erreur("fin de document attendue");
        }
        return valeur;
    }

    /**
     * @param valeur Map, List, String, Number, Boolean ou null
     * @return le texte JSON
     */
    public static String ecrire(Object valeur) {
        StringBuilder sb = new StringBuilder();
        ecrire(valeur, sb);
        return sb.toString();
    }

    // ------------------------------------------------------------------ accès pratiques

    /** @return l'objet JSON, ou une map vide si ce n'en est pas un */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> objet(Object valeur) {
        return valeur instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
    }

    /** @return le tableau JSON, ou une liste vide si ce n'en est pas un */
    @SuppressWarnings("unchecked")
    public static List<Object> tableau(Object valeur) {
        return valeur instanceof List<?> l ? (List<Object>) l : List.of();
    }

    /** @return le champ sous forme de texte, ou {@code ""} s'il est absent */
    public static String texte(Map<String, Object> objet, String champ) {
        Object v = objet.get(champ);
        if (v == null) {
            return "";
        }
        return v instanceof Double d && d == Math.rint(d) ? String.valueOf(d.longValue()) : v.toString();
    }

    /** @return le champ numérique, ou 0 s'il est absent */
    public static long entier(Map<String, Object> objet, String champ) {
        return objet.get(champ) instanceof Number n ? n.longValue() : 0;
    }

    // ------------------------------------------------------------------ lecture

    private Object valeur() {
        if (position >= texte.length()) {
            throw erreur("valeur attendue");
        }
        char c = texte.charAt(position);
        return switch (c) {
            case '{' -> objetJson();
            case '[' -> tableauJson();
            case '"' -> chaine();
            case 't' -> motCle("true", Boolean.TRUE);
            case 'f' -> motCle("false", Boolean.FALSE);
            case 'n' -> motCle("null", null);
            default -> nombre();
        };
    }

    private Map<String, Object> objetJson() {
        Map<String, Object> objet = new LinkedHashMap<>();
        position++;
        espaces();
        if (suivant('}')) {
            return objet;
        }
        do {
            espaces();
            String cle = chaine();
            espaces();
            attendre(':');
            espaces();
            objet.put(cle, valeur());
            espaces();
        } while (suivant(','));
        attendre('}');
        return objet;
    }

    private List<Object> tableauJson() {
        List<Object> liste = new ArrayList<>();
        position++;
        espaces();
        if (suivant(']')) {
            return liste;
        }
        do {
            espaces();
            liste.add(valeur());
            espaces();
        } while (suivant(','));
        attendre(']');
        return liste;
    }

    private String chaine() {
        attendre('"');
        StringBuilder sb = new StringBuilder();
        while (position < texte.length()) {
            char c = texte.charAt(position++);
            if (c == '"') {
                return sb.toString();
            }
            if (c != '\\') {
                sb.append(c);
                continue;
            }
            char e = texte.charAt(position++);
            switch (e) {
                case 'n' -> sb.append('\n');
                case 't' -> sb.append('\t');
                case 'r' -> sb.append('\r');
                case 'b' -> sb.append('\b');
                case 'f' -> sb.append('\f');
                case 'u' -> {
                    sb.append((char) Integer.parseInt(texte.substring(position, position + 4), 16));
                    position += 4;
                }
                default -> sb.append(e); // \" \\ \/
            }
        }
        throw erreur("chaîne non terminée");
    }

    private Object nombre() {
        int debut = position;
        while (position < texte.length() && "+-0123456789.eE".indexOf(texte.charAt(position)) >= 0) {
            position++;
        }
        String n = texte.substring(debut, position);
        if (n.isEmpty()) {
            throw erreur("caractère inattendu");
        }
        return n.contains(".") || n.contains("e") || n.contains("E") ? Double.valueOf(n) : Long.valueOf(n);
    }

    private Object motCle(String mot, Object valeur) {
        if (!texte.startsWith(mot, position)) {
            throw erreur(mot + " attendu");
        }
        position += mot.length();
        return valeur;
    }

    private void espaces() {
        while (position < texte.length() && Character.isWhitespace(texte.charAt(position))) {
            position++;
        }
    }

    private boolean suivant(char c) {
        if (position < texte.length() && texte.charAt(position) == c) {
            position++;
            return true;
        }
        return false;
    }

    private void attendre(char c) {
        if (!suivant(c)) {
            throw erreur("'" + c + "' attendu");
        }
    }

    private IllegalArgumentException erreur(String message) {
        return new IllegalArgumentException("JSON invalide (position " + position + ") : " + message);
    }

    // ------------------------------------------------------------------ écriture

    private static void ecrire(Object v, StringBuilder sb) {
        if (v == null) {
            sb.append("null");
        } else if (v instanceof Map<?, ?> m) {
            sb.append('{');
            boolean premier = true;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (!premier) {
                    sb.append(',');
                }
                premier = false;
                ecrireChaine(String.valueOf(e.getKey()), sb);
                sb.append(':');
                ecrire(e.getValue(), sb);
            }
            sb.append('}');
        } else if (v instanceof List<?> l) {
            sb.append('[');
            for (int i = 0; i < l.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                ecrire(l.get(i), sb);
            }
            sb.append(']');
        } else if (v instanceof Number || v instanceof Boolean) {
            sb.append(v);
        } else {
            ecrireChaine(v.toString(), sb);
        }
    }

    private static void ecrireChaine(String s, StringBuilder sb) {
        sb.append('"');
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }
}
