package com.hoopsleague.domain.partido;

/**
 * Estados del ciclo de vida de un partido. {@code FINALIZADO} y {@code SUSPENDIDO}
 * son terminales: desde ellos no hay transición válida.
 */
public enum EstadoPartido {
    PROGRAMADO,
    EN_CURSO,
    FINALIZADO,
    SUSPENDIDO
}
