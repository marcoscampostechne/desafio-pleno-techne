package br.com.techne.msbackend.domain.model;

public enum TurnoTurma {
    MATUTINO,
    VESPERTINO,
    NOTURNO,
    INTEGRAL,
    EAD;

    public static TurnoTurma from(final String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Turno é obrigatório");
        }
        try {
            return TurnoTurma.valueOf(value.trim().toUpperCase());
        } catch (final IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "Turno inválido: " + value
                            + ". Valores permitidos: MATUTINO, VESPERTINO, NOTURNO, INTEGRAL, EAD");
        }
    }
}
