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

public class PrimerPeticion {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        // Otro ejemplo que usé; https://www.youtube.com
        System.out.print("Introduce una URL (ejemplo -> https://www.google.es): ");
        String teclado = scanner.nextLine().trim();

        URI uri;

        try {
            // Creamos la URI
            uri = new URI(teclado);
            // Creamos el esquema y comprobamos que sea válido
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
        } catch (IllegalArgumentException e) {
            System.err.println("Error: La URL no es válida.");
            return;
        }

        // SI no ha dado error, hacemos la petición.
        try {
            // Creamos el cliente HTTP con un timeout de 4 segundos por si acaso
            HttpClient cliente = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(4))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();

            // Creamos la petición HTTP con un timeout de 4 segundos por si acaso
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(4))
                    .GET()
                    .build();


            // Creamos la petición HTTP con un timeout de 4 segundos por si acaso
            HttpResponse<String> respuesta = cliente.send(
                    peticion,
                    HttpResponse.BodyHandlers.ofString());

            // Establecemos el código de salida, mandamos el significado del código de salida, y mandamos el cuerpo
            int codigo = respuesta.statusCode();
            String cuerpo = respuesta.body();


            // Guardamos el HTML en un archivo si el código es 200, osea, si la petición ha sido exitosa.
            if (codigo >= 200 && codigo < 300) {

                System.out.println("Código de estado: " + codigo);
                System.out.println("Significado: " + "Éxito");
                System.out.println("Número de caracteres del cuerpo: " + cuerpo.length());

                try {
                    Files.writeString(Path.of("pagina.html"), cuerpo, StandardCharsets.UTF_8);
                    System.out.println("HTML guardado correctamente en pagina.html");
                } catch (IOException e) {
                    System.err.println("Error al guardar pagina.html: " + e.getMessage());
                }
            } else if (codigo >= 300 && codigo < 400) {
                System.out.println("Código de estado: " + codigo);
                System.out.println("Significado: Redirección" );
                System.out.println("Número de caracteres del cuerpo: " + cuerpo.length());
            } else if (codigo >= 400 && codigo < 500) {
                System.out.println("Código de estado: " + codigo);
                System.out.println("Significado: Error del cliente");
                System.out.println("Número de caracteres del cuerpo: " + cuerpo.length());
            } else if (codigo >= 500 && codigo < 600) {
                System.out.println("Código de estado: " + codigo);
                System.out.println("Significado: Error del servidor");
                System.out.println("Número de caracteres del cuerpo: " + cuerpo.length());
            }
            // Ahora todos los catch de golpe
        } catch (HttpTimeoutException e) {
            System.err.println("Error: Se agotó el tiempo de espera (4 segundos) al intentar obtener la respuesta.");
        } catch (IllegalArgumentException e) {
            System.err.println("Error: Argumento no válido.");
        }
        catch (IOException e) {
            System.err.println("Error de red o de escritura de fichero: " + e.getMessage());
        } catch (InterruptedException e) {
            System.err.println("Error: La petición fue interrumpida.");
            Thread.currentThread().interrupt();
        }
    }

}