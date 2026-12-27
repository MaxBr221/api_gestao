package com.MaxBr221.GitHub.ai.tools;

import com.MaxBr221.GitHub.dtos.entitysDTO.RelatorioResponseDTO;
import com.MaxBr221.GitHub.model.Despesa;
import com.MaxBr221.GitHub.repository.DespesaRepository;
import com.MaxBr221.GitHub.service.RelatorioService;
import com.MaxBr221.GitHub.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RelatorioTools {
    private static final DateTimeFormatter BR_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RelatorioService relatorioService;
    private final DespesaRepository despesaRepository;

    public record ResumoDespesasPeriodoDTO(
            BigDecimal totalDespesas,
            int quantidadeDespesas,
            String principalCategoria
    ) {}

    @Tool(
            name = "consultar_faturamento",
            description = """
            Consulta o faturamento da barbearia em um período específico.
            Retorna o valor total faturado, a quantidade de atendimentos
            e o serviço mais realizado no período.
            Utilize esta ferramenta sempre que o usuário perguntar
            sobre faturamento, serviços realizados ou desempenho de um período.
            """
    )
    public RelatorioResponseDTO relatorioPorPeriodo(
            @ToolParam(description = "Data inicial no formato YYYY-MM-DD") String inicio,
            @ToolParam(description = "Data final no formato YYYY-MM-DD") String fim
    ) {
        LocalDate dataInicio = parseDate(inicio);
        LocalDate dataFim = parseDate(fim);
        if (dataInicio.isAfter(dataFim)) {
            LocalDate tmp = dataInicio;
            dataInicio = dataFim;
            dataFim = tmp;
        }
        return relatorioService.relatorioPorPeriodo(dataInicio, dataFim);
    }

    @Tool(
            name = "consultar_despesas",
            description = """
            Consulta o total de despesas da barbearia em um período específico.
            Retorna o valor total de despesas, a quantidade de registros e a categoria da primeira despesa encontrada.
            Utilize esta ferramenta quando o usuário perguntar sobre despesas, gastos, custos ou desempenho financeiro geral.
            """
    )
    public ResumoDespesasPeriodoDTO consultarDespesasPorPeriodo(
            @ToolParam(description = "Data inicial no formato YYYY-MM-DD") String inicio,
            @ToolParam(description = "Data final no formato YYYY-MM-DD") String fim
    ) {
        LocalDate dataInicio = parseDate(inicio);
        LocalDate dataFim = parseDate(fim);
        if (dataInicio.isAfter(dataFim)) {
            LocalDate tmp = dataInicio;
            dataInicio = dataFim;
            dataFim = tmp;
        }

        List<Despesa> despesas = despesaRepository.findByDataBetweenAndProprietarioId(
                dataInicio,
                dataFim,
                TenantContext.getTenantId()
        );

        BigDecimal total = despesas.stream()
                .map(Despesa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String categoria = despesas.isEmpty() ? null : despesas.get(0).getCategoria().name();
        return new ResumoDespesasPeriodoDTO(total, despesas.size(), categoria);
    }

    private LocalDate parseDate(String raw) {
        String value = raw == null ? "" : raw.trim();
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            return LocalDate.parse(value, BR_DATE);
        }
    }
}
