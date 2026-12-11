package bot;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;

public class ClienteApi {

    public static final String URL_BASE = "https://tareaintegradora-production-ce91fe82.up.railway.app";

    private final HttpClient cliente = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public String get(String ruta) throws IOException, InterruptedException {
        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(URL_BASE + ruta))
                .timeout(Duration.ofSeconds(40))
                .GET()
                .build();

        HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());

        if (respuesta.statusCode() == 404) {
            return null;
        }
        if (respuesta.statusCode() != 200) {
            throw new IOException("La API respondio con estado " + respuesta.statusCode());
        }
        return respuesta.body();
    }

    public int post(String ruta, String json) throws IOException, InterruptedException {
        String credenciales = Files.readString(ConexionBot.buscarArchivo("credenciales.txt")).trim();
        String basic = Base64.getEncoder()
                .encodeToString(credenciales.getBytes(StandardCharsets.UTF_8));

        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(URL_BASE + ruta))
                .timeout(Duration.ofSeconds(40))
                .header("Content-Type", "application/json")
                .header("Authorization", "Basic " + basic)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        return cliente.send(peticion, HttpResponse.BodyHandlers.ofString()).statusCode();
    }
}
