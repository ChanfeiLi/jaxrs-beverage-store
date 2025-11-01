package de.uniba.dsg.jaxrs.api;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlTransient; // Prevents property from being serialized to XML if its getter is annotated

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for models that support HATEOAS links.
 */
public abstract class HATEOASModel {

    private List<Link> links;

    public HATEOASModel() {
        this.links = new ArrayList<>();
    }

    // @XmlElement(name = "link") for lists of elements for proper XML serialization.
    @XmlElement(name = "link")
    public List<Link> getLinks() {
        return links;
    }

    public void setLinks(List<Link> links) {
        this.links = links;
    }

    /**
     * Adds a single link to the list of links.
     * @param link The link to add.
     */
    public void addLink(Link link) {
        if (this.links == null) {
            this.links = new ArrayList<>();
        }
        this.links.add(link);
    }

    /**
     * Adds a link with specified href and rel.
     * @param href The URI of the link.
     * @param rel The relationship of the link.
     */
    public void addLink(String href, String rel) {
        addLink(new Link(href, rel));
    }
}