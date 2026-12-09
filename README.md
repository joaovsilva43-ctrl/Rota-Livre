# Sistema Conectado + Build: RotaLivre

## Contexto

Uma agência de viagens está desenvolvendo um portal que ajuda seus clientes a decidir quando realizar passeios. A equipe anterior criou a interface e a estrutura do servidor, mas ainda não conectou o sistema a serviços externos nem preparou uma versão que possa ser entregue ao cliente.

Sua equipe deverá concluir o RotaLivre: pesquisar destinos, consultar condições meteorológicas, apresentar uma previsão de três dias, tratar falhas e gerar um pacote executável independente do código-fonte.

## Como executar o projeto inicial

- JDK 17 ou superior (`java -version` e `javac -version`). Não é necessário Maven, banco de dados, cadastro ou chave de API.
- Internet para consultar os serviços reais. O projeto inicia mesmo sem internet.
- No Windows, execute `executar.bat`. No Linux/macOS, use `sh executar.sh`.
- Abra http://127.0.0.1:8799. Para encerrar, pressione Ctrl+C no terminal.
- A busca retorna HTTP 501 enquanto os métodos do Java não forem implementados. Isso é esperado, não um erro de instalação.
- Se a porta estiver ocupada, configure `PORT` antes de executar: `set PORT=8800` no CMD ou `export PORT=8800` no Bash. Acesse a porta configurada.

## Estrutura

```text
rotalivre/
├── src/rotalivre/
│   ├── App.java           # Servidor e rotas já fornecidos
│   ├── ApiException.java  # Erros HTTP padronizados
│   ├── Json.java          # Leitura e escrita de JSON já fornecidas
│   ├── ClienteHttp.java   # Implementar comunicação externa
│   └── ClimaService.java  # Implementar consultas e regras
├── web/                   # HTML, CSS e JavaScript
├── executar.bat           # Compilação e execução local
├── executar.sh
├── gerar_jar.bat          # Completar empacotamento
├── gerar_jar.sh           # Alternativa para Linux/macOS
└── README.md
```

## Desafio 1: Cliente HTTP

Implemente `ClienteHttp.getJson` utilizando `java.net.http.HttpClient` e requisições GET. Aplique timeout de até 5 segundos por requisição, verifique o código de status antes de processar o corpo e utilize `Json.parse` e `Json.obj` para interpretar a resposta. Não utilize valores fixos nem faça as consultas externas diretamente no navegador.

- Sucesso (2xx): retornar o objeto JSON.
- Timeout: lançar `ApiException` com status 504 e mensagem compreensível.
- Falha de rede, status não 2xx ou JSON inválido: lançar `ApiException` com status 502.
- Preserve a interrupção da thread se capturar `InterruptedException`.

## Desafio 2: Busca de cidades

Implemente `ClimaService.buscar`. Consulte a [API de geocodificação Open-Meteo](https://open-meteo.com/en/docs/geocoding-api):

```text
GET https://geocoding-api.open-meteo.com/v1/search?name=Feira+de+Santana&count=5&language=pt&format=json
```

Utilize a variável `geo` fornecida para a base da URL e `URLEncoder` para codificar o termo pesquisado. Leia a lista `results`, transformando cada elemento no contrato abaixo. Se `results` não existir ou estiver vazio, retorne uma lista vazia (HTTP 200). Região e país podem estar ausentes; use texto vazio nesses casos. Coordenadas ou campos obrigatórios inválidos devem resultar em HTTP 502.

Rota local já configurada: `GET /api/cidades?q=Feira%20de%20Santana`.

Exemplo ilustrativo de resposta local (não corresponde a uma consulta ao vivo):

```json
[{"nome":"Feira de Santana","regiao":"Bahia","pais":"Brasil","latitude":-12.27,"longitude":-38.96}]
```

A interface já exibe as opções e permite selecionar a cidade desejada, inclusive quando existem nomes semelhantes.

## Desafio 3: Previsão e regras de negócio

Implemente `ClimaService.previsao`. Consulte a [API de previsão Open-Meteo](https://open-meteo.com/en/docs) usando a variável `clima` como base, a latitude e a longitude da cidade escolhida e os seguintes parâmetros:

| Parâmetro | Valor |
|---|---|
| `latitude`, `longitude` | Coordenadas selecionadas |
| `current` | `temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code` |
| `daily` | `temperature_2m_max,temperature_2m_min,precipitation_probability_max,wind_speed_10m_max,weather_code` |
| `timezone` | `auto` |
| `forecast_days` | `3` |

Utilize as unidades padrão (°C e km/h). A API retorna `current` como objeto e `daily` como objeto com listas paralelas: cada posição representa o mesmo dia. Converta os dados em um objeto `atual` e uma lista `dias` com três elementos, sem repassar simplesmente o JSON original.

Rota local: `GET /api/previsao?lat=-12.27&lon=-38.96`.

Contrato de resposta local (valores fictícios; o exemplo mostra apenas um dos três dias):

```json
{
  "fuso": "America/Bahia",
  "atual": {"horario":"2026-12-01T10:00","temperatura":28.5,"umidade":68,"vento":15,"condicao":"Nublado"},
  "dias": [{"data":"2026-12-01","minima":22,"maxima":31,"chuva":25,"vento":20,"condicao":"Céu limpo","recomendacao":"Condições favoráveis ao passeio"}]
}
```

### Tradução dos códigos meteorológicos (WMO)

| Códigos | Texto |
|---|---|
| 0 | Céu limpo |
| 1, 2, 3 | Nublado |
| 45, 48 | Nevoeiro |
| 51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 | Chuva |
| 71, 73, 75, 77, 85, 86 | Neve |
| 95, 96, 99 | Trovoadas |
| Outros | Não classificado |

### Recomendação por dia

Use a probabilidade máxima de chuva (%) e a velocidade máxima do vento (km/h), nesta ordem de prioridade:

1. Chuva >= 70 **ou** vento >= 50: `Replanejar atividades externas`.
2. Caso contrário, chuva >= 40 **ou** vento >= 30: `Levar proteção e acompanhar a previsão`.
3. Caso contrário: `Condições favoráveis ao passeio`.

Essas regras são didáticas, não constituem alerta de segurança ou garantia de condições de viagem. Se dados obrigatórios estiverem ausentes, nulos ou inválidos, retorne HTTP 502, sem inventar valores.

## Desafio 4: Integração com a interface

Complete a função `render` em `web/app.js`:

- Exiba a temperatura, umidade, vento, condição atual, horário e fuso da consulta.
- Crie três cartões, contendo data, condição, temperatura mínima/máxima, probabilidade de chuva, vento máximo e recomendação.
- Preserve os estados de carregamento, ausência de resultados e erro que já existem. Ao mudar de cidade, não misture resultados de consultas anteriores.
- Utilize `textContent` e elementos criados pelo DOM para apresentar dados externos. Não é obrigatório alterar o design.

## Desafio 5: Funciona na Minha Máquina!

Complete `gerar_jar.bat` (ou `gerar_jar.sh` se estiver utilizando Linux/macOS). O script deve compilar as classes Java com UTF-8 e compatibilidade Java 17, copiar `web/` para `build/classes/web/` e utilizar a ferramenta `jar` do JDK para gerar **`dist/rotalivre.jar`** com `rotalivre.App` como classe principal. O JAR precisa incluir todos os recursos da interface. O servidor fornecido lê recursos pelo classpath, por isso não depende da pasta `web` externa durante a execução do JAR.

Consulte `javac --help` e `jar --help`. Não é necessário instalar ferramentas adicionais.

Valide o pacote copiando somente o JAR para uma pasta vazia (ou outro computador com Java 17+), executando:

```bash
java -jar rotalivre.jar
```

A página, o CSS, o JavaScript e as consultas devem continuar funcionando. Confirme também o uso de uma porta alternativa pela variável `PORT`. Não é necessário contratar hospedagem ou publicar em servidor remoto.

## Verificações mínimas

| Cenário | Resultado esperado |
|---|---|
| Buscar cidade com nome composto ou acento | Opções de cidade e localização coerentes |
| Buscar termo inexistente | Mensagem de ausência de resultados, sem travar |
| Selecionar duas cidades diferentes | Dados correspondentes à seleção mais recente |
| Previsão válida | Indicadores e três dias, recomendações corretas |
| Serviço indisponível/sem rede | Mensagem de erro, sem dados inventados |
| Coordenadas inválidas | HTTP 400 |
| Executar somente o JAR em pasta vazia | Interface e integração disponíveis |
| Executar em porta alternativa | Aplicação acessível na porta configurada |

Dica: utilize a aba Network do navegador e o debugger Java para acompanhar as respostas. As variáveis `GEO_BASE` e `CLIMA_BASE` foram fornecidas para permitir testes com serviços simulados; preserve sua configuração por ambiente. Em uso normal, não é necessário alterá-las.

## Entrega

**Prazo: 08/12/2026.** Entregue o link do repositório com os arquivos-fonte, o script de empacotamento concluído e disponibilize o JAR final `rotalivre.jar` (pode ser anexado à entrega ou à seção Releases do GitHub). A pasta `dist/` é ignorada pelo Git por padrão; não esqueça de disponibilizar o JAR separadamente.

Inclua um breve registro (no próprio README ou em `ENTREGA.md`) com os nomes dos integrantes, uma evidência da previsão funcionando, uma evidência da execução isolada do JAR e como reproduzir uma falha de comunicação. Não é necessária apresentação formal.

## Critérios de avaliação

- Comunicação HTTP real e interpretação adequada de JSON.
- Busca de cidades e previsão coerentes com a localização escolhida.
- Aplicação correta das regras de negócio e tratamento de falhas.
- Integração funcional com a interface web.
- Build reproduzível, JAR autocontido e execução em ambiente separado.
- Organização do código e evidências de verificação.

Todos os requisitos obrigatórios são suficientes para o desempenho máximo. Dados meteorológicos fornecidos pela Open-Meteo; uso educacional, não comercial.
