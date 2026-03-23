package com.hotel.reservas.dto;

import com.hotel.reservas.entity.TipoQuarto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

/**
 * DTO usado no endpoint PUT /api/reservas/{id}.
 *
 * Os campos aqui são exatamente os "editáveis" descritos nas regras de negócio:
 * nomeHospede, emailHospede, telefonHospede, dataEntrada, dataSaida,
 * tipoQuarto e observacoes.
 *
 * Campos protegidos (dataCriacao, dataCheckIn, dataCheckOut, status) estão
 * ausentes intencionalmente — eles não chegam nem a ser desserializados do JSON.
 *
 * Nota: esse DTO é estruturalmente idêntico ao ReservaRequestDTO. Em projetos
 * maiores você poderia criar uma classe base comum com herança, mas para fins
 * didáticos preferimos manter os dois explícitos e independentes.
 */
public class ReservaUpdateDTO {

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
