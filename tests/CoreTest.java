package app.practice;
import java.net.*;
public class CoreTest{
 static void eq(boolean exp,boolean got,String name){if(exp!=got)throw new AssertionError(name);}
 static void check(String raw,String secret,boolean ok)throws Exception{
  try{Core.url(raw,secret);eq(ok,true,raw);}catch(IllegalArgumentException e){eq(ok,false,raw);}
 }
 public static void main(String[] a)throws Exception{
  check("http://192.168.1.5:7863", "", true);
  check("http://192.168.1.5:7863/v1", "", true);
  check("http://127.0.0.1:7863", "", true);
  check("http://localhost:7863", "", true);
  check("http://127.0.0.1:7863", "k", true);
  check("http://192.168.1.5:7863", "k", false);
  check("http://example.com:7863", "", false);
  check("http://10.0.0.1:7863", "", true);
  check("http://172.16.0.1:7863", "", true);
  check("http://172.31.0.1:7863", "", true);
  check("http://172.32.0.1:7863", "", false);
  check("http://192.168.1.256:7863", "", false);
  check("https://example.com", "k", true);
  check("ftp://example.com", "", false);
  URL u=Core.url("http://127.0.0.1:7863", "");
  eq("http://127.0.0.1:7863/v1/chat/completions".equals(u.toString()),true,"url path");
  eq("http://192.168.1.5:7863/api/v1/chat/completions".equals(Core.url("http://192.168.1.5:7863/api/v1","").toString()),true,"v1 path");
  eq(true,"https://gateway.example/v1/models".equals(Core.modelsUrl("https://gateway.example","k").toString()),"default models path");
  eq(true,"https://gateway.example:8443/zero/v1/models".equals(Core.modelsUrl("https://gateway.example:8443/zero/v1/","k").toString()),"models prefix and port");
  eq(true,"https://[2001:db8::1]:8443/zero/v1/models".equals(Core.modelsUrl("https://[2001:db8::1]:8443/zero","k").toString()),"IPv6 matches chat authority");
  try {Core.modelsUrl("http://192.168.1.5:7863","k");throw new AssertionError("models HTTPS required with key");} catch(IllegalArgumentException expected){}
  try {Core.modelsUrl("https://gateway.example/v1?token=invalid","");throw new AssertionError("models rejects query secrets");} catch(IllegalArgumentException expected){}
  System.out.println("21 core-url and model discovery checks passed");
 }
}
