package rotalivre;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;
import java.io.IOException;
public class ClienteHttp {
    private final HttpClient cliente=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    public Map<String,Object> getJson(String url) {
        HttpRequest req;
        try {
            req=HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .header("Accept","application/json")
                .GET().build();
        } catch(IllegalArgumentException e) {
            throw new ApiException(502,"Endereço do serviço externo inválido.");
        }
        HttpResponse<String> resp;
        try {
            resp=cliente.send(req,HttpResponse.BodyHandlers.ofString());
        } catch(HttpTimeoutException e) {
            throw new ApiException(504,"O serviço externo demorou demais para responder.");
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(502,"A consulta ao serviço externo foi interrompida.");
        } catch(IOException e) {
            throw new ApiException(502,"Falha de comunicação com o serviço externo.");
        }
        int status=resp.statusCode();
        if(status<200||status>299)
            throw new ApiException(502,"O serviço externo respondeu com status "+status+".");
        try {
            return Json.obj(Json.parse(resp.body()));
        } catch(RuntimeException e) {
            throw new ApiException(502,"Resposta inválida do serviço externo.");
        }
    }
}