package com.guilherme.biblioteca.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
public class Multa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "emprestimo_id", nullable = false)
    private Emprestimo emprestimo;

    private LocalDate dataGeracao;

    private Integer diasAtraso;

    private BigDecimal valorDiario;

    private BigDecimal valorTotal;

    private Boolean paga = false;

    private LocalDate dataPagamento;
}

