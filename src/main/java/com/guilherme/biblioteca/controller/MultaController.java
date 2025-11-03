package com.guilherme.biblioteca.controller;

import com.guilherme.biblioteca.model.Multa;
import com.guilherme.biblioteca.service.MultaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/multas")
@RequiredArgsConstructor
public class MultaController {

    private final MultaService multaService;

    @PutMapping("/{id}/pagar")
    public ResponseEntity<?> pagarMulta(@PathVariable Long id) {
        try {
            Multa multa = multaService.pagarMulta(id);
            return ResponseEntity.ok(multa);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/usuario/{usuarioId}/pendentes")
    public List<Multa> listarMultasPendentes(@PathVariable Long usuarioId) {
        return multaService.listarMultasPendentes(usuarioId);
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Multa> listarTodasMultas(@PathVariable Long usuarioId) {
        return multaService.listarTodasMultas(usuarioId);
    }
}
