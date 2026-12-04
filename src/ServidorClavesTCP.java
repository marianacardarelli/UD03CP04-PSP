import java.io.*;
import java.net.*;
import java.security.SecureRandom;

public class ServidorClavesTCP {

    private static final String CARACTERES =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    public static void main(String[] args) {
        final int PUERTO = 5100;

        try (ServerSocket ss = new ServerSocket(PUERTO)) {
            System.out.println("ServidorClavesTCP escuchando en el puerto " + PUERTO + "...");

            // Un cliente por turno: hasta que no termina uno, no se acepta el siguiente
            while (true) {
                try (Socket s = ss.accept();
                     BufferedReader in = new BufferedReader(
                             new InputStreamReader(s.getInputStream()));
                     PrintWriter out = new PrintWriter(
                             s.getOutputStream(), true)) {

                    System.out.println("Cliente conectado desde " + s.getInetAddress().getHostAddress());

                    String linea;
                    while ((linea = in.readLine()) != null) {
                        if (linea.equals("FIN")) {
                            out.println("ADIOS");
                            break;
                        }

                        // Separamos el comando del parámetro: "EVALUAR clave" -> ["EVALUAR", "clave"]
                        String[] partes = linea.split(" ", 2);
                        String comando = partes[0].toUpperCase();
                        String parametro = partes.length > 1 ? partes[1] : "";

                        String respuesta;
                        switch (comando) {
                            case "EVALUAR":
                                respuesta = parametro.isEmpty() ? "ERROR_PARAMETRO" : evaluar(parametro);
                                break;
                            case "GENERAR":
                                respuesta = generar(parametro.trim());
                                break;
                            default:
                                respuesta = "ERROR_COMANDO";
                        }
                        out.println(respuesta);
                    }
                    System.out.println("Cliente desconectado.");
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // FUERTE: >= 8 caracteres, con mayúscula, minúscula y dígito
    // MEDIA: >= 6 caracteres. DEBIL: el resto
    private static String evaluar(String password) {
        boolean mayuscula = false;
        boolean minuscula = false;
        boolean digito = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) mayuscula = true;
            else if (Character.isLowerCase(c)) minuscula = true;
            else if (Character.isDigit(c)) digito = true;
        }

        if (password.length() >= 8 && mayuscula && minuscula && digito) {
            return "FUERTE";
        } else if (password.length() >= 6) {
            return "MEDIA";
        } else {
            return "DEBIL";
        }
    }

    // Contraseña alfanumérica aleatoria de la longitud indicada (8 a 32)
    private static String generar(String textoLongitud) {
        int longitud;
        try {
            longitud = Integer.parseInt(textoLongitud);
        } catch (NumberFormatException e) {
            return "ERROR_PARAMETRO";
        }

        if (longitud < 8 || longitud > 32) {
            return "ERROR_PARAMETRO";
        }

        SecureRandom azar = new SecureRandom();
        StringBuilder clave = new StringBuilder();
        for (int i = 0; i < longitud; i++) {
            clave.append(CARACTERES.charAt(azar.nextInt(CARACTERES.length())));
        }
        return clave.toString();
    }
}
