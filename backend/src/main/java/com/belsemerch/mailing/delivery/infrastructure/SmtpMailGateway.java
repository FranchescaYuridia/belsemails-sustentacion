package com.belsemerch.mailing.delivery.infrastructure;

import com.belsemerch.mailing.delivery.application.MailGateway;
import com.belsemerch.mailing.delivery.domain.OutboundMail;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.eclipse.angus.mail.smtp.SMTPAddressFailedException;
import org.eclipse.angus.mail.smtp.SMTPSendFailedException;
import org.jsoup.Jsoup;
import org.jsoup.safety.Cleaner;
import org.jsoup.safety.Safelist;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Locale;

final class SmtpMailGateway implements MailGateway {
    private final JavaMailSender sender;
    private final InternetAddress from;
    private final Cleaner cleaner = new Cleaner(Safelist.relaxed()
            .addTags("div", "span", "hr", "center")
            .addAttributes(":all", "style", "align")
            .addAttributes("img", "width", "height")
            .addProtocols("a", "href", "mailto"));

    SmtpMailGateway(JavaMailSender sender, String from) throws AddressException {
        this.sender = sender;
        this.from = address(from);
    }

    @Override
    public Result send(OutboundMail outgoing) {
        try {
            var message = sender.createMimeMessage();
            var mime = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            mime.setFrom(from);
            mime.setTo(address(outgoing.recipient()));
            mime.setSubject(outgoing.subject());

            var document = cleaner.clean(Jsoup.parseBodyFragment(outgoing.html()));
            document.body().appendElement("p").appendElement("a")
                    .attr("href", outgoing.unsubscribeUrl().toASCIIString()).text("Dejar de recibir correos");
            mime.setText(document.body().text() + "\n\nDejar de recibir correos: " + outgoing.unsubscribeUrl(),
                    document.outerHtml());
            message.setHeader("List-Unsubscribe", "<" + outgoing.unsubscribeUrl().toASCIIString() + ">");
            sender.send(message);
            return Result.ACCEPTED;
        } catch (MessagingException exception) {
            return Result.PERMANENT_REJECTION;
        } catch (MailException exception) {
            return classify(exception);
        }
    }

    private static InternetAddress address(String raw) throws AddressException {
        var address = new InternetAddress(raw, true);
        address.validate();
        if (address.isGroup() || address.getPersonal() != null) {
            throw new AddressException("Se requiere una sola dirección de correo.");
        }
        return address;
    }

    private Result classify(MailException error) {
        var remaining = new ArrayDeque<Throwable>();
        var checked = Collections.newSetFromMap(new IdentityHashMap<Throwable, Boolean>());
        remaining.add(error);

        while (!remaining.isEmpty()) {
            Throwable current = remaining.removeFirst();
            if (!checked.add(current)) {
                continue;
            }
            if (current instanceof SMTPAddressFailedException failure) {
                return smtpResult(failure.getReturnCode());
            }
            if (current instanceof SMTPSendFailedException failure) {
                if (isDeliveryCommand(failure.getCommand())) {
                    return smtpResult(failure.getReturnCode());
                }
            }
            if (current instanceof MailSendException failure) {
                Collections.addAll(remaining, failure.getMessageExceptions());
            }
            if (current instanceof MessagingException failure && failure.getNextException() != null) {
                remaining.add(failure.getNextException());
            }
            if (current.getCause() != null) {
                remaining.add(current.getCause());
            }
        }
        return Result.UNKNOWN;
    }

    private static boolean isDeliveryCommand(String command) {
        if (command == null) {
            return false;
        }
        String verb = command.toUpperCase(Locale.ROOT);
        return verb.startsWith("MAIL FROM:") || verb.startsWith("RCPT TO:")
                || verb.equals("DATA") || verb.equals(".") || verb.startsWith("BDAT ");
    }

    private Result smtpResult(int code) {
        if (code >= 400 && code < 500) {
            return Result.TEMPORARY_REJECTION;
        }
        return code >= 500 && code < 600 ? Result.PERMANENT_REJECTION : Result.UNKNOWN;
    }
}
