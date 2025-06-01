package com.example.service.common;

import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A custom PatternLayout that masks sensitive data in log messages.
 * <p>
 * This layout extends {@link PatternLayout} to provide functionality for masking
 * sensitive information in log messages. It supports masking of specified fields
 * as well as predefined patterns for common sensitive data like passwords, user IDs,
 * and login information.
 * </p>
 */
public class MaskingPatternLayout extends PatternLayout {
    private final List<String> sensitiveFields = new ArrayList<>();

    public void addSensitiveField(String field) {
        sensitiveFields.add(field);
    }

    @Override
    public String doLayout(ILoggingEvent event) {
        String message = super.doLayout(event);
        return maskSensitiveData(message);
    }

    private String maskSensitiveData(String message) {
        for (String field : sensitiveFields) {
            String regex = "(?m)^(\\s*" + Pattern.quote(field) + ":\\s*).*$";
            message = message.replaceAll(regex, "$1***");
        }

        message = maskLoginBlock(message);

        message = maskUserIdValue(message);

        return message;
    }

    private String maskLoginBlock(String message) {
        String loginRegex = "(?m)^(\\s*login:.*\\R)((\\s{4,}.*\\R)*)";
        Matcher matcher = Pattern.compile(loginRegex).matcher(message);

        if (matcher.find()) {
            String loginHeader = matcher.group(1);
            String loginBody = matcher.group(2);

            String[] sensitiveLoginFields = {"password", "salt", "md5", "sha1", "sha256"};
            for (String field : sensitiveLoginFields) {
                String fieldRegex = "(?m)^(\\s*" + Pattern.quote(field) + ":\\s*).*$";
                loginBody = loginBody.replaceAll(fieldRegex, "$1***");
            }

            loginBody = loginBody.replaceAll("(?m)^(\\s*uuid:\\s*).*$", "$1******");
            loginBody = loginBody.replaceAll("(?m)^(\\s*username:\\s*).*$", "$1******");

            return message.replace(matcher.group(0), loginHeader + loginBody);
        }
        return message;
    }

    private String maskUserIdValue(String message) {
        return message.replaceAll(
                "(?m)^(\\s*userId:.*\\R)(\\s*name:\\s*).*\\R(\\s*value:\\s*).*$",
                "$1$2****$3****"
        );
    }
}