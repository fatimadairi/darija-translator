package ma.darija;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Secured
@Path("translate")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TranslatorResource {

    private final GeminiClient gemini = new GeminiClient();

    @POST
    public TranslationResponse translate(TranslationRequest request) {
        if (request == null || request.text() == null || request.text().isBlank()) {
            throw new WebApplicationException(
                    "Le champ 'text' est obligatoire", Response.Status.BAD_REQUEST);
        }

        String source = (request.sourceLang() == null || request.sourceLang().isBlank())
                ? "auto"
                : request.sourceLang();

        try {
            String translation = gemini.translate(request.text(), source);
            return new TranslationResponse(request.text(), source, translation);
        } catch (Exception e) {
            e.printStackTrace();
            throw new WebApplicationException(
                    "Erreur du service de traduction", Response.Status.BAD_GATEWAY);
        }
    }
}