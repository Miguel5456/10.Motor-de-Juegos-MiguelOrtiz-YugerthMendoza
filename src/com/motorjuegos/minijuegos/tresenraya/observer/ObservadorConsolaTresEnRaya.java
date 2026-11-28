
package com.motorjuegos.minijuegos.tresenraya.observer;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ObservadorConsolaTresEnRaya
        implements ObservadorTresEnRaya {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public void actualizar(String evento, String mensaje) {

        String hora = LocalTime.now().format(FORMATO);

        System.out.println(
                "[" + hora + "] [TRES EN RAYA] "
                        + evento + ": " + mensaje
        );
    }
}
