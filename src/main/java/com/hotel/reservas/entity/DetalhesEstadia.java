package com.hotel.reservas.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "DETALHES_ESTADIA")
public class DetalhesEstadia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "numero_quarto", nullable = false)
    private String numeroQuarto;

    @NotNull
    @Min(1)
    @Column(nullable = false)
    private Integer andar;

    @Column(name = "possui_frigobar")
    private boolean possuiFrigobar = false;

    @Column(name = "possui_varanda")
    private boolean possuiVaranda = false;

    private boolean acessibilidade = false;

    @Size(max = 300)
    @Column(name = "observacoes_quarto", length = 300)
    private String observacoesQuarto;

    @OneToOne(mappedBy = "detalhes")
    @JsonBackReference
    private Reserva reserva;



    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroQuarto() { return numeroQuarto; }
    public void setNumeroQuarto(String numeroQuarto) { this.numeroQuarto = numeroQuarto; }

    public Integer getAndar() { return andar; }
    public void setAndar(Integer andar) { this.andar = andar; }

    public boolean isPossuiFrigobar() { return possuiFrigobar; }
    public void setPossuiFrigobar(boolean possuiFrigobar) { this.possuiFrigobar = possuiFrigobar; }

    public boolean isPossuiVaranda() { return possuiVaranda; }
    public void setPossuiVaranda(boolean possuiVaranda) { this.possuiVaranda = possuiVaranda; }

    public boolean isAcessibilidade() { return acessibilidade; }
    public void setAcessibilidade(boolean acessibilidade) { this.acessibilidade = acessibilidade; }

    public String getObservacoesQuarto() { return observacoesQuarto; }
    public void setObservacoesQuarto(String observacoesQuarto) { this.observacoesQuarto = observacoesQuarto; }

    public Reserva getReserva() { return reserva; }
    public void setReserva(Reserva reserva) { this.reserva = reserva; }
}