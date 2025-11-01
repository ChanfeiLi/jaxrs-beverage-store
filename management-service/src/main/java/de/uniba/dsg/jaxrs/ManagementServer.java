package de.uniba.dsg.jaxrs;

import com.sun.net.httpserver.HttpServer;
import de.uniba.dsg.jaxrs.clients.DbClient;
import jakarta.ws.rs.core.UriBuilder;
import org.glassfish.jersey.jdkhttp.JdkHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.io.IOException;
import java.net.URI;
import java.util.Properties;
import java.util.logging.Logger;
import java.util.logging.Level;

public class ManagementServer {
    private static final Logger LOGGER = Logger.getLogger(ManagementServer.class.getName());
    private static Properties properties;

    public static void main(String[] args) throws IOException {
        properties = Configuration.loadProperties();
        if (properties == null) {
            LOGGER.severe("Failed to load configuration properties. Exiting.");
            return;
        }

        String dbHandlerUri = properties.getProperty("dbHandlerUri");
        if (dbHandlerUri == null || dbHandlerUri.isEmpty()) {
            LOGGER.severe("DB-Handler URI not found in config.properties. Exiting.");
            return;
        }
        try {
            DbClient.initialize(dbHandlerUri);
            LOGGER.info("DbClient successfully initialized with DB-Handler URI: " + dbHandlerUri);
        } catch (IllegalStateException e) {
            LOGGER.warning("DbClient was already initialized. Continuing.");
        }

        String serverUri = properties.getProperty("serverUri");
        if (serverUri == null || serverUri.isEmpty()) {
            LOGGER.severe("Server URI not found in config.properties for Management Service. Exiting.");
            return;
        }

        URI baseUri = UriBuilder.fromUri(serverUri).build();
        ResourceConfig config = ResourceConfig.forApplicationClass(ManagementApplication.class);
        
        HttpServer server = JdkHttpServerFactory.createHttpServer(baseUri, config);

        LOGGER.info("Management Service Server ready to serve requests at " + baseUri.toString());
        LOGGER.info("Swagger OpenAPI JSON available at " + baseUri.toString() + "v1/openapi.json");
        LOGGER.info("Swagger UI available at " + baseUri.toString() + "v1/swagger-ui/");
        LOGGER.info("Press Ctrl+C to exit.");
    }
}