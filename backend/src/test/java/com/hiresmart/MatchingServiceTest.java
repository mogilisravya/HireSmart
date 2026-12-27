package com.hiresmart;
import com.hiresmart.service.MatchingService;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
class MatchingServiceTest {
 private final MatchingService service=new MatchingService();
 @Test void recognizesAliasesWithoutSubstringFalsePositives(){
  var result=service.match("Java, React, SQL, Spring Boot, React.js","React.js","Experienced with JavaScript, MySQL and SpringBoot.");
  assertThat(result.score()).isEqualTo(50);
  assertThat(result.matched()).containsExactly("React","Spring Boot");
  assertThat(result.missing()).containsExactly("Java","SQL");
 }
 @Test void calculatesTransparentScore(){
  var result=service.match("Java, Spring Boot, React, MySQL, Docker","Java, React","Spring Boot and MySQL");
  assertThat(result.score()).isEqualTo(80);
  assertThat(result.missing()).containsExactly("Docker");
 }
 @Test void noSkillsDoesNotInventScore(){assertThat(service.match("",null,null).score()).isZero();}
}
