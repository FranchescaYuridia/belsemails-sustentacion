package com.belsemerch.mailing.delivery.infrastructure;

import com.belsemerch.mailing.delivery.application.DeliverySource;
import com.belsemerch.mailing.delivery.application.DispatchDelivery;
import com.belsemerch.mailing.delivery.application.DispatchQueue;
import com.belsemerch.mailing.delivery.application.JobStore;
import com.belsemerch.mailing.delivery.application.MailGateway;
import com.belsemerch.mailing.delivery.application.ScheduleDelivery;
import com.belsemerch.mailing.delivery.domain.TemplateRenderer;
import jakarta.mail.internet.AddressException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;

@Configuration(proxyBeanMethods = false)
public class DeliveryConfiguration {
    @Bean
    Clock deliveryClock() {
        return Clock.systemUTC();
    }

    @Bean
    ScheduleDelivery scheduleDelivery(DeliverySource source, JobStore store, Clock clock) {
        return new ScheduleDelivery(source, store, new TemplateRenderer(), clock);
    }

    @Configuration(proxyBeanMethods = false)
    @EnableScheduling
    @ConditionalOnProperty(name = "app.delivery.enabled", havingValue = "true")
    static class WorkerConfiguration {
        @Bean
        MailGateway mailGateway(JavaMailSender sender, @Value("${app.delivery.from}") String from)
                throws AddressException {
            return new SmtpMailGateway(sender, from);
        }

        @Bean
        DispatchDelivery dispatchDelivery(
                DispatchQueue queue, MailGateway gateway, Clock clock,
                @Value("${app.delivery.limit}") int limit,
                @Value("${app.delivery.window}") Duration window,
                @Value("${app.delivery.public-api-url}") URI publicApiUrl) {
            String scheme = publicApiUrl.getScheme();
            if (publicApiUrl.getHost() == null || !("http".equals(scheme) || "https".equals(scheme))
                    || publicApiUrl.getQuery() != null || publicApiUrl.getFragment() != null
                    || publicApiUrl.getUserInfo() != null) {
                throw new IllegalArgumentException("Configura MAIL_PUBLIC_API_URL con la URL pública de la API.");
            }
            String base = publicApiUrl.toASCIIString().replaceAll("/+$", "");
            return new DispatchDelivery(queue, gateway, clock, limit, window, URI.create(base + "/unsubscribe/"));
        }

        @Bean
        DeliveryWorker deliveryWorker(DispatchDelivery dispatchDelivery) {
            return new DeliveryWorker(dispatchDelivery);
        }
    }
}
