package com.guilherme.biblioteca.repository;

import com.guilherme.biblioteca.model.Emprestimo;
import com.guilherme.biblioteca.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {
    List<Emprestimo> findByUsuarioAndStatus(Usuario usuario, Emprestimo.StatusEmprestimo status);

    @Query("SELECT e FROM Emprestimo e WHERE e.usuario = :usuario AND e.status = 'ATIVO'")
    List<Emprestimo> findEmprestimosAtivos(Usuario usuario);

    @Query("SELECT e FROM Emprestimo e WHERE e.status = 'ATIVO' AND e.dataPrevistaDevolucao < CURRENT_DATE")
    List<Emprestimo> findEmprestimosAtrasados();
}
