import java.io.*;
import java.net.*;

public class ClienteClavesTCP {
    public static void main(String[] args) {
        final String HOST = "localhost";
        final int PUERTO = 5100;

        try (Socket s = new Socket(HOST, PUERTO);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(
                     s.getOutputStream(), true);
             BufferedReader teclado = new BufferedReader(
                     new InputStreamReader(System.in))) {

            System.out.println("Conectado al servicio de contraseñas.");

            boolean salir = false;
            while (!salir) {
                System.out.println();
                System.out.println("1. Evaluar contraseña");
                System.out.println("2. Generar contraseña");
                System.out.println("3. Salir");
                System.out.print("Elige una opción: ");
                String opcion = teclado.readLine();
                if (opcion == null) break;

                switch (opcion.trim()) {
                    case "1":
                        System.out.print("Introduce la contraseña a evaluar: ");
                        String password = teclado.readLine();
                        out.println("EVALUAR " + password);
                        System.out.println("Fortaleza: " + in.readLine());
                        break;
                    case "2":
                        System.out.print("Introduce la longitud (8-32): ");
                        String longitud = teclado.readLine();
                        out.println("GENERAR " + longitud);
                        System.out.println("Respuesta: " + in.readLine());
                        break;
                    case "3":
                        out.println("FIN");
                        System.out.println("Servidor: " + in.readLine());
                        salir = true;
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}