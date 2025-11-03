package com.guilherme.biblioteca.controller;

import com.guilherme.biblioteca.model.Emprestimo;
import com.guilherme.biblioteca.model.ItemBiblioteca;
import com.guilherme.biblioteca.model.Usuario;
import com.guilherme.biblioteca.repository.EmprestimoRepository;
import com.guilherme.biblioteca.repository.UsuarioRepository;
import com.guilherme.biblioteca.service.EmprestimoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/emprestimos")
@RequiredArgsConstructor
public class EmprestimoController {

    private final EmprestimoService emprestimoService;
    private final EmprestimoRepository emprestimoRepository;
    private final UsuarioRepository usuarioRepository;

    @PostMapping
    public ResponseEntity<?> realizarEmprestimo(
            @RequestParam Long usuarioId,
            @RequestParam Long itemId,
            @RequestBody ItemBiblioteca item) {
        try {
            Usuario usuario = usuarioRepository.findById(usuarioId)
                    .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

            item.setId(itemId);
            Emprestimo emprestimo = emprestimoService.realizarEmprestimo(usuario, item);
            return ResponseEntity.status(HttpStatus.CREATED).body(emprestimo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/devolver")
    public ResponseEntity<?> devolverItem(@PathVariable Long id) {
        try {
            Emprestimo emprestimo = emprestimoService.devolverItem(id);
            return ResponseEntity.ok(emprestimo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Emprestimo> listarEmprestimosUsuario(@PathVariable Long usuarioId) {
        return emprestimoService.listarEmprestimosAtivos(usuarioId);
    }

    @GetMapping
    public List<Emprestimo> listarTodos() {
        return emprestimoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Emprestimo> buscar(@PathVariable Long id) {
        return emprestimoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
