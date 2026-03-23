package com.hotel.reservas.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidade JPA que mapeia a tabela RESERVA no banco H2.
 *
 * Conceito importante: as anotações de validação Bean Validation (@NotBlank,
 * @Size, @Email etc.) atuam em dois momentos distintos:
 *   1. Quando o Controller recebe um JSON e usa @Valid — validação da entrada HTTP.
 *   2. Opcionalmente, antes de o Hibernate persistir — mas o ponto principal é (1).
 *
 * Os campos dataCheckIn, dataCheckOut e dataCriacao NÃO recebem validações de
 * entrada porque são preenchidos internamente pelo Service, nunca pelo cliente.
 */
@Entity
@Table(name = "reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Dados do hóspede ────────────────────────────────────────────────────

    @NotBlank(message = "O nome do hóspede é obrigatório.")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
    @Column(nullable = false, length = 100)
    private String nomeHospede;

    @NotBlank(message = "O e-mail do hóspede é obrigatório.")
    @Email(message = "Informe um e-mail válido.")
    @Column(nullable = false, length = 150)
    private String emailHospede;

    // telefonHospede é opcional (pode ser nulo), por isso sem @NotBlank
    @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres.")
    @Column(length = 20)
    private String telefonHospede;

    // ── Datas da estadia ────────────────────────────────────────────────────

    /**
     * Data de entrada prevista.
     * A anotação @FutureOrPresent garante que o cliente não envie datas passadas.
     * Restrição adicional (dataSaida > dataEntrada) é verificada no Service.
     */
    @NotNull(message = "A data de entrada é obrigatória.")
    @FutureOrPresent(message = "A data de entrada deve ser hoje ou uma data futura.")
    @Column(nullable = false)
    private LocalDate dataEntrada;

    @NotNull(message = "A data de saída é obrigatória.")
    @Column(nullable = false)
    private LocalDate dataSaida;

    // ── Datas de controle (preenchidas pelo sistema) ─────────────────────────

    /** Preenchida automaticamente pelo endpoint /checkin. */
    @Column
    private LocalDateTime dataCheckIn;

    /** Preenchida automaticamente pelo endpoint /checkout. */
    @Column
    private LocalDateTime dataCheckOut;

    /**
     * Preenchida automaticamente no momento da criação.
     * Nunca deve ser alterada após a criação — o Service garante isso.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    // ── Tipo e status ────────────────────────────────────────────────────────

    /**
     * @Enumerated(STRING) persiste o nome do enum ("SUITE") em vez do índice (2).
     * Isso é importante: se você reordenar os valores do enum, os dados no banco
     * não ficam corrompidos — ao contrário do que aconteceria com EnumType.ORDINAL.
     */
    @NotNull(message = "O tipo de quarto é obrigatório.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoQuarto tipoquarto;

    @NotNull(message = "O status é obrigatório.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDENTE;

    // ── Informações extras ────────────────────────────────────────────────────

    @Size(max = 500, message = "As observações devem ter no máximo 500 caracteres.")
    @Column(length = 500)
    private String observacoes;


 //Fase 2 com lazy call(preciso entender melhor esse conteúdo/conceito)

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "detalhes_id", unique = true)
    @JsonManagedReference
    private DetalhesEstadia detalhes;

    @PrePersist
    protected void onCreate() {
        this.dataCriacao = LocalDateTime.now();
        if (this.status == null) {
            this.status = Status.PENDENTE;
        }
    }

    // ── Construtores ─────────────────────────────────────────────────────────


    public Reserva() {}

    // ── Getters e Setters ─────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public LocalDateTime getDataCheckIn() { return dataCheckIn; }
    public void setDataCheckIn(LocalDateTime dataCheckIn) { this.dataCheckIn = dataCheckIn; }

    public LocalDateTime getDataCheckOut() { return dataCheckOut; }
    public void setDataCheckOut(LocalDateTime dataCheckOut) { this.dataCheckOut = dataCheckOut; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }

    public TipoQuarto getTipoquarto() { return tipoquarto; }
    public void setTipoquarto(TipoQuarto tipoquarto) { this.tipoquarto = tipoquarto; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public DetalhesEstadia getDetalhes() { return detalhes; }
    public void setDetalhes(DetalhesEstadia detalhes) {
        this.detalhes = detalhes;
    }

    public void setTipoQuarto(TipoQuarto tipoQuarto) {
    }
}
