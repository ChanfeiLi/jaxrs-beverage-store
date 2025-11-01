package de.uniba.dsg.jaxrs;
import org.glassfish.jersey.jackson.JacksonFeature; 
import de.uniba.dsg.jaxrs.resources.db.DbBeverageResource;
import de.uniba.dsg.jaxrs.resources.SwaggerUI;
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
public class DbApplication extends Application {
    private static final Logger LOGGER = Logger.getLogger(DbApplication.class.getName());

    public DbApplication() {
        super();
        LOGGER.info("DbApplication initializing...");

        OpenAPI oas = new OpenAPI()
                .info(new Info()
                        .title("DB-Handler API")
                        .version("v1")
                        .description("Internal API for managing beverage data persistence."));

        oas.addServersItem(new Server().url("http://db:9999/v1")); // Internal URL

        SwaggerConfiguration oasConfig = new SwaggerConfiguration()
                .openAPI(oas)
                .prettyPrint(true)
                .resourcePackages(Stream.of("de.uniba.dsg.jaxrs.resources.db", "de.uniba.dsg.jaxrs.model", "de.uniba.dsg.jaxrs.resources")
                        .collect(Collectors.toSet()));

        try {
            new JaxrsOpenApiContextBuilder()
                    .application(this)
                    .openApiConfiguration(oasConfig)
                    .buildContext(true);
            LOGGER.info("Swagger OpenAPI context initialized within DbApplication constructor.");
        } catch (OpenApiConfigurationException e) {
            LOGGER.log(Level.SEVERE, "Error initializing Swagger OpenAPI context: " + e.getMessage(), e);
            throw new RuntimeException("Failed to initialize Swagger within DbApplication", e);
        }
    }

    @Override
    public Set<Class<?>> getClasses() {
        final Set<Class<?>> resources = new HashSet<>();

        resources.add(DbBeverageResource.class);
        resources.add(OpenApiResource.class);
        resources.add(SwaggerUI.class);
        resources.add(JacksonFeature.class);
        LOGGER.info("Registered JAX-RS resources for DB-Handler: " + resources.stream().map(Class::getName).collect(Collectors.joining(", ")));
        return resources;
    }
}