package de.uniba.dsg.jaxrs.filters;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;


public class CORSFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {
        // Allow requests from any origin (*)
        responseContext.getHeaders().add("Access-Control-Allow-Origin", "*");
        // Allow specific HTTP methods
        responseContext.getHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD");
        // Allow specific headers in the request
        responseContext.getHeaders().add("Access-Control-Allow-Headers", "origin, content-type, accept, authorization");
        // Allow credentials (e.g., cookies, HTTP authentication)
        responseContext.getHeaders().add("Access-Control-Allow-Credentials", "true");
        // Max age for preflight requests (in seconds)
        responseContext.getHeaders().add("Access-Control-Max-Age", "1209600");
    }
}