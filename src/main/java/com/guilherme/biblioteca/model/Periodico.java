package com.guilherme.biblioteca.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@EqualsAndHashCode(callSuper = true)
public class Periodico extends ItemBiblioteca {
    @Enumerated(EnumType.STRING)
    private TipoPeriodico tipo;

    private Integer numeroEdicao;

    @NotBlank(message = "ISSN é obrigatório")
    private String issn;

    public enum TipoPeriodico {
        REVISTA, JORNAL
    }
}
