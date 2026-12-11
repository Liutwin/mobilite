package fr.ubo.mobilite.metier;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

import fr.ubo.mobilite.exceptions.NonAuthentifieException;

/**
 * Identifiants extraits d'un en-tête {@code Authorization: Basic base64(email:motDePasse)},
 * et outils de hachage des mots de passe (SHA-256 hexadécimal, format du jeu de données).
 * <p>
 * L'authentification reste faite à la main, sans Spring Security, pour garder exactement
 * le comportement du service d'origine (mêmes messages, mêmes codes).
 *
 * @param email email saisi, normalisé (minuscules, sans espaces)
 * @param motDePasse mot de passe en clair
 * @author Liutwin / Claude
 */
public record IdentifiantsBasic(String email, String motDePasse) {

    private static final String PREFIXE_BASIC = "Basic ";

    /**
     * Décode l'en-tête Authorization.
     *
     * @param authorization valeur de l'en-tête, éventuellement {@code null}
     * @return les identifiants
     * @throws NonAuthentifieException si l'en-tête est absent ou mal formé
     */
    public static IdentifiantsBasic lire(String authorization) {
        if (authorization == null
                || !authorization.regionMatches(true, 0, PREFIXE_BASIC, 0, PREFIXE_BASIC.length())) {
            throw new NonAuthentifieException("Authentification requise (HTTP Basic : email et mot de passe).");
        }
        String identifiants;
        try {
            byte[] octets = Base64.getDecoder().decode(authorization.substring(PREFIXE_BASIC.length()).trim());
            identifiants = new String(octets, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new NonAuthentifieException("En-tête Authorization mal formé.");
        }
        int separateur = identifiants.indexOf(':');
        if (separateur < 0) {
            throw new NonAuthentifieException("En-tête Authorization mal formé.");
        }
        return new IdentifiantsBasic(normaliserEmail(identifiants.substring(0, separateur)),
                identifiants.substring(separateur + 1));
    }

    /**
     * Met un email sous la forme stockée en base : sans espaces autour, en minuscules.
     *
     * @param email email saisi
     * @return l'email normalisé, ou {@code null}
     */
    public static String normaliserEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Hache un mot de passe en SHA-256, en hexadécimal minuscule.
     *
     * @param motDePasse mot de passe en clair
     * @return l'empreinte sur 64 caractères
     */
    public static String hacher(String motDePasse) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha256.digest(motDePasse.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e); // obligatoire dans toute JVM
        }
    }

    /**
     * @param empreinteStockee mot de passe haché lu en base
     * @return {@code true} si le mot de passe saisi correspond
     */
    public boolean correspondA(String empreinteStockee) {
        return empreinteStockee != null && MessageDigest.isEqual(
                empreinteStockee.getBytes(StandardCharsets.US_ASCII),
                hacher(motDePasse).getBytes(StandardCharsets.US_ASCII));
    }

    /**
     * Masque le mot de passe pour qu'il n'apparaisse jamais dans les journaux.
     *
     * @return une représentation sans le mot de passe
     */
    @Override
    public String toString() {
        return "IdentifiantsBasic[email=" + email + "]";
    }
}
