package ma.ensaf.inscript.outils;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class Rafale {

    /** Représente une demande d'inscription (CNE + Code Module) pour la Situation 4. */
    public record Demande(String cne, String codeModule) {}

    /** Parse le texte multiligne saisi dans le formulaire de la Servlet Rafale. */
    public static List<Demande> parse(String texte) {
        List<Demande> liste = new ArrayList<>();
        if (texte == null) return liste;

        String[] lignes = texte.split("\r?\n");
        for (String ligne : lignes) {
            ligne = ligne.trim();
            if (!ligne.isEmpty()) {
                String[] parties = ligne.split("\\s+");
                if (parties.length >= 2) {
                    liste.add(new Demande(parties[0], parties[1]));
                }
            }
        }
        return liste;
    }

    private static final String BASE = "http://localhost:8080/inscript";

    public static void main(String[] args) throws Exception {
        String code = args.length > 0 ? args[0] : "M299";
        String[][] comptes = {
                {"D130000101", "salma2026"}, {"D130000103", "youssef2026"}, {"D130000104", "hajar2026"}};

        List<HttpClient> clients = new ArrayList<>();
        for (String[] compte : comptes) {
            HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
            envoyer(client, "/connexion", "identifiant=" + compte[0] + "&motDePasse=" + compte[1]);
            envoyer(client, "/etudiant/panier", "action=ajouter&code=" + code);
            clients.add(client);
        }

        List<CompletableFuture<HttpResponse<String>>> envois = new ArrayList<>();
        for (HttpClient client : clients) {
            envois.add(client.sendAsync(requete("/etudiant/panier", "action=valider"),
                    HttpResponse.BodyHandlers.ofString()));
        }
        for (CompletableFuture<HttpResponse<String>> envoi : envois) {
            envoi.join();
        }
        System.out.println("Les trois validations sont terminées. Regardez " + BASE + "/modules/" + code
                + " et " + BASE + "/admin/inscrits?code=" + code);
    }

    private static void envoyer(HttpClient client, String chemin, String corps) throws Exception {
        client.send(requete(chemin, corps), HttpResponse.BodyHandlers.discarding());
    }

    private static HttpRequest requete(String chemin, String corps) {
        return HttpRequest.newBuilder(URI.create(BASE + chemin))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(corps))
                .build();
    }
}