import java.io.IOException;
import java.net.URI;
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
        Scanner teclado = new Scanner(System.in);

        System.out.println("Introduce una url (ej.https://google.com): ");
        String entrada = teclado.nextLine().trim();
        if (entrada.isBlank()) {
            entrada = "https://google.com";
        }

        try {
            HttpClient cliente = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(4))
                    .build();

            HttpRequest peticion = HttpRequest.newBuilder() // 2. la petición
                    .uri(URI.create(entrada))
                    .timeout(Duration.ofSeconds(4))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,
                    HttpResponse.BodyHandlers.ofString()); // 3. enviar: BLOQUEA
            int codigo = respuesta.statusCode();
            switch (codigo / 100) {
                case 2:
                    System.out.println("Código: " + respuesta.statusCode() + " Éxito");
                    Files.writeString(Path.of("pagina.html"), respuesta.body());
                    System.out.println("Archivo guardado con exito");
                    break;
                case 3:
                    System.out.println("Código: " + respuesta.statusCode() + " Redireccion");
                    break;
                case 4:
                    System.out.println("Código: " + respuesta.statusCode() + " Error del cliente");
                    break;
                case 5:
                    System.out.println("Código: " + respuesta.statusCode() + " Error del servidor");
                    break;
            }
            int numCaracteres = respuesta.body().length();
            System.out.println(respuesta.body());
            System.out.println("Numero de caracteres de la respuesta: " + numCaracteres);

        } catch (IllegalArgumentException e) {
            System.err.println("La URL introducida no es válida. Asegurate de incluir http:// o https://");
        } catch (HttpTimeoutException e) {
            System.err.println("Se agotó el tiempo de espera del servidor");
        } catch (IOException e) {
            System.err.println("Error de red: " + e.getMessage());
        } catch (InterruptedException e) {
            System.err.println("Petición interrumpida");
        }
    }
}