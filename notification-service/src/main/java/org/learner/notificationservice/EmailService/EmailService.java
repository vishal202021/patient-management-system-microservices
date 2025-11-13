package org.learner.notificationservice.EmailService;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {


    private final JavaMailSender mailSender;


    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(String to, String subject, String body) {
      SimpleMailMessage mailMessage = new SimpleMailMessage();
      mailMessage.setTo(to);
      mailMessage.setSubject(subject);
      mailMessage.setText(body);
      mailMessage.setFrom("vishaljadhav55429@gmail.com");
      mailSender.send(mailMessage);
        System.out.println("Email Sent To: " + to);
    }
}
