package app.practice;
import java.net.*;
import java.util.*;
class Core {
 static int overlap(List<String> out,List<String> next){int k=Math.min(out.size(),next.size());while(k>0&&!out.subList(out.size()-k,out.size()).equals(next.subList(0,k)))k--;return k;}
 static void merge(List<String> out,List<String> next){out.addAll(next.subList(overlap(out,next),next.size()));}
 static URL url(String raw,String secret)throws Exception{
  URI u=URI.create(raw.trim());String h=u.getHost();if(h==null||u.getRawUserInfo()!=null||u.getRawQuery()!=null||u.getRawFragment()!=null||u.getPort()>65535)throw new IllegalArgumentException();
  boolean loopback="127.0.0.1".equals(h)||"localhost".equals(h);
  boolean local=loopback||h.matches("(10|192\\.168|172\\.(1[6-9]|2[0-9]|3[01]))(\\.[0-9]{1,3})+")&&h.split("\\.").length==4;
  if(!loopback&&local)for(String x:h.split("\\."))if(Integer.parseInt(x)>255)local=false;
  if("http".equals(u.getScheme())){if(!local||(!secret.isEmpty()&&!loopback))throw new IllegalArgumentException();}
  else if(!"https".equals(u.getScheme()))throw new IllegalArgumentException();
  String p=u.getRawPath().replaceAll("/+$","");if(!p.endsWith("/v1"))p+="/v1";
  return new URL(u.getScheme()+"://"+u.getRawAuthority()+p+"/chat/completions");
 }
 static URL modelsUrl(String raw,String secret)throws Exception{
  URL chat=url(raw,secret);
  String p=chat.getPath(), suffix="/chat/completions";
  if(!p.endsWith(suffix))throw new IllegalArgumentException();
  return new URL(chat.getProtocol(),chat.getHost(),chat.getPort(),p.substring(0,p.length()-suffix.length())+"/models");
 }
 static URL ocrUrl(String raw)throws Exception{
  URI u=URI.create(raw.trim());String h=u.getHost();if(h==null||u.getRawUserInfo()!=null||u.getRawQuery()!=null||u.getRawFragment()!=null||u.getPort()>65535)throw new IllegalArgumentException();
  boolean local=h.matches("(10|192\\.168|172\\.(1[6-9]|2[0-9]|3[01]))(\\.[0-9]{1,3})+")&&h.split("\\.").length==4;
  if(local)for(String x:h.split("\\."))if(Integer.parseInt(x)>255)local=false;
  if("http".equals(u.getScheme())){if(!local)throw new IllegalArgumentException();}
  else if(!"https".equals(u.getScheme()))throw new IllegalArgumentException();
  String p=u.getRawPath()==null||u.getRawPath().isEmpty()?"/ocr":u.getRawPath();
  return new URL(u.getScheme()+"://"+u.getRawAuthority()+p);
 }
}
