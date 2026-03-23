package com.hotel.reservas.repository;

import com.hotel.reservas.entity.Reserva;
import com.hotel.reservas.entity.Status;
import com.hotel.reservas.entity.TipoQuarto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByStatus(Status status);

    List<Reserva> findByTipoQuarto(TipoQuarto tipoQuarto);

    List<Reserva> findByDataEntrada(LocalDate dataEntrada);

    List<Reserva> findByDataEntradaBetween(LocalDate inicio, LocalDate fim);

    @Query("SELECT r FROM Reserva r WHERE LOWER(r.nomeHospede) LIKE LOWER(CONCAT('%', :termo, '%')) " +
            "OR LOWER(r.emailHospede) LIKE LOWER(CONCAT('%', :termo, '%'))")
    List<Reserva> buscarPorNomeOuEmail(@Param("termo") String termo);

    @Query("SELECT r FROM Reserva r LEFT JOIN FETCH r.detalhes WHERE r.detalhes IS NOT NULL")
    List<Reserva> findComDetalhes();

    @Query("SELECT r FROM Reserva r WHERE r.detalhes IS NULL")
    List<Reserva> findSemDetalhes();

    @Query("SELECT r FROM Reserva r LEFT JOIN FETCH r.detalhes WHERE r.id = :id")
    java.util.Optional<Reserva> findByIdComDetalhes(@Param("id") Long id);
}