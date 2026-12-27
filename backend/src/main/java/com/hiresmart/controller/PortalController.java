package com.hiresmart.controller;
import com.hiresmart.dto.Api;
import com.hiresmart.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@RestController @RequestMapping("/api")
public class PortalController {
 private final PortalService portal;private final AdviceService advice;
 public PortalController(PortalService portal,AdviceService advice){this.portal=portal;this.advice=advice;}
 private String email(Principal p){return p.getName();}
 @GetMapping("/health") public Object health(){return Map.of("status","UP");}
 @PostMapping("/auth/register") @ResponseStatus(HttpStatus.CREATED) public Object register(@Valid @RequestBody Api.Register in){return portal.register(in);}
 @PostMapping("/auth/login") public Object login(@Valid @RequestBody Api.Login in){return portal.login(in);}
 @GetMapping("/me") public Object me(Principal p){return portal.me(email(p));}
 @PutMapping("/me") public Object profile(Principal p,@Valid @RequestBody Api.ProfileInput in){return portal.updateProfile(email(p),in);}
 @GetMapping("/jobs") public Object jobs(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="") String type,
  @RequestParam(defaultValue="") String location,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="12") int size){return portal.search(q,type,location,page,size);}
 @GetMapping("/jobs/{id}") public Object job(@PathVariable long id){return portal.publicJob(id);}
 @GetMapping("/candidate/resume") public Object resume(Principal p){return portal.resumeInfo(email(p));}
 @PostMapping(value="/candidate/resume",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public Object upload(Principal p,@RequestPart("file") MultipartFile file){return portal.upload(email(p),file);}
 @DeleteMapping("/candidate/resume") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(Principal p){portal.deleteResume(email(p));}
 @GetMapping("/resumes/{candidateId}/pdf") public ResponseEntity<byte[]> download(Principal p,@PathVariable long candidateId){
  var r=portal.download(email(p),candidateId);
  return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(r.filename).build().toString())
   .header(HttpHeaders.CACHE_CONTROL,"no-store").body(r.pdf);
 }
 @GetMapping("/candidate/jobs/{id}/match") public Object match(Principal p,@PathVariable long id){return portal.match(email(p),id);}
 @PostMapping("/candidate/jobs/{id}/advice") public Object advice(Principal p,@PathVariable long id){return advice.advise(portal.match(email(p),id));}
 @PostMapping("/candidate/jobs/{id}/apply") @ResponseStatus(HttpStatus.CREATED) public Object apply(Principal p,@PathVariable long id,@Valid @RequestBody Api.Apply in){return portal.apply(email(p),id,in);}
 @GetMapping("/candidate/applications") public Object applications(Principal p){return portal.myApplications(email(p));}
 @GetMapping("/recruiter/jobs") public Object myJobs(Principal p){return portal.myJobs(email(p));}
 @PostMapping("/recruiter/jobs") @ResponseStatus(HttpStatus.CREATED) public Object post(Principal p,@Valid @RequestBody Api.JobInput in){return portal.createJob(email(p),in);}
 @PutMapping("/recruiter/jobs/{id}") public Object edit(Principal p,@PathVariable long id,@Valid @RequestBody Api.JobInput in){return portal.editJob(email(p),id,in);}
 @PatchMapping("/jobs/{id}/active") public Object active(Principal p,@PathVariable long id,@RequestBody Api.Active in){return portal.setActive(email(p),id,in.active());}
 @GetMapping("/recruiter/applications") public Object applicants(Principal p,@RequestParam(required=false) Long jobId,@RequestParam(defaultValue="") String skill){return portal.applicants(email(p),jobId,skill);}
 @PatchMapping("/applications/{id}/status") public Object status(Principal p,@PathVariable long id,@Valid @RequestBody Api.StatusInput in){return portal.status(email(p),id,in.status());}
 @PostMapping("/recruiter/applications/{id}/interview") public Object interview(Principal p,@PathVariable long id,@Valid @RequestBody Api.Interview in){return portal.interview(email(p),id,in);}
 @GetMapping("/admin/users") public Object users(Principal p){return portal.adminUsers(email(p));}
 @GetMapping("/admin/jobs") public Object allJobs(Principal p){return portal.adminJobs(email(p));}
 @PatchMapping("/admin/recruiters/{id}/verify") public Object verify(Principal p,@PathVariable long id,@RequestBody Api.Verify in){return portal.verify(email(p),id,in.verified());}
 @GetMapping("/notifications") public Object notes(Principal p){return portal.notes(email(p));}
 @PostMapping("/notifications/read") @ResponseStatus(HttpStatus.NO_CONTENT) public void read(Principal p){portal.markRead(email(p));}
}
