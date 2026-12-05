package ma.darija;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.net.URI;

public class Main {

    public static final String BASE_URI = "http://0.0.0.0:8080/api/";

    public static HttpServer startServer() {
        ResourceConfig config = new ResourceConfig()
                .packages("ma.darija")
                .register(org.glassfish.jersey.jackson.JacksonFeature.class);
        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), config);
    }

    public static void main(String[] args) throws Exception {
        HttpServer server = startServer();
        System.out.println("Serveur démarré : " + BASE_URI);
        System.out.println("Appuyez sur Stop pour arrêter.");
        Thread.currentThread().join();
    }
}