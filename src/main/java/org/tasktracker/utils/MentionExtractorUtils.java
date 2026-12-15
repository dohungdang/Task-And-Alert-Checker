package org.tasktracker.utils;

import lombok.experimental.UtilityClass;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
public class MentionExtractorUtils {
    private static final String MENTION_REGEX = "\\@\\[([^\\]]+)\\]\\(([^)]+)\\)";
    private static final Pattern MENTION_PATTERN = Pattern.compile(MENTION_REGEX);
    public static Set<String> extractMentionedUsername(String text) {
        Set<String> extractedUsernames = new java.util.HashSet<>();
        Matcher matcher = MENTION_PATTERN.matcher(text);
        while (matcher.find()) {
            String username = matcher.group(2);
            extractedUsernames.add(username);
        }
        return extractedUsernames;
    }
}
