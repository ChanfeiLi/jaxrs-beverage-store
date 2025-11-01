package de.uniba.dsg.jaxrs;
import io.swagger.v3.jaxrs2.integration.resources.OpenApiResource;
import org.glassfish.jersey.jackson.JacksonFeature;
import de.uniba.dsg.jaxrs.resources.ManagementBeverageResource;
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
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

@ApplicationPath("/v1")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ManagementApplication extends Application {
    private static final Logger LOGGER = Logger.getLogger(ManagementApplication.class.getName());

    public ManagementApplication() {
        super();
        LOGGER.info("ManagementApplication initializing...");

        OpenAPI oas = new OpenAPI()
                .info(new Info()
                        .title("Management Service API")
                        .version("v1")
                        .description("Public API for managing beverages (CRUD operations)."));

        oas.addServersItem(new Server().url("http://localhost:9090/v1"));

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
            LOGGER.info("Swagger OpenAPI context initialized within ManagementApplication constructor.");
        } catch (OpenApiConfigurationException e) {
            LOGGER.log(Level.SEVERE, "Error initializing Swagger OpenAPI context: " + e.getMessage(), e);
            throw new RuntimeException("Failed to initialize Swagger within ManagementApplication", e);
        }
    }

    @Override
    public Set<Class<?>> getClasses() {
        final Set<Class<?>> resources = new HashSet<>();

        resources.add(ManagementBeverageResource.class);
        resources.add(OpenApiResource.class);
        resources.add(SwaggerUI.class);
        resources.add(CORSFilter.class);
        resources.add(JacksonFeature.class); 

        LOGGER.info("Registered JAX-RS resources for Management Service: " + resources.stream().map(Class::getName).collect(Collectors.joining(", ")));
        return resources;
    }
}