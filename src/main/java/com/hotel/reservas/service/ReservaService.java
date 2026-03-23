package com.hotel.reservas.service;

import com.hotel.reservas.entity.DetalhesEstadia;
import com.hotel.reservas.entity.Reserva;
import com.hotel.reservas.entity.Status;
import com.hotel.reservas.entity.TipoQuarto;
import com.hotel.reservas.exception.RegraDeNegocioException;
import com.hotel.reservas.repository.ReservaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Service
@Transactional
public class ReservaService {

    private final ReservaRepository reservaRepository;

    public ReservaService(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    // =========================================================================
    //  CRUD BÁSICO
    // =========================================================================

    public Reserva criar(Reserva reserva) {
        validarDatas(reserva);
        reserva.setStatus(Status.PENDENTE);
        reserva.setDataCheckIn(null);
        reserva.setDataCheckOut(null);
        reserva.setDetalhes(null);
        return reservaRepository.save(reserva);
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarTodas() {
        return reservaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Reserva buscarPorId(Long id) {
        return reservaRepository.findByIdComDetalhes(id)
                .orElseThrow(() -> new EntityNotFoundException("Reserva não encontrada com id: " + id));
    }

    public Reserva atualizar(Long id, Reserva dados) {
        Reserva reserva = buscarPorId(id);
        validarDatas(dados);

        reserva.setNomeHospede(dados.getNomeHospede());
        reserva.setEmailHospede(dados.getEmailHospede());
        reserva.setDataEntrada(dados.getDataEntrada());
        reserva.setDataSaida(dados.getDataSaida());
        reserva.setTipoQuarto(dados.getTipoquarto());
        reserva.setObservacoes(dados.getObservacoes());
        // Campos protegidos: dataCriacao, dataCheckIn, dataCheckOut, status — NÃO alterados

        return reservaRepository.save(reserva);
    }

    public void deletar(Long id) {
        Reserva reserva = buscarPorId(id);
        if (reserva.getStatus() == Status.EM_HOSPEDAGEM) {
            throw new RegraDeNegocioException("Não é possível deletar reserva com status EM_HOSPEDAGEM.");
        }
        reservaRepository.delete(reserva);
    }

    // ============ Transições de Status ============

    public Reserva confirmar(Long id) {
        Reserva reserva = buscarPorId(id);
        if (reserva.getStatus() != Status.PENDENTE) {
            throw new RegraDeNegocioException("Apenas reservas PENDENTES podem ser confirmadas. Status atual: " + reserva.getStatus());
        }
        reserva.setStatus(Status.CONFIRMADA);
        return reservaRepository.save(reserva);
    }

    public Reserva checkIn(Long id) {
        Reserva reserva = buscarPorId(id);
        if (reserva.getStatus() != Status.CONFIRMADA) {
            throw new RegraDeNegocioException("Check-in só é permitido para reservas CONFIRMADAS. Status atual: " + reserva.getStatus());
        }
        if (LocalDate.now().isBefore(reserva.getDataEntrada())) {
            throw new RegraDeNegocioException("Check-in não permitido antes da data de entrada prevista.");
        }
        reserva.setStatus(Status.EM_HOSPEDAGEM);
        reserva.setDataCheckIn(LocalDateTime.now());
        return reservaRepository.save(reserva);
    }

    public Reserva checkOut(Long id) {
        Reserva reserva = buscarPorId(id);
        if (reserva.getStatus() != Status.EM_HOSPEDAGEM) {
            throw new RegraDeNegocioException("Check-out só é permitido para reservas EM_HOSPEDAGEM. Status atual: " + reserva.getStatus());
        }
        reserva.setStatus(Status.CONCLUIDA);
        reserva.setDataCheckOut(LocalDateTime.now());
        return reservaRepository.save(reserva);
    }

    public Reserva cancelar(Long id) {
        Reserva reserva = buscarPorId(id);
        if (reserva.getStatus() != Status.PENDENTE && reserva.getStatus() != Status.CONFIRMADA) {
            throw new RegraDeNegocioException("Apenas reservas PENDENTES ou CONFIRMADAS podem ser canceladas. Status atual: " + reserva.getStatus());
        }
        reserva.setStatus(Status.CANCELADA);
        return reservaRepository.save(reserva);
    }

    public Reserva alterarTipoQuarto(Long id, TipoQuarto tipoQuarto) {
        Reserva reserva = buscarPorId(id);
        reserva.setTipoQuarto(tipoQuarto);
        return reservaRepository.save(reserva);
    }

    // ============ Consultas ============

    @Transactional(readOnly = true)
    public List<Reserva> listarPorStatus(Status status) {
        return reservaRepository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarPorTipoQuarto(TipoQuarto tipoQuarto) {
        return reservaRepository.findByTipoQuarto(tipoQuarto);
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarCheckInsHoje() {
        return reservaRepository.findByDataEntrada(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarProximas(int dias) {
        LocalDate hoje = LocalDate.now();
        return reservaRepository.findByDataEntradaBetween(hoje, hoje.plusDays(dias));
    }

    @Transactional(readOnly = true)
    public List<Reserva> buscar(String termo) {
        return reservaRepository.buscarPorNomeOuEmail(termo);
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarComDetalhes() {
        return reservaRepository.findComDetalhes();
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarSemDetalhes() {
        return reservaRepository.findSemDetalhes();
    }

    // ============ DetalhesEstadia ============

    public Reserva adicionarDetalhes(Long reservaId, DetalhesEstadia detalhes) {
        Reserva reserva = buscarPorId(reservaId);

        if (reserva.getStatus() == Status.CANCELADA || reserva.getStatus() == Status.CONCLUIDA) {
            throw new RegraDeNegocioException("Não é possível adicionar detalhes a uma reserva com status " + reserva.getStatus());
        }
        if (reserva.getDetalhes() != null) {
            throw new RegraDeNegocioException("Esta reserva já possui DetalhesEstadia vinculados. Use PUT para atualizar.");
        }

        // Sincronização bidirecional — mantém ambos os lados do grafo consistentes
        reserva.setDetalhes(detalhes);
        detalhes.setReserva(reserva);

        return reservaRepository.save(reserva);
    }

    @Transactional(readOnly = true)
    public DetalhesEstadia buscarDetalhes(Long reservaId) {
        Reserva reserva = buscarPorId(reservaId);
        if (reserva.getDetalhes() == null) {
            throw new EntityNotFoundException("Reserva " + reservaId + " não possui DetalhesEstadia vinculados.");
        }
        return reserva.getDetalhes();
    }

    public Reserva atualizarDetalhes(Long reservaId, DetalhesEstadia dadosDetalhes) {
        Reserva reserva = buscarPorId(reservaId);
        if (reserva.getDetalhes() == null) {
            throw new EntityNotFoundException("Reserva " + reservaId + " não possui DetalhesEstadia para atualizar.");
        }
        DetalhesEstadia detalhes = reserva.getDetalhes();
        detalhes.setNumeroQuarto(dadosDetalhes.getNumeroQuarto());
        detalhes.setAndar(dadosDetalhes.getAndar());
        detalhes.setPossuiFrigobar(dadosDetalhes.isPossuiFrigobar());
        detalhes.setPossuiVaranda(dadosDetalhes.isPossuiVaranda());
        detalhes.setAcessibilidade(dadosDetalhes.isAcessibilidade());
        detalhes.setObservacoesQuarto(dadosDetalhes.getObservacoesQuarto());
        return reservaRepository.save(reserva);
    }

    public void removerDetalhes(Long reservaId) {
        Reserva reserva = buscarPorId(reservaId);
        if (reserva.getDetalhes() == null) {
            throw new EntityNotFoundException("Reserva " + reservaId + " não possui DetalhesEstadia para remover.");
        }
        // orphanRemoval = true garante a exclusão automática no banco
        reserva.setDetalhes(null);
        reservaRepository.save(reserva);
    }

    // ============ Validações Internas ============

    private void validarDatas(Reserva reserva) {
        LocalDate hoje = LocalDate.now();
        if (reserva.getDataEntrada().isBefore(hoje)) {
            throw new RegraDeNegocioException("A data de entrada deve ser igual ou posterior à data atual.");
        }
        if (!reserva.getDataSaida().isAfter(reserva.getDataEntrada())) {
            throw new RegraDeNegocioException("A data de saída deve ser posterior à data de entrada.");
        }
    }
}
