package com.hiresmart.service;
import com.hiresmart.dto.Api;
import java.util.*;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
@Service
public class MatchingService {
 private static final Map<String,List<String>> ALIASES=Map.ofEntries(
  Map.entry("java",List.of("java","java 21","java 17")),
  Map.entry("javascript",List.of("javascript","js")),Map.entry("react",List.of("react","react.js","reactjs")),
  Map.entry("spring boot",List.of("spring boot","springboot")),Map.entry("node.js",List.of("node.js","nodejs","node js")),
  Map.entry("postgresql",List.of("postgresql","postgres")),Map.entry("mysql",List.of("mysql","my sql")),
  Map.entry("rest api",List.of("rest api","rest apis","restful api","restful apis")),
  Map.entry("git",List.of("git")),Map.entry("docker",List.of("docker")),Map.entry("typescript",List.of("typescript","ts")),
  Map.entry("css",List.of("css","css3")),Map.entry("html",List.of("html","html5")));
 public List<String> parse(String skills){
  if(skills==null)return List.of();
  Map<String,String> distinct=new LinkedHashMap<>();
  for(String s:skills.split("[,;\\n]")){String x=s.strip();if(!x.isEmpty())distinct.putIfAbsent(canonical(x),x);}
  return List.copyOf(distinct.values());
 }
 private String canonical(String s){
  String n=s.strip().toLowerCase(Locale.ROOT);
  return ALIASES.entrySet().stream().filter(e->e.getValue().contains(n)).map(Map.Entry::getKey).findFirst().orElse(n);
 }
 public Api.Match match(String required,String profileSkills,String resumeText){
  List<String> matched=new ArrayList<>(),missing=new ArrayList<>();
  Set<String> profile=new HashSet<>();parse(profileSkills).forEach(s->profile.add(canonical(s)));
  for(String skill:parse(required)){
   String canon=canonical(skill);
   boolean found=profile.contains(canon)||ALIASES.getOrDefault(canon,List.of(canon)).stream().anyMatch(a->contains(resumeText,a));
   (found?matched:missing).add(skill);
  }
  int total=matched.size()+missing.size();
  return new Api.Match(total==0?0:(int)Math.round(matched.size()*100.0/total),List.copyOf(matched),List.copyOf(missing),"Equal-weight required-skill coverage; not an assessment of merit");
 }
 private boolean contains(String input,String term){
  if(input==null||term.isBlank())return false;
  return Pattern.compile("(?<![\\p{L}\\p{N}_+#])"+Pattern.quote(term)+"(?![\\p{L}\\p{N}_+#])",Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE).matcher(input).find();
 }
}
