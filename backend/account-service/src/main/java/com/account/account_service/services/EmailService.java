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

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public boolean sendVerificationEmail(String email, String username, String token) {
        try {
            LOGGER.info("Sending verification email to: " + email);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(email);
            helper.setSubject("Welcome to AstroVerse - Verify Your Account");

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
                    "            <h2>Hello, " + username + "! 👋</h2>" +
                    "            <p>Thank you for joining AstroVerse. We're excited to have you on board!</p>" +
                    "            <p>To complete your registration and activate your account, please verify your email address by clicking the button below:</p>"
                    +
                    "            <div style=\"text-align: center;\">" +
                    "                <a href='" + verificationUrl + "' class=\"button\">Verify My Account</a>" +
                    "            </div>" +
                    "            <p>This link will expire in 2 minutes. If you didn't create an account with AstroVerse, please ignore this email.</p>"
                    +
                    "            <p>After verification, you'll have full access to explore the universe with us!</p>" +
                    "        </div>" +
                    "        <div class=\"footer\">" +
                    "            <p>© " + java.time.Year.now().getValue() + " AstroVerse. All rights reserved.</p>" +
                    "            <p>If you have any questions, please contact our support team at <a href=\"mailto:support@astroverse.com\">support@astroverse.com</a></p>"
                    +
                    "            <p><small>This is an automated message, please do not reply to this email.</small></p>"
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
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(email);
            helper.setSubject("AstroVerse - Reset Your Password");

            String resetUrl = frontendUrl + "/reset-password?token=" + token; // ! this is the endpoint of
                                                                                      // frontend to reset the password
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
                    "            <h2>Hello, " + username + "!</h2>" +
                    "            <p>We received a request to reset your password for your AstroVerse account.</p>" +
                    "            <p>To set a new password, please click the button below:</p>" +
                    "            <div style=\"text-align: center;\">" +
                    "                <a href='" + resetUrl + "' class=\"button\">Reset My Password</a>" +
                    "            </div>" +
                    "            <p class=\"alert\">This link will expire in 15 minutes for security reasons.</p>" +
                    "            <p>If you didn't request a password reset, please ignore this email or contact our support team immediately if you believe your account may be compromised.</p>"
                    +
                    "            <p>Your account security is important to us!</p>" +
                    "        </div>" +
                    "        <div class=\"footer\">" +
                    "            <p>© " + java.time.Year.now().getValue() + " AstroVerse. All rights reserved.</p>" +
                    "            <p>If you have any questions, please contact our support team at <a href=\"mailto:support@astroverse.com\">support@astroverse.com</a></p>"
                    +
                    "            <p><small>This is an automated message, please do not reply to this email.</small></p>"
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
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(email);
            helper.setSubject("AstroVerse - Your Account Password");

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
                    "            <h2>Hello, " + username + "!</h2>" +
                    "            <p>Your AstroVerse account has been created successfully.</p>" +
                    "            <p>Here is your automatically generated password:</p>" +
                    "            <div class=\"password-box\">" + password + "</div>" +
                    "            <p class=\"alert\">For security reasons, please change this password immediately after your first login.</p>"
                    +
                    "            <p>Never share your password with anyone. AstroVerse support will never ask for your password.</p>"
                    +
                    "        </div>" +
                    "        <div class=\"footer\">" +
                    "            <p>© " + java.time.Year.now().getValue() + " AstroVerse. All rights reserved.</p>" +
                    "            <p>If you have any questions, please contact our support team at <a href=\"mailto:support@astroverse.com\">support@astroverse.com</a></p>"
                    +
                    "            <p><small>This is an automated message, please do not reply to this email.</small></p>"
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

    public boolean sendWelcomeEmailWithRecoveryCode(String email, String username, String recoveryCode,
            String password) {
        try {
            LOGGER.info("Sending welcome email with recovery code to: " + email);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(email);
            helper.setSubject("Welcome to AstroVerse - Your Journey Begins!");

            // Create recovery code file attachment
            String recoveryFileName = "astroverse_recovery_code.txt";
            String recoveryContent = "AstroVerse Account Recovery Code\n" +
                    "================================\n\n" +
                    "Username: " + username + "\n" +
                    "Recovery Code: " + recoveryCode + "\n\n" +
                    "IMPORTANT: Keep this file in a secure location. You will need this code if you ever lose access to your account.\n"
                    +
                    "Do not share this code with anyone. AstroVerse support will never ask for your recovery code.";

            // Add attachment
            helper.addAttachment(recoveryFileName, new ByteArrayResource(recoveryContent.getBytes()));

            // Create email body
            String loginUrl = baseUrl + "/login";
            StringBuilder htmlContentBuilder = new StringBuilder();
            htmlContentBuilder.append("<!DOCTYPE html>")
                    .append("<html>")
                    .append("<head>")
                    .append("    <meta charset=\"UTF-8\">")
                    .append("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
                    .append("    <style>")
                    .append("        body { font-family: Arial, sans-serif; margin: 0; padding: 0; color: #333; line-height: 1.6; }")
                    .append("        .container { max-width: 600px; margin: 0 auto; padding: 20px; }")
                    .append("        .header { background-color: #1a237e; padding: 20px; text-align: center; color: white; border-radius: 5px 5px 0 0; }")
                    .append("        .content { background-color: #f9f9f9; padding: 20px; border-left: 1px solid #ddd; border-right: 1px solid #ddd; }")
                    .append("        .button { display: inline-block; background-color:rgb(202, 182, 254); color: white; padding: 12px 24px; text-decoration: none; border-radius: 4px; margin: 20px 0; font-weight: bold; }")
                    .append("        .footer { background-color: #f1f1f1; padding: 15px; text-align: center; font-size: 12px; color: #777; border-radius: 0 0 5px 5px; border: 1px solid #ddd; }")
                    .append("        .logo { max-width: 150px; }")
                    .append("        .info-box { background-color: #e3f2fd; padding: 15px; border-radius: 4px; margin: 15px 0; }")
                    .append("        .password-box { background-color: #e8eaf6; border: 1px dashed #3f51b5; padding: 15px; border-radius: 5px; font-family: monospace; font-size: 18px; text-align: center; margin: 20px 0; }")
                    .append("        .alert { color: #721c24; background-color: #f8d7da; padding: 10px; border-radius: 4px; margin: 15px 0; }")
                    .append("    </style>")
                    .append("</head>")
                    .append("<body>")
                    .append("    <div class=\"container\">")
                    .append("        <div class=\"header\">")
                    .append("            <h1>🌌 AstroVerse</h1>")
                    .append("        </div>")
                    .append("        <div class=\"content\">")
                    .append("            <h2>Welcome to AstroVerse, ").append(username).append("! 🎉</h2>")
                    .append("            <p>Congratulations on joining our community of space enthusiasts and explorers!</p>")
                    .append("            <p>Your journey through the cosmos begins today, and we're thrilled to have you on board.</p>");

            // Conditionally include password information
            if (password != null && !password.isEmpty()) {
                htmlContentBuilder.append("            <p>Here is your automatically generated password:</p>")
                        .append("            <div class=\"password-box\">").append(password).append("</div>")
                        .append("            <p class=\"alert\">For security reasons, please change this password immediately after your first login.</p>")
                        .append("            <p>Never share your password with anyone. AstroVerse support will never ask for your password.</p>");
            }

            htmlContentBuilder.append("            <div class=\"info-box\">")
                    .append("                <strong>Important:</strong> We've attached a recovery code file to this email. Please download and store it in a secure location. This code will help you recover your account if you ever lose access.")
                    .append("            </div>")
                    .append("            <p>Ready to start exploring?</p>")
                    .append("            <div style=\"text-align: center;\">")
                    .append("                <a href='").append(loginUrl).append("' class=\"button\">Log In Now</a>")
                    .append("            </div>")
                    .append("            <p>We can't wait to see your contributions to our growing community!</p>")
                    .append("        </div>")
                    .append("        <div class=\"footer\">")
                    .append("            <p>© ").append(java.time.Year.now().getValue())
                    .append(" AstroVerse. All rights reserved.</p>")
                    .append("            <p>If you have any questions, please contact our support team at <a href=\"mailto:support@astroverse.com\">support@astroverse.com</a></p>")
                    .append("            <p><small>This is an automated message, please do not reply to this email.</small></p>")
                    .append("        </div>")
                    .append("    </div>")
                    .append("</body>")
                    .append("</html>");

            helper.setText(htmlContentBuilder.toString(), true);
            mailSender.send(message);

            LOGGER.info("Welcome email with recovery code sent successfully");
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to send welcome email with recovery code: " + e.getMessage(), e);
            return false;
        }
    }
}