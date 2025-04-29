package com.account.account_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.base-url}")
    private String baseUrl;

    public boolean sendVerificationEmail(String email, String username, String token) {
        try {
            LOGGER.info("Sending verification email to: " + email);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("Chào mừng đến với AstroVerse - Xác thực tài khoản của bạn");

            String verificationUrl = baseUrl + "/api/v1/auth/verify?token=" + token;
            String htmlContent = "<!DOCTYPE html>" +
                    "<html>" +
                    "<head>" +
                    "    <meta charset=\"UTF-8\">" +
                    "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">" +
                    "    <style>" +
                    "        body { font-family: Arial, sans-serif; margin: 0; padding: 0; color: #333; line-height: 1.6; }"
                    +
                    "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                    "        .header { background-color: #1a237e; padding: 20px; text-align: center; color: white; border-radius: 5px 5px 0 0; }"
                    +
                    "        .content { background-color: #f9f9f9; padding: 20px; border-left: 1px solid #ddd; border-right: 1px solid #ddd; }"
                    +
                    "        .button { display: inline-block; background-color:rgb(221, 208, 255); color: white; padding: 12px 24px; text-decoration: none; border-radius: 4px; margin: 20px 0; font-weight: bold; }"
                    +
                    "        .footer { background-color: #f1f1f1; padding: 15px; text-align: center; font-size: 12px; color: #777; border-radius: 0 0 5px 5px; border: 1px solid #ddd; }"
                    +
                    "        .logo { max-width: 150px; }" +
                    "    </style>" +
                    "</head>" +
                    "<body>" +
                    "    <div class=\"container\">" +
                    "        <div class=\"header\">" +
                    "            <h1>🌌 AstroVerse</h1>" +
                    "        </div>" +
                    "        <div class=\"content\">" +
                    "            <h2>Xin chào, " + username + "! 👋</h2>" +
                    "            <p>Cảm ơn bạn đã tham gia AstroVerse. Chúng tôi rất vui mừng khi có bạn!</p>" +
                    "            <p>Để hoàn tất đăng ký và kích hoạt tài khoản, vui lòng xác minh địa chỉ email của bạn bằng cách nhấp vào nút bên dưới:</p>"
                    +
                    "            <div style=\"text-align: center;\">" +
                    "                <a href='" + verificationUrl + "' class=\"button\">Xác thực tài khoản</a>" +
                    "            </div>" +
                    "            <p>Liên kết này sẽ hết hạn trong vòng 2 phút. Nếu bạn không tạo tài khoản với AstroVerse, vui lòng bỏ qua email này.</p>"
                    +
                    "            <p>Sau khi xác minh, bạn sẽ có quyền truy cập đầy đủ để khám phá vũ trụ cùng chúng tôi!</p>" +
                    "        </div>" +
                    "        <div class=\"footer\">" +
                    "            <p>© " + java.time.Year.now().getValue() + " AstroVerse. Tất cả các quyền được bảo lưu.</p>" +
                    "            <p>Nếu bạn có bất kỳ câu hỏi nào, vui lòng liên hệ với đội hỗ trợ của chúng tôi tại <a href=\"mailto:support@astroverse.com\">support@astroverse.com</a></p>"
                    +
                    "            <p><small>Đây là tin nhắn tự động, vui lòng không trả lời email này.</small></p>"
                    +
                    "        </div>" +
                    "    </div>" +
                    "</body>" +
                    "</html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);

            LOGGER.info("Verification email sent successfully");
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean sendPasswordResetEmail(String email, String username, String token) {
        try {
            LOGGER.info("Sending password reset email to: " + email);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("AstroVerse - Đặt lại mật khẩu của bạn");

            String resetUrl = baseUrl + "/api/v1/auth/reset-password?token=" + token;
            String htmlContent = "<!DOCTYPE html>" +
                    "<html>" +
                    "<head>" +
                    "    <meta charset=\"UTF-8\">" +
                    "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">" +
                    "    <style>" +
                    "        body { font-family: Arial, sans-serif; margin: 0; padding: 0; color: #333; line-height: 1.6; }"
                    +
                    "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                    "        .header { background-color: #1a237e; padding: 20px; text-align: center; color: white; border-radius: 5px 5px 0 0; }"
                    +
                    "        .content { background-color: #f9f9f9; padding: 20px; border-left: 1px solid #ddd; border-right: 1px solid #ddd; }"
                    +
                    "        .button { display: inline-block; background-color:rgb(202, 182, 254); color: white; padding: 12px 24px; text-decoration: none; border-radius: 4px; margin: 20px 0; font-weight: bold; }"
                    +
                    "        .footer { background-color: #f1f1f1; padding: 15px; text-align: center; font-size: 12px; color: #777; border-radius: 0 0 5px 5px; border: 1px solid #ddd; }"
                    +
                    "        .logo { max-width: 150px; }" +
                    "        .alert { color: #721c24; background-color: #f8d7da; padding: 10px; border-radius: 4px; margin: 15px 0; }"
                    +
                    "    </style>" +
                    "</head>" +
                    "<body>" +
                    "    <div class=\"container\">" +
                    "        <div class=\"header\">" +
                    "            <h1>🌌 AstroVerse</h1>" +
                    "        </div>" +
                    "        <div class=\"content\">" +
                    "            <h2>Xin chào, " + username + "!</h2>" +
                    "            <p>Chúng tôi đã nhận được yêu cầu đặt lại mật khẩu cho tài khoản AstroVerse của bạn.</p>" +
                    "            <p>Để đặt mật khẩu mới, vui lòng nhấp vào nút bên dưới:</p>" +
                    "            <div style=\"text-align: center;\">" +
                    "                <a href='" + resetUrl + "' class=\"button\">Đặt lại mật khẩu</a>" +
                    "            </div>" +
                    "            <p class=\"alert\">Liên kết này sẽ hết hạn trong 15 phút vì lý do bảo mật.</p>" +
                    "            <p>Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này hoặc liên hệ ngay với đội hỗ trợ của chúng tôi nếu bạn cho rằng tài khoản của mình có thể đã bị xâm phạm.</p>"
                    +
                    "            <p>Bảo mật tài khoản của bạn là điều quan trọng đối với chúng tôi!</p>" +
                    "        </div>" +
                    "        <div class=\"footer\">" +
                    "            <p>© " + java.time.Year.now().getValue() + " AstroVerse. Tất cả các quyền được bảo lưu.</p>" +
                    "            <p>Nếu bạn có bất kỳ câu hỏi nào, vui lòng liên hệ với đội hỗ trợ của chúng tôi tại <a href=\"mailto:support@astroverse.com\">support@astroverse.com</a></p>"
                    +
                    "            <p><small>Đây là tin nhắn tự động, vui lòng không trả lời email này.</small></p>"
                    +
                    "        </div>" +
                    "    </div>" +
                    "</body>" +
                    "</html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);

            LOGGER.info("Password reset email sent successfully");
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to send password reset email: " + e.getMessage(), e);
            return false;
        }
    }

    public boolean sendPasswordEmail(String email, String username, String password) {
        try {
            LOGGER.info("Sending password email to: " + email);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("AstroVerse - Mật khẩu tài khoản của bạn");

            String loginUrl = baseUrl + "/login";
            String htmlContent = "<!DOCTYPE html>" +
                    "<html>" +
                    "<head>" +
                    "    <meta charset=\"UTF-8\">" +
                    "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">" +
                    "    <style>" +
                    "        body { font-family: Arial, sans-serif; margin: 0; padding: 0; color: #333; line-height: 1.6; }"
                    +
                    "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                    "        .header { background-color: #1a237e; padding: 20px; text-align: center; color: white; border-radius: 5px 5px 0 0; }"
                    +
                    "        .content { background-color: #f9f9f9; padding: 20px; border-left: 1px solid #ddd; border-right: 1px solid #ddd; }"
                    +
                    "        .button { display: inline-block; background-color:rgb(202, 183, 255); color: white; padding: 12px 24px; text-decoration: none; border-radius: 4px; margin: 20px 0; font-weight: bold; }"
                    +
                    "        .footer { background-color: #f1f1f1; padding: 15px; text-align: center; font-size: 12px; color: #777; border-radius: 0 0 5px 5px; border: 1px solid #ddd; }"
                    +
                    "        .password-box { background-color: #e8eaf6; border: 1px dashed #3f51b5; padding: 15px; border-radius: 5px; font-family: monospace; font-size: 18px; text-align: center; margin: 20px 0; }"
                    +
                    "        .alert { color: #721c24; background-color: #f8d7da; padding: 10px; border-radius: 4px; margin: 15px 0; }"
                    +
                    "    </style>" +
                    "</head>" +
                    "<body>" +
                    "    <div class=\"container\">" +
                    "        <div class=\"header\">" +
                    "            <h1>🌌 AstroVerse</h1>" +
                    "        </div>" +
                    "        <div class=\"content\">" +
                    "            <h2>Xin chào, " + username + "!</h2>" +
                    "            <p>Tài khoản AstroVerse của bạn đã được tạo thành công.</p>" +
                    "            <p>Đây là mật khẩu được tạo tự động của bạn:</p>" +
                    "            <div class=\"password-box\">" + password + "</div>" +
                    "            <p class=\"alert\">Vì lý do bảo mật, vui lòng thay đổi mật khẩu này ngay sau lần đăng nhập đầu tiên của bạn.</p>"
                    +
                    "            <p>Không bao giờ chia sẻ mật khẩu của bạn với bất kỳ ai. Bộ phận hỗ trợ của AstroVerse sẽ không bao giờ yêu cầu mật khẩu của bạn.</p>"
                    +
                    "        </div>" +
                    "        <div class=\"footer\">" +
                    "            <p>© " + java.time.Year.now().getValue() + " AstroVerse. Tất cả các quyền được bảo lưu.</p>" +
                    "            <p>Nếu bạn có bất kỳ câu hỏi nào, vui lòng liên hệ với đội hỗ trợ của chúng tôi tại <a href=\"mailto:support@astroverse.com\">support@astroverse.com</a></p>"
                    +
                    "            <p><small>Đây là tin nhắn tự động, vui lòng không trả lời email này.</small></p>"
                    +
                    "        </div>" +
                    "    </div>" +
                    "</body>" +
                    "</html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);

            LOGGER.info("Password email sent successfully");
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to send password email: " + e.getMessage(), e);
            return false;
        }
    }

    public boolean sendWelcomeEmailWithRecoveryCode(String email, String username, String recoveryCode) {
        try {
            LOGGER.info("Sending welcome email with recovery code to: " + email);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("Chào mừng đến với AstroVerse - Hành trình của bạn bắt đầu!");

            // Create recovery code file attachment
            String recoveryFileName = "astroverse_ma_khoi_phuc.txt";
            String recoveryContent = "Mã Khôi Phục Tài Khoản AstroVerse\n" +
                    "================================\n\n" +
                    "Tên người dùng: " + username + "\n" +
                    "Mã khôi phục: " + recoveryCode + "\n\n" +
                    "QUAN TRỌNG: Hãy lưu giữ tập tin này ở một vị trí an toàn. Bạn sẽ cần mã này nếu bạn mất quyền truy cập vào tài khoản của mình.\n" +
                    "Không chia sẻ mã này với bất kỳ ai. Bộ phận hỗ trợ của AstroVerse sẽ không bao giờ yêu cầu mã khôi phục của bạn.";

            // Add attachment
            helper.addAttachment(recoveryFileName, new ByteArrayResource(recoveryContent.getBytes("UTF-8")));

            // Create email body
            String loginUrl = baseUrl + "/login";
            String htmlContent = "<!DOCTYPE html>" +
                    "<html>" +
                    "<head>" +
                    "    <meta charset=\"UTF-8\">" +
                    "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">" +
                    "    <style>" +
                    "        body { font-family: Arial, sans-serif; margin: 0; padding: 0; color: #333; line-height: 1.6; }"
                    +
                    "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                    "        .header { background-color: #1a237e; padding: 20px; text-align: center; color: white; border-radius: 5px 5px 0 0; }"
                    +
                    "        .content { background-color: #f9f9f9; padding: 20px; border-left: 1px solid #ddd; border-right: 1px solid #ddd; }"
                    +
                    "        .button { display: inline-block; background-color:rgb(202, 182, 254); color: white; padding: 12px 24px; text-decoration: none; border-radius: 4px; margin: 20px 0; font-weight: bold; }"
                    +
                    "        .footer { background-color: #f1f1f1; padding: 15px; text-align: center; font-size: 12px; color: #777; border-radius: 0 0 5px 5px; border: 1px solid #ddd; }"
                    +
                    "        .logo { max-width: 150px; }" +
                    "        .info-box { background-color: #e3f2fd; padding: 15px; border-radius: 4px; margin: 15px 0; }"
                    +
                    "    </style>" +
                    "</head>" +
                    "<body>" +
                    "    <div class=\"container\">" +
                    "        <div class=\"header\">" +
                    "            <h1>🌌 AstroVerse</h1>" +
                    "        </div>" +
                    "        <div class=\"content\">" +
                    "            <h2>Chào mừng đến với AstroVerse, " + username + "! 🎉</h2>" +
                    "            <p>Chúc mừng bạn đã tham gia cộng đồng những người đam mê và khám phá vũ trụ của chúng tôi!</p>" +
                    "            <p>Hành trình của bạn qua vũ trụ bắt đầu từ hôm nay, và chúng tôi rất vui mừng khi có bạn đồng hành.</p>"
                    +
                    "            <div class=\"info-box\">" +
                    "                <strong>Quan trọng:</strong> Chúng tôi đã đính kèm tệp mã khôi phục vào email này. Vui lòng tải xuống và lưu trữ ở một vị trí an toàn. Mã này sẽ giúp bạn khôi phục tài khoản nếu bạn mất quyền truy cập."
                    +
                    "            </div>" +
                    "            <p>Sẵn sàng bắt đầu khám phá?</p>" +
                    "            <div style=\"text-align: center;\">" +
                    "                <a href='" + loginUrl + "' class=\"button\">Đăng nhập ngay</a>" +
                    "            </div>" +
                    "            <p>Chúng tôi rất mong chờ được thấy những đóng góp của bạn cho cộng đồng ngày càng phát triển của chúng tôi!</p>" +
                    "        </div>" +
                    "        <div class=\"footer\">" +
                    "            <p>© " + java.time.Year.now().getValue() + " AstroVerse. Tất cả các quyền được bảo lưu.</p>" +
                    "            <p>Nếu bạn có bất kỳ câu hỏi nào, vui lòng liên hệ với đội hỗ trợ của chúng tôi tại <a href=\"mailto:support@astroverse.com\">support@astroverse.com</a></p>"
                    +
                    "            <p><small>Đây là tin nhắn tự động, vui lòng không trả lời email này.</small></p>"
                    +
                    "        </div>" +
                    "    </div>" +
                    "</body>" +
                    "</html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);

            LOGGER.info("Welcome email with recovery code sent successfully");
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to send welcome email with recovery code: " + e.getMessage(), e);
            return false;
        }
    }
}