package com.hiresmart;
import com.fasterxml.jackson.databind.*;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.*;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:portal;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","app.seed=false","app.admin-email=admin@test.example","app.admin-password=AdminSecret123!","app.jwt-secret=integration-test-key-that-is-at-least-32-bytes"})
@AutoConfigureMockMvc
@org.springframework.test.context.TestExecutionListeners(listeners={org.springframework.test.context.support.DependencyInjectionTestExecutionListener.class}, mergeMode=org.springframework.test.context.TestExecutionListeners.MergeMode.REPLACE_DEFAULTS)
class PortalIntegrationTest {
 @Autowired MockMvc mvc; @Autowired ObjectMapper mapper;
 private String json(Object o)throws Exception{return mapper.writeValueAsString(o);}
 private JsonNode read(MvcResult r)throws Exception{return mapper.readTree(r.getResponse().getContentAsString());}
 private JsonNode signup(String name,String email,String role,String company)throws Exception{
  return read(mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(json(Map.of("name",name,"email",email,"password","Pass1234!","role",role,"company",company)))).andExpect(status().isCreated()).andReturn());
 }
 private String login(String email,String password)throws Exception{
  return "Bearer "+read(mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(json(Map.of("email",email,"password",password)))).andExpect(status().isOk()).andReturn()).get("token").asText();
 }
 private String bearer(JsonNode n){return "Bearer "+n.get("token").asText();}
 private byte[] pdf()throws Exception{
  try(PDDocument doc=new PDDocument();ByteArrayOutputStream out=new ByteArrayOutputStream()){
   PDPage p=new PDPage();doc.addPage(p);try(PDPageContentStream stream=new PDPageContentStream(doc,p)){
    stream.beginText();stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA),12);stream.newLineAtOffset(50,700);stream.showText("Java Spring Boot React MySQL");stream.endText();}
   doc.save(out);return out.toByteArray();
  }
 }
 @Test void completeRecruitmentFlowAndSecurity()throws Exception{
  mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
  mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(json(Map.of("name","Bad","email","bad@test.example","password","Pass1234!","role","ADMIN")))).andExpect(status().isForbidden());
  JsonNode r=signup("Recruiter","r@test.example","RECRUITER","Test Labs");
  String recruiter=bearer(r),candidate=bearer(signup("Candidate","c@test.example","CANDIDATE","")),foreign=bearer(signup("Other","o@test.example","RECRUITER","Other Labs"));
  long recruiterId=r.get("user").get("id").asLong();
  String admin=login("admin@test.example","AdminSecret123!");
  String body=json(Map.of("title","Java developer","location","Remote","type","Full-time","salary","₹5 LPA","level","Entry level","skills","Java, Spring Boot, React, MySQL, Docker","description","Build APIs."));
  mvc.perform(post("/api/recruiter/jobs").header("Authorization",recruiter).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
  mvc.perform(patch("/api/admin/recruiters/"+recruiterId+"/verify").header("Authorization",admin).contentType(MediaType.APPLICATION_JSON).content("{\"verified\":true}")).andExpect(status().isOk());
  long job=read(mvc.perform(post("/api/recruiter/jobs").header("Authorization",recruiter).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andReturn()).get("id").asLong();
  mvc.perform(get("/api/jobs?q=Java")).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
  mvc.perform(multipart("/api/candidate/resume").file(new MockMultipartFile("file","resume.pdf","application/pdf",pdf())).header("Authorization",candidate)).andExpect(status().isOk());
  mvc.perform(get("/api/candidate/jobs/"+job+"/match").header("Authorization",candidate)).andExpect(status().isOk()).andExpect(jsonPath("$.score").value(80));
  long app=read(mvc.perform(post("/api/candidate/jobs/"+job+"/apply").header("Authorization",candidate).contentType(MediaType.APPLICATION_JSON).content("{\"coverLetter\":\"Interested\"}")).andExpect(status().isCreated()).andReturn()).get("id").asLong();
  mvc.perform(post("/api/candidate/jobs/"+job+"/apply").header("Authorization",candidate).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isConflict());
  mvc.perform(patch("/api/applications/"+app+"/status").header("Authorization",foreign).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"SHORTLISTED\"}")).andExpect(status().isForbidden());
  mvc.perform(patch("/api/applications/"+app+"/status").header("Authorization",recruiter).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"SHORTLISTED\"}")).andExpect(status().isOk());
  mvc.perform(post("/api/recruiter/applications/"+app+"/interview").header("Authorization",recruiter).contentType(MediaType.APPLICATION_JSON).content(json(Map.of("interviewAt",Instant.now().plusSeconds(86400),"meetingLink","https://example.com/meeting","notes","Technical round")))).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("INTERVIEW"));
  mvc.perform(get("/api/candidate/applications").header("Authorization",candidate)).andExpect(status().isOk()).andExpect(jsonPath("$[0].status").value("INTERVIEW"));
  mvc.perform(get("/api/notifications").header("Authorization",candidate)).andExpect(status().isOk()).andExpect(jsonPath("$[0].message").exists());
  mvc.perform(get("/api/admin/users").header("Authorization",candidate)).andExpect(status().isForbidden());
 }
}
