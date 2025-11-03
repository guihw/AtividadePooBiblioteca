package com.guilherme.biblioteca.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
public class Emprestimo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "item_id", nullable = false)
    private ItemBiblioteca item;

    private LocalDate dataEmprestimo;

    private LocalDate dataPrevistaDevolucao;

    private LocalDate dataEfetivaDevolucao;

    @Enumerated(EnumType.STRING)
    private StatusEmprestimo status = StatusEmprestimo.ATIVO;

    public enum StatusEmprestimo {
        ATIVO, DEVOLVIDO, ATRASADO
    }

    public boolean isAtrasado() {
        if (status == StatusEmprestimo.DEVOLVIDO) {
            return false;
        }
        return LocalDate.now().isAfter(dataPrevistaDevolucao);
    }

    public long getDiasAtraso() {
        if (!isAtrasado()) {
            return 0;
        }
        LocalDate dataReferencia = dataEfetivaDevolucao != null ?
                dataEfetivaDevolucao : LocalDate.now();
        return java.time.temporal.ChronoUnit.DAYS.between(
                dataPrevistaDevolucao, dataReferencia);
    }
}
