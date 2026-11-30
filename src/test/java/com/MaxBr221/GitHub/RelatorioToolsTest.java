package com.MaxBr221.GitHub;

import com.MaxBr221.GitHub.ai.tools.RelatorioTools;
import com.MaxBr221.GitHub.tenant.TenantContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RelatorioToolsTest {

    @Autowired
    private RelatorioTools relatorioTools;

    @Test
    void deveConsultarFaturamento() {

        // Coloque aqui o ID de um proprietário existente no banco
        Long tenantId = 1L;

        try {
            TenantContext.setTenantId(tenantId);

            var resultado = relatorioTools.relatorioPorPeriodo(
                    "2026-11-01",
                    "2026-11-30"
            );

            System.out.println("Resultado da consulta: " + resultado);

        } finally {
            TenantContext.clear();
        }
    }
}