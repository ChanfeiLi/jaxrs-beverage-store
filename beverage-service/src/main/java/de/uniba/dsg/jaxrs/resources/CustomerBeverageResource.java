package de.uniba.dsg.jaxrs.resources;

import de.uniba.dsg.jaxrs.api.Link; 
import de.uniba.dsg.jaxrs.model.dto.BeverageDTO; 
import de.uniba.dsg.jaxrs.model.entity.Beverage;
import de.uniba.dsg.jaxrs.model.entity.BeverageType;
import de.uniba.dsg.jaxrs.model.error.ErrorMessage;
import de.uniba.dsg.jaxrs.model.error.ErrorType;
import de.uniba.dsg.jaxrs.service.BeverageService; 

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.net.URI;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Path("/customer/beverages") 
@Produces(MediaType.APPLICATION_JSON) 

public class CustomerBeverageResource {

    private static final Logger LOGGER = Logger.getLogger(CustomerBeverageResource.class.getName());
    private final BeverageService beverageService; // Instance of BeverageService

    @Context
    private UriInfo uriInfo; // Inject UriInfo to build dynamic links

    public CustomerBeverageResource() {
        this.beverageService = BeverageService.getInstance();
        LOGGER.info("CustomerBeverageResource initialized.");
    }

    /**
     * GET all beverages with optional filtering for price range and beverage type.
     * Path: /customer/beverages?minPrice={val}&maxPrice={val}&type={BOTTLE|CRATE}
     */
    @GET
    public Response getBeverages(
            @QueryParam("minPrice") Double minPrice,
            @QueryParam("maxPrice") Double maxPrice,
            @QueryParam("type") BeverageType type) { // JAX-RS can auto-convert string to enum

        LOGGER.info(String.format("Fetching beverages with filters: minPrice=%s, maxPrice=%s, type=%s",
                minPrice, maxPrice, type));

        // Basic validation for price range
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorMessage(ErrorType.INVALID_PARAMETER, "minPrice cannot be greater than maxPrice."))
                    .build();
        }

        List<Beverage> filteredBeverages = beverageService.getFilteredBeverages(minPrice, maxPrice, type);

        // Convert entities to DTOs and add HATEOAS links
        List<BeverageDTO> beverageDTOs = filteredBeverages.stream()
                .map(beverage -> {
                    BeverageDTO dto = new BeverageDTO(beverage);
                    // Add HATEOAS "self" link for each individual beverage
                    URI selfUri = uriInfo.getBaseUriBuilder()
                            .path(CustomerBeverageResource.class) // Path to this resource class
                            .path(Integer.toString(beverage.getId())) // Append beverage ID
                            .build();
                    dto.addLink(selfUri.toString(), "self"); // Add "self" link
                    return dto;
                })
                .collect(Collectors.toList());

        return Response.ok(beverageDTOs).build(); // Return 200 OK with list of HATEOAS-enabled DTOs
    }

    /**
     * GET a single beverage by ID. This is a specific endpoint for accessing a beverage directly
     * if its ID is known (e.g., from a HATEOAS link).
     * Path: /customer/beverages/{id}
     */
    @GET
    @Path("/{id}")
    public Response getBeverageById(@PathParam("id") int id) {
        LOGGER.info("Fetching single beverage by ID: " + id);

        Beverage beverage = beverageService.getBeverageById(id);
        if (beverage == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorMessage(ErrorType.NOT_FOUND, "Beverage with ID " + id + " not found."))
                    .build();
        }

        // Convert entity to DTO and add HATEOAS "self" link
        BeverageDTO dto = new BeverageDTO(beverage);
        URI selfUri = uriInfo.getAbsolutePathBuilder().build(); // Current URI is the self-link
        dto.addLink(selfUri.toString(), "self");

        // adding a different type of link: e.g., link to all beverages
        URI allBeveragesUri = uriInfo.getBaseUriBuilder()
                .path(CustomerBeverageResource.class) // Path to this resource class
                .build();
        dto.addLink(allBeveragesUri.toString(), "collection"); // Link back to the collection

        return Response.ok(dto).build();
    }
}