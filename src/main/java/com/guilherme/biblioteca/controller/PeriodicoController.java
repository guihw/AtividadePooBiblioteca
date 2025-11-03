package com.guilherme.biblioteca.controller;

import com.guilherme.biblioteca.model.Periodico;
import com.guilherme.biblioteca.repository.PeriodicoRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/periodicos")
@RequiredArgsConstructor
public class PeriodicoController {

    private final PeriodicoRepository periodicoRepository;

    @PostMapping
    public ResponseEntity<Periodico> criar(@Valid @RequestBody Periodico periodico) {
        return ResponseEntity.status(HttpStatus.CREATED).body(periodicoRepository.save(periodico));
    }

    @GetMapping
    public List<Periodico> listar() {
        return periodicoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Periodico> buscar(@PathVariable Long id) {
        return periodicoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/disponiveis")
    public List<Periodico> listarDisponiveis() {
        return periodicoRepository.findByDisponivel(true);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Periodico> atualizar(@PathVariable Long id, @Valid @RequestBody Periodico periodico) {
        return periodicoRepository.findById(id)
                .map(existente -> {
                    periodico.setId(id);
                    return ResponseEntity.ok(periodicoRepository.save(periodico));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!periodicoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        periodicoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
