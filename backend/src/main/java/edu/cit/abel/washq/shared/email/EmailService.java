package edu.cit.abel.washq.shared.email;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:washq.noreply@gmail.com}")
    private String fromEmail;

    @Value("${app.name:Sudsy}")
    private String appName;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Send a welcome email after successful registration.
     */
    @Async
    public void sendWelcomeEmail(String toEmail, String firstName) {
        String subject = "Welcome to Sudsy";
        String body = buildWelcomeEmail(firstName);
        sendHtmlEmail(toEmail, subject, body);
    }

    /**
     * Send booking confirmation after a booking is created and paid.
     */
    @Async
    public void sendBookingConfirmation(String toEmail, String firstName,
                                         String serviceName, String slotDate,
                                         String slotTime, String totalAmount) {
        String subject = "Booking Confirmed — " + serviceName;
        String body = buildBookingConfirmationEmail(firstName, serviceName, slotDate, slotTime, totalAmount);
        sendHtmlEmail(toEmail, subject, body);
    }

    /**
     * Send order-ready notification when staff sets status to READY_FOR_PICKUP.
     */
    @Async
    public void sendOrderReadyEmail(String toEmail, String firstName,
                                     String serviceName, Long bookingId) {
        String subject = "Your Laundry is Ready for Pickup";
        String body = buildOrderReadyEmail(firstName, serviceName, bookingId);
        sendHtmlEmail(toEmail, subject, body);
    }

    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail, appName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            System.out.println("Email sent to " + to + ": " + subject);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            System.err.println("Failed to send email to " + to + ": " + e.getMessage());
        }
    }

    // ─── HTML Templates ───────────────────────────────────────────────────────────

    private String buildWelcomeEmail(String firstName) {
        return """
            <div style="font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Text', 'Segoe UI', sans-serif; max-width: 600px; margin: 0 auto; background: #F6F9FC; padding: 40px 20px;">
                <div style="background: #1677F2; border-radius: 20px 20px 0 0; padding: 32px; text-align: center;">
                    <h1 style="color: white; margin: 0; font-size: 26px; font-weight: 700; letter-spacing: -0.02em;">Sudsy</h1>
                    <p style="color: rgba(255,255,255,0.88); margin: 6px 0 0; font-size: 14px;">Laundry Slot Reservation</p>
                </div>
                <div style="background: white; padding: 32px; border-radius: 0 0 20px 20px; box-shadow: 0 6px 24px rgba(13,13,15,0.06);">
                    <h2 style="color: #0D0D0F; margin: 0 0 14px; font-size: 20px; font-weight: 600;">Welcome, %s</h2>
                    <p style="color: #48484D; line-height: 1.6; margin: 0 0 16px; font-size: 15px;">
                        Your Sudsy account is ready. Browse laundry services, reserve a 2-hour drop-off slot,
                        and track your wash cycle in one place.
                    </p>
                    <p style="color: #48484D; line-height: 1.6; margin: 0 0 24px; font-size: 15px;">
                        Sign in whenever you are ready to book your first load.
                    </p>
                    <div style="text-align: center;">
                        <a href="http://localhost:5173/login" style="display: inline-block; background: #1677F2; color: white; text-decoration: none; padding: 12px 28px; border-radius: 999px; font-weight: 600; font-size: 14px;">
                            Book Your First Slot
                        </a>
                    </div>
                </div>
                <p style="text-align: center; color: #6B6B72; font-size: 12px; margin-top: 24px;">
                    © 2026 Sudsy. Cebu City, Philippines.
                </p>
            </div>
            """.formatted(firstName);
    }

    private String buildBookingConfirmationEmail(String firstName, String serviceName,
                                                  String slotDate, String slotTime,
                                                  String totalAmount) {
        return """
            <div style="font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Text', 'Segoe UI', sans-serif; max-width: 600px; margin: 0 auto; background: #F6F9FC; padding: 40px 20px;">
                <div style="background: #1677F2; border-radius: 20px 20px 0 0; padding: 32px; text-align: center;">
                    <h1 style="color: white; margin: 0; font-size: 26px; font-weight: 700; letter-spacing: -0.02em;">Sudsy</h1>
                </div>
                <div style="background: white; padding: 32px; border-radius: 0 0 20px 20px; box-shadow: 0 6px 24px rgba(13,13,15,0.06);">
                    <h2 style="color: #0D0D0F; margin: 0 0 14px; font-size: 20px; font-weight: 600;">Booking Confirmed</h2>
                    <p style="color: #48484D; line-height: 1.6; margin: 0 0 16px; font-size: 15px;">
                        Hi %s, your drop-off slot is locked in. Here is your reservation summary:
                    </p>
                    <div style="background: #F6F9FC; border-radius: 14px; padding: 20px; margin: 0 0 24px;">
                        <table style="width: 100%%; border-collapse: collapse;">
                            <tr><td style="color: #6B6B72; font-size: 12px; padding: 5px 0;">SERVICE</td><td style="color: #0D0D0F; font-weight: 600; text-align: right; padding: 5px 0;">%s</td></tr>
                            <tr><td style="color: #6B6B72; font-size: 12px; padding: 5px 0;">DATE</td><td style="color: #0D0D0F; font-weight: 600; text-align: right; padding: 5px 0;">%s</td></tr>
                            <tr><td style="color: #6B6B72; font-size: 12px; padding: 5px 0;">TIME SLOT</td><td style="color: #0D0D0F; font-weight: 600; text-align: right; padding: 5px 0;">%s</td></tr>
                            <tr><td style="color: #6B6B72; font-size: 12px; padding: 10px 0 4px; border-top: 1px solid #E2E8F0;">TOTAL</td><td style="color: #1677F2; font-weight: 700; font-size: 18px; text-align: right; padding: 10px 0 4px; border-top: 1px solid #E2E8F0;">₱%s</td></tr>
                        </table>
                    </div>
                    <p style="color: #48484D; line-height: 1.6; margin: 0; font-size: 15px;">
                        Track your cycle status anytime from your Sudsy dashboard. We will email you as soon as it is ready for pickup.
                    </p>
                </div>
                <p style="text-align: center; color: #6B6B72; font-size: 12px; margin-top: 24px;">
                    © 2026 Sudsy. Cebu City, Philippines.
                </p>
            </div>
            """.formatted(firstName, serviceName, slotDate, slotTime, totalAmount);
    }

    private String buildOrderReadyEmail(String firstName, String serviceName, Long bookingId) {
        return """
            <div style="font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Text', 'Segoe UI', sans-serif; max-width: 600px; margin: 0 auto; background: #F6F9FC; padding: 40px 20px;">
                <div style="background: #1677F2; border-radius: 20px 20px 0 0; padding: 32px; text-align: center;">
                    <h1 style="color: white; margin: 0; font-size: 26px; font-weight: 700; letter-spacing: -0.02em;">Sudsy</h1>
                    <p style="color: rgba(255,255,255,0.88); margin: 6px 0 0; font-size: 14px;">Ready for Pickup</p>
                </div>
                <div style="background: white; padding: 32px; border-radius: 0 0 20px 20px; box-shadow: 0 6px 24px rgba(13,13,15,0.06);">
                    <h2 style="color: #0D0D0F; margin: 0 0 14px; font-size: 20px; font-weight: 600;">Your Laundry is Ready</h2>
                    <p style="color: #48484D; line-height: 1.6; margin: 0 0 16px; font-size: 15px;">
                        Hi %s, your <strong>%s</strong> order (Booking #%d) is finished and ready for pickup.
                    </p>
                    <p style="color: #48484D; line-height: 1.6; margin: 0 0 24px; font-size: 15px;">
                        Stop by the shop whenever it is convenient to collect your laundry.
                    </p>
                    <div style="text-align: center;">
                        <a href="http://localhost:5173/orders" style="display: inline-block; background: #1677F2; color: white; text-decoration: none; padding: 12px 28px; border-radius: 999px; font-weight: 600; font-size: 14px;">
                            View Order Status
                        </a>
                    </div>
                </div>
                <p style="text-align: center; color: #6B6B72; font-size: 12px; margin-top: 24px;">
                    © 2026 Sudsy. Cebu City, Philippines.
                </p>
            </div>
            """.formatted(firstName, serviceName, bookingId);
    }
}
