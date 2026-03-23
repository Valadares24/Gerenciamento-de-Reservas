package com.hotel.reservas.entity;

/**
 * Representa o ciclo de vida de uma reserva.
 *
 * O fluxo permitido é:
 *
 *   PENDENTE ──► CONFIRMADA ──► EM_HOSPEDAGEM ──► CONCLUIDA
 *      │               │
 *      └───────────────┴──────► CANCELADA
 *
 * Qualquer transição fora desse diagrama deve ser rejeitada pelo Service
 * com um erro 409 Conflict.
 */
public enum Status {

    /** Reserva criada, aguardando confirmação do hotel. */
    PENDENTE,

    /** Reserva confirmada, hóspede ainda não realizou check-in. */
    CONFIRMADA,

    /** Hóspede fez check-in e está atualmente no hotel. */
    EM_HOSPEDAGEM,

    /** Hóspede realizou check-out — reserva encerrada com sucesso. */
    CONCLUIDA,

    /** Reserva cancelada — estado terminal, sem volta. */
    CANCELADA
}
