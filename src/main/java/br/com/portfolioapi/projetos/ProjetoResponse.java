package br.com.portfolioapi.projetos;

import java.util.List;

public record ProjetoResponse(
        String id,
        String nome,
        String resumo,
        List<String> stack,
        String categoria,
        String repoUrl,
        String demoUrl
) {
}
