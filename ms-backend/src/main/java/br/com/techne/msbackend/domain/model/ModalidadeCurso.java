package br.com.techne.msbackend.domain.model;

public enum ModalidadeCurso {
    PRESENCIAL,
    HIBRIDO,
    EAD;

    public static ModalidadeCurso from(final String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Modalidade é obrigatória");
        }
        try {
            return ModalidadeCurso.valueOf(value.trim().toUpperCase());
        } catch (final IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "Modalidade inválida: " + value + ". Valores permitidos: PRESENCIAL, HIBRIDO, EAD");
        }
    }
}
