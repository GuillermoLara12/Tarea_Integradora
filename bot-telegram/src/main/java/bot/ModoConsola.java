package bot;

import java.util.Scanner;

public class ModoConsola {
    public static void main(String[] args) {
        LogicaBot logica = new LogicaBot();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Bot en modo consola. Escribe 'hola' para empezar y 'salir' para terminar.");
        String mensaje = "";
        while (!mensaje.equalsIgnoreCase("salir")) {
            System.out.print("Tú: ");
            mensaje = scanner.nextLine();
            if (!mensaje.equalsIgnoreCase("salir")) {
                System.out.println("Bot: " + logica.responder(mensaje));
            }
        }
        System.out.println("Bot apagado.");
        scanner.close();
    }
}
