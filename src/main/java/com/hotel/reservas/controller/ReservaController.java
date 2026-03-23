package com.hotel.reservas.controller;

import com.hotel.reservas.entity.DetalhesEstadia;
import com.hotel.reservas.entity.Reserva;
import com.hotel.reservas.entity.Status;
import com.hotel.reservas.entity.TipoQuarto;
import com.hotel.reservas.entity.Status;
import com.hotel.reservas.entity.TipoQuarto;
import com.hotel.reservas.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    // ============ CRUD Básico ============

    @PostMapping
    public ResponseEntity<Reserva> criar(@Valid @RequestBody Reserva reserva) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.criar(reserva));
    }

    @GetMapping
    public ResponseEntity<List<Reserva>> listarTodas() {
        return ResponseEntity.ok(reservaService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reserva> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reserva> atualizar(@PathVariable Long id,
                                             @Valid @RequestBody Reserva dados) {
        return ResponseEntity.ok(reservaService.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        reservaService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    // ============ Transições de Status ============

    @PatchMapping("/{id}/confirmar")
    public ResponseEntity<Reserva> confirmar(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.confirmar(id));
    }

    @PatchMapping("/{id}/checkin")
    public ResponseEntity<Reserva> checkIn(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.checkIn(id));
    }

    @PatchMapping("/{id}/checkout")
    public ResponseEntity<Reserva> checkOut(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.checkOut(id));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Reserva> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.cancelar(id));
    }

    @PatchMapping("/{id}/tipo/{tipoQuarto}")
    public ResponseEntity<Reserva> alterarTipoQuarto(@PathVariable Long id,
                                                     @PathVariable TipoQuarto tipoQuarto) {
        return ResponseEntity.ok(reservaService.alterarTipoQuarto(id, tipoQuarto));
    }

    // ============ Consultas ============

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Reserva>> listarPorStatus(@PathVariable Status status) {
        return ResponseEntity.ok(reservaService.listarPorStatus(status));
    }

    @GetMapping("/tipo/{tipoQuarto}")
    public ResponseEntity<List<Reserva>> listarPorTipo(@PathVariable TipoQuarto tipoQuarto) {
        return ResponseEntity.ok(reservaService.listarPorTipoQuarto(tipoQuarto));
    }

    @GetMapping("/hoje")
    public ResponseEntity<List<Reserva>> checkInsHoje() {
        return ResponseEntity.ok(reservaService.listarCheckInsHoje());
    }

    @GetMapping("/proximas")
    public ResponseEntity<List<Reserva>> proximas(@RequestParam(defaultValue = "7") int dias) {
        return ResponseEntity.ok(reservaService.listarProximas(dias));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Reserva>> buscar(@RequestParam String termo) {
        return ResponseEntity.ok(reservaService.buscar(termo));
    }

    @GetMapping("/com-detalhes")
    public ResponseEntity<List<Reserva>> comDetalhes() {
        return ResponseEntity.ok(reservaService.listarComDetalhes());
    }

    @GetMapping("/sem-detalhes")
    public ResponseEntity<List<Reserva>> semDetalhes() {
        return ResponseEntity.ok(reservaService.listarSemDetalhes());
    }

    // ============ DetalhesEstadia ============

    @PostMapping("/{id}/detalhes")
    public ResponseEntity<Reserva> adicionarDetalhes(@PathVariable Long id,
                                                     @Valid @RequestBody DetalhesEstadia detalhes) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.adicionarDetalhes(id, detalhes));
    }

    @GetMapping("/{id}/detalhes")
    public ResponseEntity<DetalhesEstadia> buscarDetalhes(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.buscarDetalhes(id));
    }

    @PutMapping("/{id}/detalhes")
    public ResponseEntity<Reserva> atualizarDetalhes(@PathVariable Long id,
                                                     @Valid @RequestBody DetalhesEstadia detalhes) {
        return ResponseEntity.ok(reservaService.atualizarDetalhes(id, detalhes));
    }

    @DeleteMapping("/{id}/detalhes")
    public ResponseEntity<Void> removerDetalhes(@PathVariable Long id) {
        reservaService.removerDetalhes(id);
        return ResponseEntity.noContent().build();
    }
}