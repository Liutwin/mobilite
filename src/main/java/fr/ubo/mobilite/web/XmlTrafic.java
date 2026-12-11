package fr.ubo.mobilite.web;

import java.io.StringWriter;
import java.util.List;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import fr.ubo.mobilite.dto.LigneTraficDTO;

/**
 * Sérialisation XML de la réponse de trafic.1, attendue par le client lourd :
 * {@code <lignes><ligne><id>1</id><code>A</code><mode>RER</mode><etatTrafic>RALENTI</etatTrafic></ligne>...</lignes>}.
 * <p>
 * Le service JAX-RS produisait ce XML par JAXB. Spring Boot 4 ne fournit plus de convertisseur
 * XML sans dépendance supplémentaire (Jackson XML ou JAXB) ; pour une seule ressource,
 * l'écriture StAX du JDK suffit et ne dépend d'aucune bibliothèque.
 *
 * @author Liutwin / Claude
 */
public final class XmlTrafic {

    private static final XMLOutputFactory FABRIQUE = XMLOutputFactory.newFactory();

    private XmlTrafic() {
    }

    /**
     * @param lignes lignes à écrire
     * @return le document XML (UTF-8 déclaré)
     */
    public static String ecrire(List<LigneTraficDTO> lignes) {
        StringWriter sortie = new StringWriter();
        try {
            XMLStreamWriter xml = FABRIQUE.createXMLStreamWriter(sortie);
            xml.writeStartDocument("UTF-8", "1.0");
            xml.writeStartElement("lignes");
            for (LigneTraficDTO l : lignes) {
                xml.writeStartElement("ligne");
                element(xml, "id", String.valueOf(l.id()));
                element(xml, "code", l.code());
                element(xml, "mode", l.mode().name());
                element(xml, "etatTrafic", l.etatTrafic().name());
                xml.writeEndElement();
            }
            xml.writeEndElement();
            xml.writeEndDocument();
            xml.close();
        } catch (XMLStreamException e) {
            throw new IllegalStateException("Écriture XML impossible", e);
        }
        return sortie.toString();
    }

    private static void element(XMLStreamWriter xml, String nom, String valeur) throws XMLStreamException {
        xml.writeStartElement(nom);
        xml.writeCharacters(valeur);
        xml.writeEndElement();
    }
}
