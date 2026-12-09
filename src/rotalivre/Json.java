package rotalivre;
import java.util.*;
/** Utilitário JSON fornecido. Não precisa ser alterado. */
public final class Json {
    private Json() {}
    public static Object parse(String s) { P p=new P(s); Object x=p.value(); p.ws(); if(p.i!=s.length()) throw new IllegalArgumentException("JSON inválido"); return x; }
    @SuppressWarnings("unchecked") public static Map<String,Object> obj(Object x) { if(!(x instanceof Map)) throw new IllegalArgumentException("Objeto esperado"); return (Map<String,Object>)x; }
    @SuppressWarnings("unchecked") public static List<Object> arr(Object x) { if(!(x instanceof List)) throw new IllegalArgumentException("Lista esperada"); return (List<Object>)x; }
    public static double num(Object x) { if(!(x instanceof Number n)||!Double.isFinite(n.doubleValue())) throw new IllegalArgumentException("Número esperado"); return n.doubleValue(); }
    public static String str(Object x) { if(!(x instanceof String s)) throw new IllegalArgumentException("Texto esperado"); return s; }
    public static String stringify(Object x) {
        if(x==null) return "null"; if(x instanceof Boolean || x instanceof Number) return x.toString();
        if(x instanceof Map<?,?> m){var a=new StringJoiner(",","{","}"); m.forEach((k,v)->a.add(stringify(k.toString())+":"+stringify(v)));return a.toString();}
        if(x instanceof Iterable<?> l){var a=new StringJoiner(",","[","]");l.forEach(v->a.add(stringify(v)));return a.toString();}
        var b=new StringBuilder("\""); for(char c:x.toString().toCharArray()) { switch(c){case '"'->b.append("\\\"");case '\\'->b.append("\\\\");case '\n'->b.append("\\n");case '\r'->b.append("\\r");case '\t'->b.append("\\t");default->{if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}} }return b.append('"').toString();
    }
    private static final class P { final String s; int i; P(String s){this.s=s;} void ws(){while(i<s.length()&&Character.isWhitespace(s.charAt(i)))i++;} char peek(){ws();return i<s.length()?s.charAt(i):'\0';} boolean take(char c){if(peek()==c){i++;return true;}return false;} void need(char c){if(!take(c))throw new IllegalArgumentException("JSON inválido");}
        Object value(){char c=peek(); if(c=='{'){i++;Map<String,Object> m=new LinkedHashMap<>();if(take('}'))return m;do{String k=string();need(':');m.put(k,value());}while(take(','));need('}');return m;}if(c=='['){i++;List<Object> a=new ArrayList<>();if(take(']'))return a;do{a.add(value());}while(take(','));need(']');return a;}if(c=='"')return string();for(String lit:List.of("true","false","null")){if(s.startsWith(lit,i)){i+=lit.length();return lit.equals("null")?null:Boolean.valueOf(lit);}}int j=i;while(i<s.length()&&"0123456789+-.eE".indexOf(s.charAt(i))>=0)i++;if(j==i)throw new IllegalArgumentException("JSON inválido");return Double.valueOf(s.substring(j,i));}
        String string(){need('"');StringBuilder b=new StringBuilder();while(i<s.length()){char c=s.charAt(i++);if(c=='"')return b.toString();if(c=='\\'){if(i>=s.length())break;c=s.charAt(i++);switch(c){case 'n'->b.append('\n');case 'r'->b.append('\r');case 't'->b.append('\t');case 'b'->b.append('\b');case 'f'->b.append('\f');case 'u'->{if(i+4>s.length())throw new IllegalArgumentException("Unicode inválido");b.append((char)Integer.parseInt(s.substring(i,i+4),16));i+=4;}case '"','\\','/'->b.append(c);default->throw new IllegalArgumentException("Escape inválido");}}else b.append(c);}throw new IllegalArgumentException("Texto JSON inválido");}
    }
}
