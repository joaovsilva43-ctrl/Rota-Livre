package rotalivre;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
public class ClimaService {
    private final ClienteHttp http=new ClienteHttp();
    private final String geo=System.getenv().getOrDefault("GEO_BASE","https://geocoding-api.open-meteo.com");
    private final String clima=System.getenv().getOrDefault("CLIMA_BASE","https://api.open-meteo.com");

    public List<Map<String,Object>> buscar(String cidade){
        String url=geo+"/v1/search?name="+URLEncoder.encode(cidade,StandardCharsets.UTF_8)
            +"&count=5&language=pt&format=json";
        Map<String,Object> resp=http.getJson(url);
        List<Map<String,Object>> lista=new ArrayList<>();
        Object results=resp.get("results");
        if(results==null) return lista;
        try {
            for(Object item:Json.arr(results)){
                Map<String,Object> o=Json.obj(item);
                String nome=Json.str(o.get("name"));
                if(nome.isBlank()) throw new IllegalArgumentException("Nome vazio");
                double lat=Json.num(o.get("latitude"));
                double lon=Json.num(o.get("longitude"));
                if(Math.abs(lat)>90||Math.abs(lon)>180) throw new IllegalArgumentException("Coordenada fora do limite");
                Map<String,Object> c=new LinkedHashMap<>();
                c.put("nome",nome);
                c.put("regiao",opcional(o.get("admin1")));
                c.put("pais",opcional(o.get("country")));
                c.put("latitude",lat);
                c.put("longitude",lon);
                lista.add(c);
            }
        } catch(IllegalArgumentException e){
            throw new ApiException(502,"O serviço de cidades retornou dados inválidos.");
        }
        return lista;
    }

    public Map<String,Object> previsao(double lat,double lon){
        String url=clima+"/v1/forecast?latitude="+BigDecimal.valueOf(lat).toPlainString()
            +"&longitude="+BigDecimal.valueOf(lon).toPlainString()
            +"&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code"
            +"&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max,wind_speed_10m_max,weather_code"
            +"&timezone=auto&forecast_days=3";
        Map<String,Object> resp=http.getJson(url);
        try {
            String fuso=Json.str(resp.get("timezone"));

            Map<String,Object> cur=Json.obj(resp.get("current"));
            Map<String,Object> atual=new LinkedHashMap<>();
            atual.put("horario",Json.str(cur.get("time")));
            atual.put("temperatura",Json.num(cur.get("temperature_2m")));
            atual.put("umidade",Json.num(cur.get("relative_humidity_2m")));
            atual.put("vento",Json.num(cur.get("wind_speed_10m")));
            atual.put("condicao",textoClima(codigo(cur.get("weather_code"))));

            Map<String,Object> d=Json.obj(resp.get("daily"));
            List<Object> datas=lista(d,"time");
            List<Object> maximas=lista(d,"temperature_2m_max");
            List<Object> minimas=lista(d,"temperature_2m_min");
            List<Object> chuvas=lista(d,"precipitation_probability_max");
            List<Object> ventos=lista(d,"wind_speed_10m_max");
            List<Object> codigos=lista(d,"weather_code");

            List<Map<String,Object>> dias=new ArrayList<>();
            for(int i=0;i<3;i++){
                double chuva=Json.num(chuvas.get(i));
                double vento=Json.num(ventos.get(i));
                if(chuva<0||chuva>100||vento<0) throw new IllegalArgumentException("Valor fora do limite");
                Map<String,Object> dia=new LinkedHashMap<>();
                dia.put("data",Json.str(datas.get(i)));
                dia.put("minima",Json.num(minimas.get(i)));
                dia.put("maxima",Json.num(maximas.get(i)));
                dia.put("chuva",chuva);
                dia.put("vento",vento);
                dia.put("condicao",textoClima(codigo(codigos.get(i))));
                dia.put("recomendacao",recomendacao(chuva,vento));
                dias.add(dia);
            }

            Map<String,Object> resultado=new LinkedHashMap<>();
            resultado.put("fuso",fuso);
            resultado.put("atual",atual);
            resultado.put("dias",dias);
            return resultado;
        } catch(IllegalArgumentException e){
            throw new ApiException(502,"O serviço de previsão retornou dados inválidos ou incompletos.");
        }
    }

    static String textoClima(int codigo){
        return switch(codigo){
            case 0 -> "Céu limpo";
            case 1,2,3 -> "Nublado";
            case 45,48 -> "Nevoeiro";
            case 51,53,55,56,57,61,63,65,66,67,80,81,82 -> "Chuva";
            case 71,73,75,77,85,86 -> "Neve";
            case 95,96,99 -> "Trovoadas";
            default -> "Não classificado";
        };
    }

    static String recomendacao(double chuva,double vento){
        if(chuva>=70||vento>=50) return "Replanejar atividades externas";
        if(chuva>=40||vento>=30) return "Levar proteção e acompanhar a previsão";
        return "Condições favoráveis ao passeio";
    }

    private static String opcional(Object x){
        return x instanceof String s ? s : "";
    }

    private static int codigo(Object x){
        double v=Json.num(x);
        if(v!=Math.rint(v)) throw new IllegalArgumentException("Código WMO inválido");
        return (int)v;
    }

    private static List<Object> lista(Map<String,Object> daily,String chave){
        List<Object> l=Json.arr(daily.get(chave));
        if(l.size()<3) throw new IllegalArgumentException("Lista incompleta: "+chave);
        return l;
    }
}