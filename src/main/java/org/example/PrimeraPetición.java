package org.example;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Scanner;

public class PrimeraPeticion {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        System.out.print("Introduce una URL (ej. https://www.google.es): ");
        String teclado = scanner.nextLine().trim();

        URI uri;
        try {
            uri = new URI(url);
            String esquema = uri.getScheme();
            if (esquema == null
                    || !(esquema.equalsIgnoreCase("http") || esquema.equalsIgnoreCase("https"))
                    || uri.getHost() == null) {
                System.err.println("Error: URL no válida. Debe incluir http:// o https:// y un servidor.");
                return;
            }
        } catch (URISyntaxException e) {
            System.err.println("Error: La URL no tiene un formato válido.");
            return;
        }

        try {
            HttpClient cliente = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(4))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();

            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(4))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(
                    peticion,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            int codigo = respuesta.statusCode();
            String cuerpo = respuesta.body();

            System.out.println("Código de estado: " + codigo);
            System.out.println("Significado: " + interpretarCodigo(codigo));
            System.out.println("Número de caracteres del cuerpo: " + cuerpo.length());

            if (codigo == 200) {
                try {
                    Files.writeString(Path.of("pagina.html"), cuerpo, StandardCharsets.UTF_8);
                    System.out.println("HTML guardado correctamente en pagina.html");
                } catch (IOException e) {
                    System.err.println("Error al guardar pagina.html: " + e.getMessage());
                }
            }
        } catch (HttpTimeoutException e) {
            System.err.println("Error: La petición superó el límite de 4 segundos.");
        } catch (IOException e) {
            System.err.println("Error de conexión: No se pudo obtener respuesta del servidor.");
        } catch (InterruptedException e) {
            System.err.println("Error: La petición fue interrumpida.");
            Thread.currentThread().interrupt();
        } catch (IllegalArgumentException e) {
            System.err.println("Error: No se pudo crear una petición válida para esa URL.");
        }
    }


    private static String interpretarCodigo(int codigo) {
        if (codigo >= 200 && codigo < 300) {
            return "Éxito";
        } else if (codigo >= 300 && codigo < 400) {
            return "Redirección";
        } else if (codigo >= 400 && codigo < 500) {
            return "Error del cliente";
        } else if (codigo >= 500 && codigo < 600) {
            return "Error del servidor";
        }
        return "Código no estándar";
    }

}