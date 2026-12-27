package com.hiresmart.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.*;
import org.springframework.scheduling.annotation.Async;
import org.slf4j.*;
@Service
public class EmailService {
 public record Event(String to,String message){}
 private final JavaMailSender mail;private final boolean enabled;private final String from;
 private static final Logger log=LoggerFactory.getLogger(EmailService.class);
 public EmailService(JavaMailSender mail,@Value("${app.email-enabled}") boolean enabled,@Value("${app.email-from}") String from){this.mail=mail;this.enabled=enabled;this.from=from;}
 @Async @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
 public void send(Event event){
  if(!enabled)return;
  try{SimpleMailMessage m=new SimpleMailMessage();m.setFrom(from);m.setTo(event.to());m.setSubject("HireSmart application update");m.setText(event.message());mail.send(m);}
  catch(Exception e){log.warn("Optional notification email delivery failed");}
 }
}
