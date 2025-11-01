package de.uniba.dsg.jaxrs.api;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Represents a HATEOAS link with a URI and a relationship.
 */
@XmlRootElement // For JAXB/XML serialization
public class Link {
    private String href; // The URI of the link
    private String rel;  // The relationship of the link (e.g., "self", "next", "create")

    public Link() {
        // Default constructor for JAXB/Jackson
    }

    public Link(String href, String rel) {
        this.href = href;
        this.rel = rel;
    }

    @XmlElement(name = "href") // Specifies XML element name for JAXB
    public String getHref() {
        return href;
    }

    public void setHref(String href) {
        this.href = href;
    }

    @XmlElement(name = "rel") // Specifies XML element name for JAXB
    public String getRel() {
        return rel;
    }

    public void setRel(String rel) {
        this.rel = rel;
    }

    @Override
    public String toString() {
        return "Link{" +
                "href='" + href + '\'' +
                ", rel='" + rel + '\'' +
                '}';
    }
}