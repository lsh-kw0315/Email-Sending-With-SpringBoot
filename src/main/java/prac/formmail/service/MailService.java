package prac.formmail.service;

import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMailMessage;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import prac.formmail.controller.FormMail;

@Service
@RequiredArgsConstructor
public class MailService {
    private final JavaMailSender sender;
    @Value("${spring.mail.username}")
    private String receiver;


    public void sendEmail(FormMail formMail){
        try {
            MimeMessage message = sender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message);

            helper.setTo(receiver);
            helper.setSubject(formMail.getTitle());

            //AltBody에 대한 구현

            //alternative: 둘 중 하나만 보여주어라.
            MimeMultipart multipart = new MimeMultipart("alternative");

            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(formMail.getContent(), "UTF-8");

            MimeBodyPart htmlPart = new MimeBodyPart();
            String htmlText=
                    """
                    <b>테스트용 메일입니다</b>
                    <p>%s</p>
                    """.formatted(formMail.getContent());
            htmlPart.setContent(htmlText, "text/html; charset=UTF-8");

            //순서가 중요하다고 한다. plain 텍스트 선, html 후. 처음이 가장 단순하고 갈수록 풍부해야함.
            multipart.addBodyPart(textPart);
            multipart.addBodyPart(htmlPart);

            helper.setFrom(receiver, "홈페이지");
            helper.setReplyTo(formMail.getSender());

            message.setContent(multipart);
            sender.send(message);

        }catch (Exception e){
            e.printStackTrace();
        }
    }

}
