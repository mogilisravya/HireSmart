package com.hiresmart.dto;
import com.hiresmart.entity.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
public final class Api {
 private Api(){}
 public record Register(@NotBlank @Size(max=120) String name,@NotBlank @Email @Size(max=180) String email,
  @NotBlank @Size(min=8,max=72) String password,@NotNull Role role,@Size(max=150) String company){}
 public record Login(@NotBlank @Email @Size(max=180) String email,@NotBlank @Size(max=72) String password){}
 public record Auth(String token, Profile user){}
 public record Profile(Long id,String name,String email,Role role,boolean verified,String company,String location,String bio,
   String education,String skills,int experienceYears,boolean hasResume) {}
 public record ProfileInput(@NotBlank @Size(max=120) String name,@Size(max=150) String company,@Size(max=150) String location,
   @Size(max=1000) String bio,@Size(max=500) String education,@Size(max=1500) String skills,@Min(0) @Max(60) int experienceYears){}
 public record JobInput(@NotBlank @Size(max=150) String title,@NotBlank @Size(max=150) String location,
   @NotBlank @Size(max=60) String type,@NotBlank @Size(max=100) String salary,@NotBlank @Size(max=60) String level,
   @NotBlank @Size(max=1500) String skills,@NotBlank @Size(max=6000) String description){}
 public record JobView(Long id,String title,String company,String location,String type,String salary,String level,
   List<String> skills,String description,boolean active,Instant createdAt,Long recruiterId){}
 public record ResumeView(String filename,Instant updatedAt,int textLength){}
 public record Match(int score,List<String> matched,List<String> missing, String method){}
 public record Advice(Match match,String advice,boolean aiGenerated){}
 public record Apply(@Size(max=2000) String coverLetter){}
 public record StatusInput(@NotNull ApplicationStatus status){}
 public record Interview(@NotNull @Future Instant interviewAt,@NotBlank @Size(max=500) String meetingLink,@Size(max=500) String notes){}
 public record ApplicationView(Long id,JobView job,Long candidateId,String candidateName,String candidateSkills,
   boolean hasResume,String coverLetter,ApplicationStatus status,Instant appliedAt,Instant updatedAt,
   Instant interviewAt,String meetingLink,String interviewNotes){}
 public record Note(Long id,String message,boolean seen,Instant createdAt){}
 public record Page<T>(List<T> items,int page,int size,long total){}
 public record Active(boolean active){}
 public record Verify(boolean verified){}
}
