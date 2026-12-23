package com.belsemerch.mailing.delivery.domain;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TemplateRenderer {
    private static final Pattern VARIABLE = Pattern.compile("\\{\\{([A-Z_]+)\\}\\}");
    private static final Pattern URL = Pattern.compile("https?://[^\\s<>\\\"']+");
    private static final String ESCAPE_HINT = "Falta un valor para {{%s}}.";

    public String render(CampaignMessage campaign, Recipient recipient) {
        Map<String, String> values = Map.of(
                "CAMPAIGN_NAME", escape(campaign.name()),
                "CAMPAIGN_CONTENT", formatContent(campaign.content()),
                "CONTACT_NAME", escape(recipient.name()),
                "CONTACT_EMAIL", escape(recipient.email()),
                "COMPANY_NAME", escape(recipient.company()),
                "COMMERCIAL_EMAIL", escape(recipient.advisorEmail()),
                "USER_NAME", escape(recipient.advisorName())
        );

        return VARIABLE.matcher(campaign.html()).replaceAll(match -> {
            String variable = match.group(1);
            String value = values.get(variable);
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException(ESCAPE_HINT.formatted(variable));
            }
            return Matcher.quoteReplacement(value);
        });
    }

    private String formatContent(String content) {
        if (content == null) {
            return "";
        }
        Matcher matcher = URL.matcher(content);
        StringBuilder html = new StringBuilder();
        int from = 0;
        while (matcher.find()) {
            html.append(escape(content.substring(from, matcher.start())));
            String link = escape(matcher.group());
            html.append("<a href=\"").append(link).append("\">").append(link).append("</a>");
            from = matcher.end();
        }
        html.append(escape(content.substring(from)));
        return html.toString().replace("\r\n", "\n").replace("\r", "\n").replace("\n", "<br>");
    }

    private String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
