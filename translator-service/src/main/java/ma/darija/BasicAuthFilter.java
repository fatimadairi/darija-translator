package ma.darija;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

@Secured
@Provider
@Priority(Priorities.AUTHENTICATION)
public class BasicAuthFilter implements ContainerRequestFilter {

    private static final String USER =
            System.getenv().getOrDefault("API_USER", "admin");
    private static final String PASSWORD =
            System.getenv().getOrDefault("API_PASSWORD", "darija2026");

    @Override
    public void filter(ContainerRequestContext ctx) {
        String header = ctx.getHeaderString(HttpHeaders.AUTHORIZATION);

        if (header == null || !header.startsWith("Basic ")) {
            reject(ctx);
            return;
        }

        try {
            String decoded = new String(
                    Base64.getDecoder().decode(header.substring(6)),
                    StandardCharsets.UTF_8);
            int sep = decoded.indexOf(':');
            if (sep < 0) {
                reject(ctx);
                return;
            }
            String user = decoded.substring(0, sep);
            String pass = decoded.substring(sep + 1);

            boolean ok = safeEquals(user, USER) & safeEquals(pass, PASSWORD);
            if (!ok) {
                reject(ctx);
            }
        } catch (IllegalArgumentException e) {
            reject(ctx);
        }
    }

    private static boolean safeEquals(String a, String b) {
        return MessageDigest.isEqual(
                a.getBytes(StandardCharsets.UTF_8),
                b.getBytes(StandardCharsets.UTF_8));
    }

    private static void reject(ContainerRequestContext ctx) {
        ctx.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                .header(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"Darija Translator\"")
                .build());
    }
}