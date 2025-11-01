package de.uniba.dsg.jaxrs;
import org.glassfish.jersey.jackson.JacksonFeature; // ADD THIS IMPORT TO ALL THREE APPLICATION.JAVA FILES
import de.uniba.dsg.jaxrs.resources.CustomerBeverageResource;
import de.uniba.dsg.jaxrs.resources.SwaggerUI;
import de.uniba.dsg.jaxrs.filters.CORSFilter;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.MediaType;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// Swagger/OpenAPI imports
import io.swagger.v3.jaxrs2.integration.JaxrsOpenApiContextBuilder;
import io.swagger.v3.oas.integration.OpenApiConfigurationException;
import io.swagger.v3.oas.integration.SwaggerConfiguration;
import io.swagger.v3.jaxrs2.integration.resources.OpenApiResource;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

@ApplicationPath("/v1")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BeverageApplication extends Application {
    private static final Logger LOGGER = Logger.getLogger(BeverageApplication.class.getName());

    public BeverageApplication() {
        super();
        LOGGER.info("BeverageApplication initializing...");

        OpenAPI oas = new OpenAPI()
                .info(new Info()
                        .title("Beverage Service API")
                        .version("v1")
                        .description("Public API for fetching and filtering beverages."));

        oas.addServersItem(new Server().url("http://localhost:8080/v1"));

        SwaggerConfiguration oasConfig = new SwaggerConfiguration()
                .openAPI(oas)
                .prettyPrint(true)
                .resourcePackages(Stream.of("de.uniba.dsg.jaxrs.resources", "de.uniba.dsg.jaxrs.model", "de.uniba.dsg.jaxrs.api", "de.uniba.dsg.jaxrs.filters")
                        .collect(Collectors.toSet()));

        try {
            new JaxrsOpenApiContextBuilder()
                    .application(this)
                    .openApiConfiguration(oasConfig)
                    .buildContext(true);
            LOGGER.info("Swagger OpenAPI context initialized within BeverageApplication constructor.");
        } catch (OpenApiConfigurationException e) {
            LOGGER.log(Level.SEVERE, "Error initializing Swagger OpenAPI context: " + e.getMessage(), e);
            throw new RuntimeException("Failed to initialize Swagger within BeverageApplication", e);
        }
    }

    @Override
    public Set<Class<?>> getClasses() {
        final Set<Class<?>> resources = new HashSet<>();

        resources.add(CustomerBeverageResource.class);
        resources.add(OpenApiResource.class);
        resources.add(SwaggerUI.class);
        resources.add(CORSFilter.class);
        resources.add(JacksonFeature.class); // ADD THIS LINE TO ALL THREE APPLICATION.JAVA FILES
        LOGGER.info("Registered JAX-RS resources for Beverage Service: " + resources.stream().map(Class::getName).collect(Collectors.joining(", ")));
        return resources;
    }
}