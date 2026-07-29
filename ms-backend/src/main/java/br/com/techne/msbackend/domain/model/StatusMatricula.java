package br.com.techne.msbackend.domain.model;

public enum StatusMatricula {
    PENDENTE,
    CONFIRMADA,
    CANCELADA;

    public static StatusMatricula from(final String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Status da matrícula é obrigatório");
        }
        try {
            return StatusMatricula.valueOf(value.trim().toUpperCase());
        } catch (final IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "Status inválido: " + value
                            + ". Valores permitidos: PENDENTE, CONFIRMADA, CANCELADA");
        }
    }
}
