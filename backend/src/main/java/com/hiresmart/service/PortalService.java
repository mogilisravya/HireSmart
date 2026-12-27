package com.hiresmart.service;
import com.hiresmart.dto.Api;
import com.hiresmart.entity.*;
import com.hiresmart.repository.*;
import com.hiresmart.security.JwtService;
import java.io.IOException;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
@Service @Transactional
public class PortalService {
 private final UserRepository users; private final JobRepository jobs; private final ResumeRepository resumes;
 private final ApplicationRepository applications; private final NotificationRepository notifications;
 private final PasswordEncoder encoder; private final JwtService jwt; private final MatchingService matcher;
 private final ApplicationEventPublisher events;
 public PortalService(UserRepository users,JobRepository jobs,ResumeRepository resumes,ApplicationRepository applications,
  NotificationRepository notifications,PasswordEncoder encoder,JwtService jwt,MatchingService matcher,ApplicationEventPublisher events){
  this.users=users;this.jobs=jobs;this.resumes=resumes;this.applications=applications;this.notifications=notifications;
  this.encoder=encoder;this.jwt=jwt;this.matcher=matcher;this.events=events;
 }
 private static ResponseStatusException fail(HttpStatus s,String m){return new ResponseStatusException(s,m);}
 private static String clean(String s){return s==null?"":s.strip();}
 private static String email(String s){return clean(s).toLowerCase(Locale.ROOT);}
 private User actor(String email){if(email==null)throw fail(HttpStatus.UNAUTHORIZED,"Please sign in");return users.findByEmail(email).orElseThrow(()->fail(HttpStatus.UNAUTHORIZED,"Please sign in"));}
 private void require(User u,Role role){if(u.role!=role)throw fail(HttpStatus.FORBIDDEN,"Access denied");}
 private void recruiter(User u){require(u,Role.RECRUITER);if(!u.verified)throw fail(HttpStatus.FORBIDDEN,"Wait for administrator verification before managing jobs.");}
 private Job job(long id){return jobs.findById(id).orElseThrow(()->fail(HttpStatus.NOT_FOUND,"Job not found"));}
 private JobApplication application(long id){return applications.findById(id).orElseThrow(()->fail(HttpStatus.NOT_FOUND,"Application not found"));}
 private Api.Profile profile(User u){return new Api.Profile(u.id,u.name,u.email,u.role,u.verified,u.company,u.location,u.bio,u.education,u.skills,u.experienceYears,resumes.findByCandidate_Id(u.id).isPresent());}
 private Api.JobView view(Job j){return new Api.JobView(j.id,j.title,j.recruiter.company,j.location,j.type,j.salary,j.level,matcher.parse(j.skills),j.description,j.active,j.createdAt,j.recruiter.id);}
 private Api.ApplicationView view(JobApplication a){return new Api.ApplicationView(a.id,view(a.job),a.candidate.id,a.candidate.name,a.candidate.skills,
  resumes.findByCandidate_Id(a.candidate.id).isPresent(),a.coverLetter,a.status,a.appliedAt,a.updatedAt,a.interviewAt,a.meetingLink,a.interviewNotes);}
 private Api.ResumeView view(Resume r){return new Api.ResumeView(r.filename,r.updatedAt,r.extractedText.length());}
 private void notify(User u,String message){Notification n=new Notification();n.user=u;n.message=message;notifications.save(n);events.publishEvent(new EmailService.Event(u.email,message));}
 public Api.Auth register(Api.Register in){
  if(in.role()==Role.ADMIN)throw fail(HttpStatus.FORBIDDEN,"Administrator registration is not allowed");
  if(in.role()==Role.RECRUITER&&clean(in.company()).isBlank())throw fail(HttpStatus.BAD_REQUEST,"Company name is required");
  if(in.password().getBytes(StandardCharsets.UTF_8).length>72)throw fail(HttpStatus.BAD_REQUEST,"Password must be 72 UTF-8 bytes or fewer");
  if(users.existsByEmail(email(in.email())))throw fail(HttpStatus.CONFLICT,"Email already registered");
  User u=new User();u.name=clean(in.name());u.email=email(in.email());u.passwordHash=encoder.encode(in.password());u.role=in.role();u.company=clean(in.company());u.verified=u.role==Role.CANDIDATE;
  users.save(u);return new Api.Auth(jwt.issue(u.email),profile(u));
 }
 @Transactional(readOnly=true)
 public Api.Auth login(Api.Login in){
  User u=users.findByEmail(email(in.email())).orElseThrow(()->fail(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
  if(in.password().getBytes(StandardCharsets.UTF_8).length>72||!encoder.matches(in.password(),u.passwordHash))throw fail(HttpStatus.UNAUTHORIZED,"Invalid email or password");
  return new Api.Auth(jwt.issue(u.email),profile(u));
 }
 @Transactional(readOnly=true) public Api.Profile me(String email){return profile(actor(email));}
 public Api.Profile updateProfile(String email,Api.ProfileInput in){
  User u=actor(email);u.name=clean(in.name());u.location=clean(in.location());u.bio=clean(in.bio());
  if(u.role==Role.CANDIDATE){u.education=clean(in.education());u.skills=String.join(", ",matcher.parse(in.skills()));u.experienceYears=in.experienceYears();}
  if(u.role==Role.RECRUITER&&!clean(in.company()).equals(u.company)){
   if(clean(in.company()).isBlank())throw fail(HttpStatus.BAD_REQUEST,"Company name is required");
   u.company=clean(in.company());u.verified=false;
  }
  return profile(u);
 }
 @Transactional(readOnly=true)
 public Api.Page<Api.JobView> search(String q,String type,String location,int page,int size){
  String term=clean(q).toLowerCase(Locale.ROOT),loc=clean(location).toLowerCase(Locale.ROOT);
  int p=Math.max(0,Math.min(page,10000)),s=Math.max(1,Math.min(size,50));
  var all=jobs.findByActiveTrueAndRecruiter_VerifiedTrueOrderByCreatedAtDesc().stream()
   .filter(j->(j.title+" "+j.recruiter.company+" "+j.skills+" "+j.description).toLowerCase(Locale.ROOT).contains(term))
   .filter(j->clean(type).isBlank()||j.type.equalsIgnoreCase(type))
   .filter(j->j.location.toLowerCase(Locale.ROOT).contains(loc)).toList();
  return new Api.Page<>(all.stream().skip((long)p*s).limit(s).map(this::view).toList(),p,s,all.size());
 }
 @Transactional(readOnly=true) public Api.JobView publicJob(long id){Job j=job(id);if(!j.active||!j.recruiter.verified)throw fail(HttpStatus.NOT_FOUND,"Job not found");return view(j);}
 @Transactional(readOnly=true) public List<Api.JobView> myJobs(String email){User u=actor(email);require(u,Role.RECRUITER);return jobs.findByRecruiter_IdOrderByCreatedAtDesc(u.id).stream().map(this::view).toList();}
 private void fill(Job j,Api.JobInput in){
  if(matcher.parse(in.skills()).isEmpty())throw fail(HttpStatus.BAD_REQUEST,"Include at least one required skill");
  j.title=clean(in.title());j.location=clean(in.location());j.type=clean(in.type());j.salary=clean(in.salary());j.level=clean(in.level());j.skills=String.join(", ",matcher.parse(in.skills()));j.description=clean(in.description());
 }
 public Api.JobView createJob(String email,Api.JobInput in){User u=actor(email);recruiter(u);Job j=new Job();j.recruiter=u;fill(j,in);return view(jobs.save(j));}
 private void owns(User u,Job j){if(!Objects.equals(u.id,j.recruiter.id))throw fail(HttpStatus.FORBIDDEN,"You do not own this job");}
 public Api.JobView editJob(String email,long id,Api.JobInput in){User u=actor(email);recruiter(u);Job j=job(id);owns(u,j);fill(j,in);return view(j);}
 public Api.JobView setActive(String email,long id,boolean active){
  User u=actor(email);Job j=job(id);
  if(u.role!=Role.ADMIN){recruiter(u);owns(u,j);}j.active=active;return view(j);
 }
 public Api.ResumeView upload(String email,MultipartFile file){
  User u=actor(email);require(u,Role.CANDIDATE);
  if(file.isEmpty()||file.getSize()>5_242_880)throw fail(HttpStatus.BAD_REQUEST,"Choose a PDF up to 5 MB");
  try{
   byte[] bytes=file.getBytes();
   if(bytes.length<5||!new String(bytes,0,5,StandardCharsets.US_ASCII).equals("%PDF-"))throw fail(HttpStatus.BAD_REQUEST,"Only valid PDF files are accepted");
   String text;
   try(var doc=Loader.loadPDF(bytes)){if(doc.isEncrypted()||doc.getNumberOfPages()>30)throw fail(HttpStatus.BAD_REQUEST,"Use an unlocked PDF with at most 30 pages");text=new PDFTextStripper().getText(doc).strip();}
   if(text.isBlank())throw fail(HttpStatus.BAD_REQUEST,"No text extracted. Use a text-based PDF rather than a scanned image.");
   if(text.length()>100000)throw fail(HttpStatus.BAD_REQUEST,"Resume text is too long");
   Resume r=resumes.findByCandidate_Id(u.id).orElseGet(Resume::new);r.candidate=u;r.pdf=bytes;r.extractedText=text;r.updatedAt=Instant.now();
   String name=clean(file.getOriginalFilename()).replaceAll("[^a-zA-Z0-9._-]","_");r.filename=name.length()>170?name.substring(0,166)+".pdf":name;
   if(r.filename.isBlank())r.filename="resume.pdf";return view(resumes.save(r));
  }catch(IOException e){throw fail(HttpStatus.BAD_REQUEST,"Unable to read this PDF");}
 }
 @Transactional(readOnly=true) public Api.ResumeView resumeInfo(String email){User u=actor(email);require(u,Role.CANDIDATE);return view(resume(u.id));}
 private Resume resume(long id){return resumes.findByCandidate_Id(id).orElseThrow(()->fail(HttpStatus.NOT_FOUND,"No resume uploaded"));}
 @Transactional(readOnly=true) public Resume download(String email,long candidateId){
  User u=actor(email);
  if(!(u.role==Role.CANDIDATE&&u.id.equals(candidateId))&&!(u.role==Role.RECRUITER&&u.verified&&applications.existsByCandidate_IdAndJob_Recruiter_Id(candidateId,u.id)))
   throw fail(HttpStatus.FORBIDDEN,"You may only access your own resume or a resume submitted to your job.");
  return resume(candidateId);
 }
 public void deleteResume(String email){User u=actor(email);require(u,Role.CANDIDATE);resumes.findByCandidate_Id(u.id).ifPresent(resumes::delete);}
 @Transactional(readOnly=true) public Api.Match match(String email,long id){
  User u=actor(email);require(u,Role.CANDIDATE);Job j=job(id);if(!j.active||!j.recruiter.verified)throw fail(HttpStatus.NOT_FOUND,"Job not found");
  return matcher.match(j.skills,u.skills,resumes.findByCandidate_Id(u.id).map(r->r.extractedText).orElse(""));
 }
 public Api.ApplicationView apply(String email,long id,Api.Apply in){
  User u=actor(email);require(u,Role.CANDIDATE);Job j=job(id);
  if(!j.active||!j.recruiter.verified)throw fail(HttpStatus.CONFLICT,"This role is no longer accepting applications");
  if(resumes.findByCandidate_Id(u.id).isEmpty())throw fail(HttpStatus.BAD_REQUEST,"Upload a resume before applying");
  if(applications.existsByJob_IdAndCandidate_Id(id,u.id))throw fail(HttpStatus.CONFLICT,"You already applied for this role");
  JobApplication a=new JobApplication();a.job=j;a.candidate=u;a.coverLetter=clean(in.coverLetter());applications.save(a);
  notify(u,"Application submitted for "+j.title);notify(j.recruiter,"New application for "+j.title+" from "+u.name);return view(a);
 }
 @Transactional(readOnly=true) public List<Api.ApplicationView> myApplications(String email){
  User u=actor(email);require(u,Role.CANDIDATE);return applications.findByCandidate_IdOrderByAppliedAtDesc(u.id).stream().map(this::view).toList();
 }
 @Transactional(readOnly=true) public List<Api.ApplicationView> applicants(String email,Long jobId,String skill){
  User u=actor(email);recruiter(u);String filter=clean(skill).toLowerCase(Locale.ROOT);
  return applications.findByJob_Recruiter_IdOrderByAppliedAtDesc(u.id).stream().filter(a->jobId==null||a.job.id.equals(jobId))
  .filter(a->filter.isBlank()||a.candidate.skills.toLowerCase(Locale.ROOT).contains(filter)).map(this::view).toList();
 }
 public Api.ApplicationView status(String email,long id,ApplicationStatus next){
  User u=actor(email);JobApplication a=application(id);
  if(u.role==Role.CANDIDATE){
   if(!u.id.equals(a.candidate.id)||next!=ApplicationStatus.WITHDRAWN)throw fail(HttpStatus.FORBIDDEN,"Access denied");
   if(EnumSet.of(ApplicationStatus.OFFERED,ApplicationStatus.REJECTED,ApplicationStatus.WITHDRAWN).contains(a.status))throw fail(HttpStatus.CONFLICT,"This application is closed");
  }else{
   recruiter(u);owns(u,a.job);
   boolean allowed=switch(a.status){
    case APPLIED -> next==ApplicationStatus.SHORTLISTED||next==ApplicationStatus.REJECTED;
    case SHORTLISTED,INTERVIEW -> next==ApplicationStatus.OFFERED||next==ApplicationStatus.REJECTED;
    default -> false;
   };if(!allowed)throw fail(HttpStatus.CONFLICT,"Invalid application status transition");
  }
  a.status=next;a.updatedAt=Instant.now();notify(a.candidate,"Application for "+a.job.title+" is now "+next.name().toLowerCase(Locale.ROOT));
  if(next==ApplicationStatus.WITHDRAWN)notify(a.job.recruiter,a.candidate.name+" withdrew from "+a.job.title);
  return view(a);
 }
 public Api.ApplicationView interview(String email,long id,Api.Interview in){
  User u=actor(email);recruiter(u);JobApplication a=application(id);owns(u,a.job);
  if(a.status!=ApplicationStatus.SHORTLISTED&&a.status!=ApplicationStatus.INTERVIEW)throw fail(HttpStatus.CONFLICT,"Shortlist the candidate before scheduling");
  try{var uri=java.net.URI.create(in.meetingLink());if(!"https".equalsIgnoreCase(uri.getScheme())||uri.getHost()==null)throw new IllegalArgumentException();}
  catch(IllegalArgumentException e){throw fail(HttpStatus.BAD_REQUEST,"Provide a valid HTTPS meeting link");}
  a.status=ApplicationStatus.INTERVIEW;a.interviewAt=in.interviewAt();a.meetingLink=in.meetingLink();a.interviewNotes=clean(in.notes());a.updatedAt=Instant.now();
  notify(a.candidate,"Interview scheduled for "+a.job.title+" on "+a.interviewAt);return view(a);
 }
 @Transactional(readOnly=true) public List<Api.Profile> adminUsers(String email){require(actor(email),Role.ADMIN);return users.findAllByOrderByCreatedAtDesc().stream().map(this::profile).toList();}
 @Transactional(readOnly=true) public List<Api.JobView> adminJobs(String email){require(actor(email),Role.ADMIN);return jobs.findAllByOrderByCreatedAtDesc().stream().map(this::view).toList();}
 public Api.Profile verify(String email,long id,boolean verified){
  require(actor(email),Role.ADMIN);User u=users.findById(id).orElseThrow(()->fail(HttpStatus.NOT_FOUND,"User not found"));require(u,Role.RECRUITER);
  u.verified=verified;notify(u,verified?"Your recruiter account has been verified":"Your recruiter verification was revoked");return profile(u);
 }
 @Transactional(readOnly=true) public List<Api.Note> notes(String email){
  User u=actor(email);return notifications.findTop50ByUser_IdOrderByCreatedAtDesc(u.id).stream().map(n->new Api.Note(n.id,n.message,n.seen,n.createdAt)).toList();
 }
 public void markRead(String email){User u=actor(email);notifications.findTop50ByUser_IdOrderByCreatedAtDesc(u.id).forEach(n->n.seen=true);}
}
