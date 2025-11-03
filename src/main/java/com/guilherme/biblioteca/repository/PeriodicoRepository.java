package com.guilherme.biblioteca.repository;

import com.guilherme.biblioteca.model.Periodico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PeriodicoRepository extends JpaRepository<Periodico, Long> {
    List<Periodico> findByDisponivel(Boolean disponivel);
    List<Periodico> findByTipo(Periodico.TipoPeriodico tipo);
}
