package com.guilherme.biblioteca.service;

import com.guilherme.biblioteca.model.Multa;
import com.guilherme.biblioteca.model.Usuario;
import com.guilherme.biblioteca.repository.MultaRepository;
import com.guilherme.biblioteca.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MultaService {

    private final MultaRepository multaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public Multa pagarMulta(Long multaId) {
        Multa multa = multaRepository.findById(multaId)
                .orElseThrow(() -> new RuntimeException("Multa não encontrada"));

        if (multa.getPaga()) {
            throw new RuntimeException("Multa já foi paga");
        }

        multa.setPaga(true);
        multa.setDataPagamento(LocalDate.now());

        return multaRepository.save(multa);
    }

    public List<Multa> listarMultasPendentes(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        return multaRepository.findByUsuarioAndPaga(usuario, false);
    }

    public List<Multa> listarTodasMultas(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        return multaRepository.findByUsuario(usuario);
    }
}
