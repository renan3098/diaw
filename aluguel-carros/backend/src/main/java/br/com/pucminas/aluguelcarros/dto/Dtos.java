package br.com.pucminas.aluguelcarros.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Dados recebidos pela API. */
public final class Dtos {

    private Dtos() {}

    public record LoginRequest(@NotBlank String login, @NotBlank String senha) {}

    public record RendimentoRequest(@NotBlank String entidadeEmpregadora, @NotNull BigDecimal valor) {}

    /** Na edição, senha em branco mantém a senha atual. */
    public record ClienteRequest(
            @NotBlank String login,
            String senha,
            @NotBlank String nome,
            String endereco,
            @NotBlank String rg,
            @NotBlank String cpf,
            String profissao,
            @Size(max = 3, message = "máximo de 3 rendimentos") List<@Valid RendimentoRequest> rendimentos) {}

    public record AutomovelRequest(
            @NotBlank String matricula,
            @NotNull Integer ano,
            @NotBlank String marca,
            @NotBlank String modelo,
            @NotBlank String placa) {}

    public record PedidoRequest(@NotNull Long automovelId, @NotNull LocalDate dataInicio, @NotNull LocalDate dataFim) {}

    public record AvaliacaoRequest(@NotNull Boolean aprovado, String parecer) {}
}
