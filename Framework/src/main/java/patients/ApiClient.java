package patients;

import ControllerPerso.User;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class ApiClient {
    private static final String BASE = env("PATIENTS_API_URL", "http://localhost:8000");
    // Clé de développement uniquement : en production, définir PATIENTS_API_KEY.
    private static final String KEY = env("PATIENTS_API_KEY", "patients-local");
    static final class ApiException extends Exception { final int status; ApiException(int s,String m){super(m);status=s;} }
    static Object call(String path, String method, Map<String,Object> body, User user) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(BASE + "/" + path).openConnection(); c.setRequestMethod(method); c.setConnectTimeout(5000); c.setReadTimeout(10000); c.setRequestProperty("Accept","application/json"); c.setRequestProperty("X-Patients-Api-Key",KEY);
        if(user!=null){c.setRequestProperty("X-User-Id",String.valueOf(user.getId()));c.setRequestProperty("X-User-Role",user.getRoles().get(0));}
        if(body!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json; charset=UTF-8");byte[] data=encode(body).getBytes(StandardCharsets.UTF_8);try(OutputStream out=c.getOutputStream()){out.write(data);}}
        int status=c.getResponseCode(); InputStream in=status>=400?c.getErrorStream():c.getInputStream(); String response="";
        if(in!=null)try(InputStream stream=in;ByteArrayOutputStream bytes=new ByteArrayOutputStream()){byte[] b=new byte[2048];int n;while((n=stream.read(b))!=-1)bytes.write(b,0,n);response=new String(bytes.toByteArray(),StandardCharsets.UTF_8);}
        Object parsed;
        try {
            parsed = response.isEmpty() ? new LinkedHashMap<String,Object>() : new Parser(response).parse();
        } catch (RuntimeException e) {
            if (status >= 400) throw new ApiException(status, "Réponse API invalide (HTTP " + status + ")");
            throw new IllegalArgumentException("Réponse JSON invalide de l’API", e);
        }
        if (status >= 400) {
            Object error = parsed instanceof Map ? ((Map<?,?>) parsed).get("error") : null;
            String message = error == null || String.valueOf(error).trim().isEmpty()
                    ? "Erreur API (HTTP " + status + ")"
                    : String.valueOf(error);
            throw new ApiException(status, message);
        }
        return parsed;
    }
    static byte[] callBinary(String path, User user) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE + "/" + path).openConnection();
        c.setRequestMethod("GET");
        c.setConnectTimeout(5000);
        c.setReadTimeout(10000);
        c.setRequestProperty("Accept", "image/png, application/json");
        c.setRequestProperty("X-Patients-Api-Key", KEY);
        if (user != null) {
            c.setRequestProperty("X-User-Id", String.valueOf(user.getId()));
            c.setRequestProperty("X-User-Role", user.getRoles().get(0));
        }
        int status = c.getResponseCode();
        InputStream input = status >= 400 ? c.getErrorStream() : c.getInputStream();
        if (status >= 400) {
            if (input != null) try (InputStream ignored = input) { while (ignored.read() != -1) { /* drain */ } }
            throw new ApiException(status, "API QR indisponible (HTTP " + status + ")");
        }
        try (InputStream stream = input; ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            if (stream == null) throw new IllegalArgumentException("Image QR vide");
            byte[] buffer = new byte[4096];
            int length;
            while ((length = stream.read(buffer)) != -1) bytes.write(buffer, 0, length);
            return bytes.toByteArray();
        }
    }
    static Map<String,Object> map(Object o){return o instanceof Map?(Map<String,Object>)o:new LinkedHashMap<String,Object>();}
    static List<Object> list(Object o){return o instanceof List?(List<Object>)o:new ArrayList<Object>();}
    static Map<String,Object> obj(Object... kv){Map<String,Object> m=new LinkedHashMap<>();for(int i=0;i<kv.length;i+=2)m.put((String)kv[i],kv[i+1]);return m;}
    private static String env(String n,String fallback){String v=System.getenv(n);return v==null||v.isEmpty()?fallback:v;}
    private static String encode(Object v){if(v==null)return"null";if(v instanceof Number||v instanceof Boolean)return v.toString();if(v instanceof Map){StringBuilder b=new StringBuilder("{");for(Object k:((Map<?,?>)v).keySet()){if(b.length()>1)b.append(',');b.append(quote(String.valueOf(k))).append(':').append(encode(((Map<?,?>)v).get(k)));}return b.append('}').toString();}if(v instanceof Iterable){StringBuilder b=new StringBuilder("[");for(Object x:(Iterable<?>)v){if(b.length()>1)b.append(',');b.append(encode(x));}return b.append(']').toString();}return quote(String.valueOf(v));}
    private static String quote(String s){return "\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r").replace("\t","\\t")+"\"";}
    private static final class Parser {
        final String s;int p=0;Parser(String s){this.s=s;} Object parse(){Object v=value();space();if(p!=s.length())throw new IllegalArgumentException("JSON invalide");return v;}
        void space(){while(p<s.length()&&Character.isWhitespace(s.charAt(p)))p++;}
        Object value(){space();if(p>=s.length())throw new IllegalArgumentException("JSON invalide");char c=s.charAt(p);if(c=='{')return object();if(c=='[')return array();if(c=='\"')return string();if(s.startsWith("true",p)){p+=4;return true;}if(s.startsWith("false",p)){p+=5;return false;}if(s.startsWith("null",p)){p+=4;return null;}int a=p;while(p<s.length()&&"-+0123456789.eE".indexOf(s.charAt(p))>=0)p++;String number=s.substring(a,p);if(number.matches("-?\\d+"))return Long.valueOf(number);return Double.valueOf(number);}
        Map<String,Object> object(){p++;Map<String,Object> m=new LinkedHashMap<>();space();if(s.charAt(p)=='}'){p++;return m;}while(true){space();String k=string();space();p++;m.put(k,value());space();char c=s.charAt(p++);if(c=='}')return m;}}
        List<Object> array(){p++;List<Object> a=new ArrayList<>();space();if(s.charAt(p)==']'){p++;return a;}while(true){a.add(value());space();char c=s.charAt(p++);if(c==']')return a;}}
        String string(){p++;StringBuilder b=new StringBuilder();while(p<s.length()){char c=s.charAt(p++);if(c=='\"')return b.toString();if(c=='\\'){char e=s.charAt(p++);switch(e){case'"':case'\\':case'/':b.append(e);break;case'b':b.append('\b');break;case'f':b.append('\f');break;case'n':b.append('\n');break;case'r':b.append('\r');break;case't':b.append('\t');break;case'u':b.append((char)Integer.parseInt(s.substring(p,p+4),16));p+=4;break;default:throw new IllegalArgumentException("JSON invalide");}}else b.append(c);}throw new IllegalArgumentException("JSON invalide");}
    }
}
