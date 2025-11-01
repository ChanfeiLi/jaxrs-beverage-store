package de.uniba.dsg.jaxrs;

import com.sun.net.httpserver.HttpServer;
import jakarta.ws.rs.core.UriBuilder;
import org.glassfish.jersey.jdkhttp.JdkHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.io.IOException;
import java.net.URI;
import java.util.Properties;
import java.util.logging.Logger;
import java.util.logging.Level;

public class DbServer {
    private static final Logger LOGGER = Logger.getLogger(DbServer.class.getName());
    private static Properties properties = Configuration.loadProperties();

    public static void main(String[] args) throws IOException {
        if (properties == null) {
            LOGGER.severe("Failed to load configuration properties. Exiting.");
            return;
        }

        String serverUri = properties.getProperty("serverUri");
        if (serverUri == null || serverUri.isEmpty()) {
            LOGGER.severe("Server URI not found in config.properties. Exiting.");
            return;
        }

        URI baseUri = UriBuilder.fromUri(serverUri).build();
        ResourceConfig config = ResourceConfig.forApplicationClass(DbApplication.class);
        
        HttpServer server = JdkHttpServerFactory.createHttpServer(baseUri, config);

        LOGGER.info("DB-Handler Server ready to serve requests at " + baseUri.toString());
        LOGGER.info("Press Ctrl+C to exit.");
    }
}