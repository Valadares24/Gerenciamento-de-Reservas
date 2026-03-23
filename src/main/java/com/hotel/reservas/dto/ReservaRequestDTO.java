package com.hotel.reservas.dto;

import com.hotel.reservas.entity.TipoQuarto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) usado exclusivamente na criação de uma reserva (POST).
 *
 * Por que usar um DTO em vez de expor a entidade diretamente?
 *
 * A entidade Reserva possui campos como "status", "dataCriacao", "dataCheckIn" e
 * "dataCheckOut" que são controlados exclusivamente pelo servidor. Se expuséssemos
 * a entidade diretamente no Controller, um cliente mal-intencionado (ou apenas
 * descuidado) poderia enviar JSON com status=CONCLUIDA logo na criação, ou com
 * uma dataCriacao do passado.
 *
 * O DTO é um "contrato de entrada" que declara exatamente quais campos o cliente
 * está autorizado a enviar — nada mais, nada menos.
 */
public class ReservaRequestDTO {

    @NotBlank(message = "O nome do hóspede é obrigatório.")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
    private String nomeHospede;

    @NotBlank(message = "O e-mail do hóspede é obrigatório.")
    @Email(message = "Informe um e-mail válido.")
    private String emailHospede;

    @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres.")
    private String telefonHospede;

    @NotNull(message = "A data de entrada é obrigatória.")
    @FutureOrPresent(message = "A data de entrada deve ser hoje ou uma data futura.")
    private LocalDate dataEntrada;

    @NotNull(message = "A data de saída é obrigatória.")
    private LocalDate dataSaida;

    @NotNull(message = "O tipo de quarto é obrigatório.")
    private TipoQuarto tipoquarto;

    @Size(max = 500, message = "As observações devem ter no máximo 500 caracteres.")
    private String observacoes;

    // ── Getters e Setters ─────────────────────────────────────────────────────

    public String getNomeHospede() { return nomeHospede; }
    public void setNomeHospede(String nomeHospede) { this.nomeHospede = nomeHospede; }

    public String getEmailHospede() { return emailHospede; }
    public void setEmailHospede(String emailHospede) { this.emailHospede = emailHospede; }

    public String getTelefonHospede() { return telefonHospede; }
    public void setTelefonHospede(String telefonHospede) { this.telefonHospede = telefonHospede; }

    public LocalDate getDataEntrada() { return dataEntrada; }
    public void setDataEntrada(LocalDate dataEntrada) { this.dataEntrada = dataEntrada; }

    public LocalDate getDataSaida() { return dataSaida; }
    public void setDataSaida(LocalDate dataSaida) { this.dataSaida = dataSaida; }

    public TipoQuarto getTipoquarto() { return tipoquarto; }
    public void setTipoquarto(TipoQuarto tipoquarto) { this.tipoquarto = tipoquarto; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
}
