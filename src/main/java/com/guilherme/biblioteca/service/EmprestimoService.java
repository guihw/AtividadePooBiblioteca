package com.guilherme.biblioteca.service;

import com.guilherme.biblioteca.model.*;
import com.guilherme.biblioteca.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final MultaRepository multaRepository;
    private final UsuarioRepository usuarioRepository;

    @Value("${biblioteca.multa.valor-diario:2.50}")
    private BigDecimal valorMultaDiaria;

    @Value("${biblioteca.emprestimo.dias-devolucao:14}")
    private Integer diasDevolucao;

    @Transactional
    public Emprestimo realizarEmprestimo(Usuario usuario, ItemBiblioteca item) {
        validarEmprestimo(usuario, item);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setUsuario(usuario);
        emprestimo.setItem(item);
        emprestimo.setDataEmprestimo(LocalDate.now());
        emprestimo.setDataPrevistaDevolucao(LocalDate.now().plusDays(diasDevolucao));
        emprestimo.setStatus(Emprestimo.StatusEmprestimo.ATIVO);

        item.setDisponivel(false);

        return emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public Emprestimo devolverItem(Long emprestimoId) {
        Emprestimo emprestimo = emprestimoRepository.findById(emprestimoId)
                .orElseThrow(() -> new RuntimeException("Empréstimo não encontrado"));

        if (emprestimo.getStatus() == Emprestimo.StatusEmprestimo.DEVOLVIDO) {
            throw new RuntimeException("Item já foi devolvido");
        }

        emprestimo.setDataEfetivaDevolucao(LocalDate.now());
        emprestimo.setStatus(Emprestimo.StatusEmprestimo.DEVOLVIDO);
        emprestimo.getItem().setDisponivel(true);

        if (emprestimo.isAtrasado()) {
            gerarMulta(emprestimo);
        }

        return emprestimoRepository.save(emprestimo);
    }

    private void validarEmprestimo(Usuario usuario, ItemBiblioteca item) {
        if (!item.getDisponivel()) {
            throw new RuntimeException("Item não está disponível");
        }

        List<Emprestimo> emprestimosAtivos = emprestimoRepository.findEmprestimosAtivos(usuario);

        if (emprestimosAtivos.size() >= usuario.getLimiteEmprestimos()) {
            throw new RuntimeException("Limite de empréstimos atingido");
        }

        boolean temAtraso = emprestimosAtivos.stream().anyMatch(Emprestimo::isAtrasado);
        if (temAtraso) {
            throw new RuntimeException("Usuário possui itens em atraso");
        }

        List<Multa> multasPendentes = multaRepository.findByUsuarioAndPaga(usuario, false);
        if (!multasPendentes.isEmpty()) {
            throw new RuntimeException("Usuário possui multas pendentes");
        }
    }

    private void gerarMulta(Emprestimo emprestimo) {
        long diasAtraso = emprestimo.getDiasAtraso();

        Multa multa = new Multa();
        multa.setUsuario(emprestimo.getUsuario());
        multa.setEmprestimo(emprestimo);
        multa.setDataGeracao(LocalDate.now());
        multa.setDiasAtraso((int) diasAtraso);
        multa.setValorDiario(valorMultaDiaria);
        multa.setValorTotal(valorMultaDiaria.multiply(BigDecimal.valueOf(diasAtraso)));
        multa.setPaga(false);

        multaRepository.save(multa);
        emprestimo.setStatus(Emprestimo.StatusEmprestimo.ATRASADO);
    }

    @Transactional
    public void atualizarStatusEmprestimos() {
        List<Emprestimo> atrasados = emprestimoRepository.findEmprestimosAtrasados();
        atrasados.forEach(emp -> emp.setStatus(Emprestimo.StatusEmprestimo.ATRASADO));
        emprestimoRepository.saveAll(atrasados);
    }

    public List<Emprestimo> listarEmprestimosAtivos(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        return emprestimoRepository.findEmprestimosAtivos(usuario);
    }
}
