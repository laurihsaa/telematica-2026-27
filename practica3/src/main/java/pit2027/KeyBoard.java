package pit2027;

import java.util.Scanner;

/** Lectura compartida de consola; un único Scanner evita envolver System.in varias veces. */
public final class KeyBoard {
    private static final Scanner SCANNER = new Scanner(System.in);

    private KeyBoard() {
    }

    public static int readInt() {
        String value = SCANNER.nextLine().trim();
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            // En una consola el usuario puede corregir la entrada, así que se informa y se continúa.
            // En una API no interactiva convendría propagar la excepción al llamante.
            System.out.println("Introduzca un número entero válido.");
            // MAX_VALUE actúa como selección fuera de rango; lanzar aquí obligaría a cada menú
            // a capturar NumberFormatException por separado.
            return Integer.MAX_VALUE;
        }
    }

    public static char readChar() {
        String value = SCANNER.nextLine();
        if (value.isEmpty()) {
            // Se usa un carácter centinela para que el menú trate la entrada vacía como inválida;
            // devolver espacio sería menos claro porque podría confundirse con una opción real.
            return Character.MAX_VALUE;
        }
        return value.charAt(0);
    }

    public static String readString() {
        return SCANNER.nextLine();
    }
}
