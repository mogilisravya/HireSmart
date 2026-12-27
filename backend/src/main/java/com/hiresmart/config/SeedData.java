package com.hiresmart.config;
import com.hiresmart.entity.*;
import com.hiresmart.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component
public class SeedData implements CommandLineRunner {
 private final UserRepository users;private final JobRepository jobs;private final PasswordEncoder password;
 private final boolean seed;private final String adminEmail,adminPassword;
 public SeedData(UserRepository users,JobRepository jobs,PasswordEncoder password,@Value("${app.seed}") boolean seed,
 @Value("${app.admin-email}") String adminEmail,@Value("${app.admin-password}") String adminPassword){this.users=users;this.jobs=jobs;this.password=password;this.seed=seed;this.adminEmail=adminEmail;this.adminPassword=adminPassword;}
 @Transactional public void run(String... args){
  if(!adminEmail.isBlank()&&!adminPassword.isBlank()){
   if(adminPassword.length()<12)throw new IllegalStateException("ADMIN_PASSWORD must contain at least 12 characters");
   create("Administrator",adminEmail.toLowerCase(java.util.Locale.ROOT),adminPassword,Role.ADMIN,"");
  }
  if(!seed)return;
  User c=create("Sravya Rao","candidate@hiresmart.demo","Demo1234!",Role.CANDIDATE,"");
  if(c.skills.isBlank()){c.skills="Java, Spring Boot, React, MySQL, HTML, CSS, Git";c.location="Hyderabad";c.education="B.Tech Computer Science";c.bio="Java full stack developer interested in building practical web applications.";}
  User r=create("Maya Sharma","recruiter@hiresmart.demo","Demo1234!",Role.RECRUITER,"Northstar Labs");
  User r2=create("Arjun Mehta","talent@hiresmart.demo","Demo1234!",Role.RECRUITER,"Vertex Works");
  create("HireSmart Admin","admin@hiresmart.demo","Demo1234!",Role.ADMIN,"");
  if(jobs.count()>0)return;
  job(r,"Java Full Stack Developer","Hyderabad, India","Full-time","₹5–8 LPA","Entry level","Java, Spring Boot, React, MySQL, Docker","Build reliable web applications alongside our product engineering team. Design REST APIs, collaborate with designers, write tests, and ship features end to end.\n\nWhat you'll do\n• Develop Spring Boot services and React interfaces\n• Work with relational databases and Git\n• Participate in code reviews and agile planning.");
  job(r2,"Backend Developer","Remote","Full-time","₹6–9 LPA","Entry level","Java, Spring Boot, PostgreSQL, REST API, Git","Help design secure backend systems. Build APIs, optimize database queries and write clean, testable Java code.");
  job(r,"Frontend Engineer","Bengaluru, India","Full-time","₹5–7 LPA","Entry level","React, JavaScript, HTML, CSS, TypeScript","Create accessible, responsive interfaces for our customer-facing product. Collaborate with design and backend engineers.");
  job(r2,"Software Engineering Intern","Pune, India","Internship","₹20–30k / month","Internship","Java, SQL, Git","Join our engineering team as an intern. Learn through real feature work, mentorship and code reviews.");
  job(r,"Cloud Application Developer","Remote","Full-time","₹8–12 LPA","Mid level","Java, Docker, Kubernetes, Spring Boot, Git","Develop cloud-ready services, containerize applications, improve deployment pipelines and support reliable releases.");
  job(r2,"QA Automation Engineer","Hyderabad, India","Full-time","₹4–6 LPA","Entry level","Java, Selenium, JUnit, SQL","Build automated tests for web applications, report defects and collaborate closely with software engineering teams.");
 }
 private User create(String name,String email,String secret,Role role,String company){
  return users.findByEmail(email).orElseGet(()->{User u=new User();u.name=name;u.email=email;u.passwordHash=password.encode(secret);u.role=role;u.company=company;u.verified=true;return users.save(u);});
 }
 private void job(User r,String title,String loc,String type,String salary,String level,String skills,String description){
  Job j=new Job();j.recruiter=r;j.title=title;j.location=loc;j.type=type;j.salary=salary;j.level=level;j.skills=skills;j.description=description;jobs.save(j);
 }
}
