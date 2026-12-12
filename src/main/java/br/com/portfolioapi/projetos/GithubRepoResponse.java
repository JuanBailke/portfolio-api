package br.com.portfolioapi.projetos;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record GithubRepoResponse(
        Long id,
        String name,
        String description,
        @JsonProperty("html_url") String htmlUrl,
        String homepage,
        String language,
        List<String> topics,
        boolean fork
) {
}
