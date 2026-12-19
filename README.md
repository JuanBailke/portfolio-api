# Portfolio API — Backend (Java / Spring Boot)

API REST desenvolvida em **Java** com **Spring Boot** para servir o portfólio pessoal. Ela consulta os repositórios públicos do GitHub, filtra *forks*, classifica automaticamente os projetos por tecnologia (`Java`, `Angular` ou `Full Stack`), aplica cache em memória e entrega os dados padronizados para o frontend em Angular.

> **Repositório Frontend (Angular):** [JuanBailke/meu-portfolio](https://github.com/JuanBailke/meu-portfolio)

---

## Tecnologias Utilizadas

- **Java** (Records, Streams)
- **Spring Boot** (`4.2.0`)
- **Spring Web** (`RestClient`)
- **Spring Cache Abstraction** (`@EnableCaching` / `@Cacheable`)
- **Spring Boot DevTools** (auxílio no desenvolvimento local)
- **Maven**

---

## Processo de Criação e Decisões Técnicas

- **Estrutura modular enxuta:** separação por responsabilidade nos pacotes `config/` (CORS, `RestClient`, filtros) e `projetos/` (controller, service e DTOs).
- **Consumo com `RestClient`:** bean `RestClient.Builder` registrado explicitamente em `RestClientConfig` para consumo da API REST do GitHub (`https://api.github.com`).
- **Prevenção de Rate Limit:** suporte opcional a *Personal Access Token* (PAT) via variável de ambiente `GITHUB_TOKEN`, sem expor credenciais no código, somado ao cache em memória (`@Cacheable("repositoriosGithub")`).
- **Filtro de Locales (`AcceptLanguageLimitFilter`):** filtro de alta prioridade (`Ordered.HIGHEST_PRECEDENCE`) criado para limitar o número de idiomas do cabeçalho `Accept-Language` (evitando erro `500` do Tomcat/Spring Web quando o navegador envia mais de 10 locales).
- **CORS configurado:** liberação explícita em `CorsConfig` para o frontend Angular consumir `/api/**`.

---

## Estrutura de Pacotes

```text
src/main/java/br/com/portfolioapi/
├── PortfolioApiApplication.java       # Classe principal com @EnableCaching
├── config/
│   ├── AcceptLanguageLimitFilter.java # Limita Accept-Language a 10 locales
│   ├── CorsConfig.java                # Regras de CORS para /api/**
│   └── RestClientConfig.java          # Bean de RestClient.Builder
└── projetos/
    ├── GithubRepoResponse.java        # Record para resposta da API do GitHub
    ├── ProjetoController.java         # Endpoint GET /api/projetos
    ├── ProjetoResponse.java           # Record padronizado retornado ao frontend
    └── ProjetoService.java            # Integração GitHub, mapeamento e cache
```

## Endpoint Disponível

### Listar projetos
```http
GET /api/projetos?usuario=JuanBailke
```
- O parâmetro `usuario` é opcional(padrão: `JuanBailke`).
- Exemplo de resposta(`200 OK`):
    ```json
  [
      {
        "id": "1472571028",
        "nome": "meu-portfolio",
        "resumo": "Projeto de portfólio pessoal, utilizando integrações com Angular e Spring Boot",
        "stack": [
          "angular",
          "scss",
          "typescript"
        ],
        "categoria": "Angular",
        "repoUrl": "https://github.com/JuanBailke/meu-portfolio",
        "demoUrl": null
      }
  ]
  ```

## Como executar localmente

### Pré requisitos
- **Java JDK (21+)**
- **Maven**(ou use o Maven Wraper `./mvnw` incluído no projeto)
- (Opcional, mas recomendado) um **Personal Access Token** do GitHub com permissão de apenas leitura pública para evitar o limite de requisições por IP.

### Passo a passo
1. Clone o repositório:
   ```Bash
   git clone https://github.com/JuanBailke/portfolio-api.git
   cd portfolio-api
   ```
2. Configure a variável de ambiente `GITHUB_TOKEN`:
    - No terminal (Linux/MacOS):
        ```Bash
      export GITHUB_TOKEN=seu_token_aqui
      ```
    - No PowerShell (Windows):
        ```PowerShell
      $env:GITHUB_TOKEN="seu_token_aqui"
      ```
3. Execute a aplicação:
    ```Bash
   ./mvnw spring-boot:run
   ```
   (Ou execute a classe `PortfolioApiApplication` diretamente pela sua IDE.)

4. Teste o endpoint no navegador ou cliente HTTP:
    ```Plaintext
   http://localhost:8080/api/projetos
   ```

## Autor

Feito por **Juan Bailke**.

Fique à vontade para usar este projeto como inspiração!