package com.hcl.lab;

import org.apache.commons.lang3.StringUtils;

/**
 * Uses Apache Commons Lang3 to format user names safely.
 */
public class UserProfileFormatter {

    public String formatDisplayName(String rawName) {
        if (StringUtils.isBlank(rawName)) {
            return "Guest";
        }
        String cleaned = StringUtils.normalizeSpace(rawName);
        return StringUtils.capitalize(cleaned.toLowerCase());
    }
}
