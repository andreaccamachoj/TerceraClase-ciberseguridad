package com.example.ciberseguirdad.dto.validation;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class SqlInjectionGuard {

    private static final Pattern SQL_KEYWORDS = Pattern.compile(
            "(?i)\\b(SELECT|INSERT|UPDATE|DELETE|DROP|CREATE|ALTER|EXEC|EXECUTE|" +
                    "UNION|FROM|WHERE|OR|AND|HAVING|ORDER|GROUP|LIMIT|OFFSET|" +
                    "TRUNCATE|GRANT|REVOKE|CAST|CONVERT|DECLARE|CURSOR)\\b"
    );
    private static final Pattern SQL_META_CHARS = Pattern.compile(
            "[';\"\\-\\-]|(/\\*)|(\\*/)|(xp_)"
    );

    public boolean isSafe(String input) {
        if (input == null || input.isBlank()) return true;
        return !SQL_KEYWORDS.matcher(input).find()
                && !SQL_META_CHARS.matcher(input).find();
    }
}
