package com.MaxBr221.GitHub.ai.tools;

import com.MaxBr221.GitHub.dtos.entitysDTO.RelatorioResponseDTO;
import com.MaxBr221.GitHub.service.RelatorioService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class RelatorioTools {
    private final RelatorioService relatorioService;

    @Tool(
            name = "consultar_faturamento",
            description = """
            Consulta o faturamento da barbearia em um período específico.
            Retorna o valor total faturado, a quantidade de atendimentos
            e o serviço mais realizado.
            Utilize esta ferramenta sempre que o usuário perguntar
            sobre faturamento de um período.
            """
    )
    public RelatorioResponseDTO relatorioPorPeriodo( @ToolParam(description = "Data inicial no formato YYYY-MM-DD")
                                                         String inicio,
                                                     @ToolParam(description = "Data final no formato YYYY-MM-DD")
                                                         String fim){
        LocalDate dataInicio = LocalDate.parse(inicio);
        LocalDate dataFim = LocalDate.parse(fim);

        return relatorioService.relatorioPorPeriodo(dataInicio, dataFim);
    }
}
