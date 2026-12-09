# Entrega: RotaLivre

## Integrantes
- João Victor Moreira Silva
- Leanderson
- Fernando
- Danilo
- Ana Beatriz

## O que foi implementado
- **Desafio 1:** `ClienteHttp.getJson` com `HttpClient`, timeout de 5 s, verificação de status, 504 para timeout e 502 para falha de rede, status não 2xx ou JSON inválido. A interrupção da thread é preservada.
- **Desafio 2:** `ClimaService.buscar` consultando a geocodificação Open-Meteo com `URLEncoder`. Região e país ausentes viram texto vazio, e dados inválidos retornam 502.
- **Desafio 3:** `ClimaService.previsao` com os parâmetros do enunciado, tradução dos códigos WMO e regras de recomendação. Dados ausentes, nulos ou inválidos retornam 502.
- **Desafio 4:** `render` em `web/app.js` exibindo indicadores atuais, horário, fuso e 3 cartões, usando `createElement` e `textContent`.
- **Desafio 5:** `gerar_jar.bat` e `gerar_jar.sh` compilam com UTF-8 e Java 17, copiam `web/` e geram `dist/rotalivre.jar` com `rotalivre.App` como classe principal.

## Evidências

### Previsão funcionando
![Previsão](evidencias/previsao.png)

### JAR executando sozinho em pasta vazia (porta 8800)
![JAR isolado](evidencias/jar-isolado.png)
![Terminal do JAR](evidencias/jar-terminal.png)

### Coordenadas inválidas (HTTP 400)
`http://127.0.0.1:8800/api/previsao?lat=abc&lon=1` retorna `{"erro":"Coordenada inválida: lat"}`.

### Falha de comunicação
![Falha](evidencias/falha.png)

## Como reproduzir uma falha de comunicação
No PowerShell, aponte o serviço de geocodificação para um endereço inexistente e execute o JAR:

    $env:GEO_BASE="http://127.0.0.1:9999"
    java -jar rotalivre.jar

Ao buscar uma cidade, a interface mostra "Falha de comunicação com o serviço externo." sem exibir dados. Para voltar ao normal: `Remove-Item Env:GEO_BASE`.

## Como gerar e executar o JAR
    .\gerar_jar.bat
    java -jar dist\rotalivre.jar

Porta alternativa: `$env:PORT="8800"` antes do `java -jar`.