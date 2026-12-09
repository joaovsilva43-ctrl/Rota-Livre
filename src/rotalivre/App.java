package rotalivre;
import com.sun.net.httpserver.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.Executors;
public class App {
    private final ClimaService service=new ClimaService();
    public static void main(String[] args)throws Exception {
        int port=Integer.parseInt(System.getenv().getOrDefault("PORT","8799"));
        var server=HttpServer.create(new InetSocketAddress("127.0.0.1",port),0);
        var app=new App();server.createContext("/api/",app::api);server.createContext("/",App::web);
        server.setExecutor(Executors.newFixedThreadPool(8));server.start();
        System.out.println("RotaLivre: http://127.0.0.1:"+port);
    }
    private void api(HttpExchange e)throws IOException {
        try {
            if(!e.getRequestMethod().equals("GET"))throw new ApiException(405,"Método não permitido.");
            var p=query(e.getRequestURI().getRawQuery()); Object result;
            switch(e.getRequestURI().getPath()){
                case "/api/cidades" -> {String q=p.getOrDefault("q","").strip();if(q.length()<2||q.length()>80)throw new ApiException(400,"Informe uma cidade entre 2 e 80 caracteres.");result=service.buscar(q);}
                case "/api/previsao" -> {double lat=coordinate(p,"lat",90),lon=coordinate(p,"lon",180);result=service.previsao(lat,lon);}
                default -> throw new ApiException(404,"Rota não encontrada.");
            }
            send(e,200,"application/json; charset=utf-8",Json.stringify(result).getBytes(StandardCharsets.UTF_8));
        }catch(ApiException ex){send(e,ex.status,"application/json; charset=utf-8",Json.stringify(Map.of("erro",ex.getMessage())).getBytes(StandardCharsets.UTF_8));}
        catch(Exception ex){System.err.println(ex);send(e,500,"application/json; charset=utf-8","{\"erro\":\"Erro interno.\"}".getBytes(StandardCharsets.UTF_8));}
    }
    private static double coordinate(Map<String,String> p,String key,int max){try{double d=Double.parseDouble(p.getOrDefault(key,""));if(!Double.isFinite(d)||Math.abs(d)>max)throw new IllegalArgumentException();return d;}catch(Exception e){throw new ApiException(400,"Coordenada inválida: "+key);}}
    private static Map<String,String> query(String raw){var m=new HashMap<String,String>();if(raw!=null)for(String part:raw.split("&")){var a=part.split("=",2);m.put(URLDecoder.decode(a[0],StandardCharsets.UTF_8),URLDecoder.decode(a.length>1?a[1]:"",StandardCharsets.UTF_8));}return m;}
    private static void web(HttpExchange e)throws IOException {
        String path=e.getRequestURI().getPath(); if(path.equals("/"))path="/index.html";
        String type=switch(path){case "/index.html"->"text/html; charset=utf-8";case "/styles.css"->"text/css; charset=utf-8";case "/app.js"->"text/javascript; charset=utf-8";default->null;};
        if(type==null){send(e,404,"text/plain","Not found".getBytes());return;}
        try(InputStream in=App.class.getResourceAsStream("/web"+path)){if(in==null){send(e,404,"text/plain","Recurso ausente".getBytes());return;}send(e,200,type,in.readAllBytes());}
    }
    private static void send(HttpExchange e,int status,String type,byte[] b)throws IOException{e.getResponseHeaders().set("Content-Type",type);e.getResponseHeaders().set("Cache-Control","no-store");e.sendResponseHeaders(status,b.length);try(var out=e.getResponseBody()){out.write(b);}}
}
