package br.com.portfolioapi.projetos;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
public class ProjetoService {

    private final RestClient restClient;

    public ProjetoService(
            RestClient.Builder builder,
            @Value("${github.token:}") String githubToken
    ) {
        RestClient.Builder configuredBuilder = builder
                .baseUrl("https://api.github.com")
                .defaultHeader("Accept", "application/vnd.github.json")
                .defaultHeader("User-Agent", "meu-portfolio-api");
        if (githubToken != null && !githubToken.isBlank()) {
            configuredBuilder.defaultHeader("Authorization", "Bearer" + githubToken.trim());
        }
        this.restClient = configuredBuilder.build();
    }

    @Cacheable("repositoriosGithub")
    public List<ProjetoResponse> listarProjetos(String username) {
        GithubRepoResponse[] repos = restClient.get()
                .uri("/users/{username}/repos?sort=updated&per_page=20", username)
                .retrieve()
                .body(GithubRepoResponse[].class);

        if (repos == null)
            return List.of();

        return Arrays.stream(repos)
                .filter(repo -> !repo.fork())
                .map(this::mapear)
                .toList();
    }

    private ProjetoResponse mapear(GithubRepoResponse repo) {
        String lang = repo.language() != null ? repo.language().toLowerCase(Locale.ROOT) : "";
        List<String> topics = repo.topics() != null ? repo.topics() : List.of();

        String categoria = "Full Stack";
        if ("java".equals(lang) || topics.contains("java") || topics.contains("spring-boot")) {
            categoria = "Java";
        } else if ("typescript".equals(lang) || "scss".equals(lang) || "html".equals(lang) || topics.contains("angular")) {
            categoria = "Angular";
        }

        List<String> stack = !topics.isEmpty()
                ? topics
                : (repo.language() != null && !repo.language().isBlank())
                ? List.of(repo.language())
                : List.of("Outros");

        String resumo = (repo.description() != null && !repo.description().isBlank())
                ? repo.description()
                : "Repositório público no GitHub.";

        String demo = (repo.homepage() != null && !repo.homepage().isBlank())
                ? repo.homepage()
                : null;

        return new ProjetoResponse(
                String.valueOf(repo.id()),
                repo.name(),
                resumo,
                stack,
                categoria,
                repo.htmlUrl(),
                demo
        );
    }
}
