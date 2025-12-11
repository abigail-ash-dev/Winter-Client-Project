package com.cardiff.comm.utils;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validation utility class for Block creation/editing forms
 * Validates Organisation and Navigation block input data
 */
@Component
public class BlockValidationUtils {

    // Validation constants
    private static final int TITLE_MIN_LENGTH = 2;
    private static final int TITLE_MAX_LENGTH = 100;
    private static final int DESCRIPTION_MAX_LENGTH = 500;
    private static final int ADDRESS_MAX_LENGTH = 200;
    private static final int PROMO_MAX_LENGTH = 300;
    private static final int SVG_MAX_LENGTH = 50000;

    // Regex patterns
    private static final Pattern INSTAGRAM_PATTERN = Pattern.compile("^@?[a-zA-Z0-9._]{1,30}$");
    private static final Pattern FACEBOOK_PATTERN = Pattern.compile("^[a-zA-Z0-9.\\-_\\s]{1,50}$");
    private static final Pattern SVG_DANGEROUS_PATTERN = Pattern.compile(
            "(<script|javascript:|on\\w+\\s*=|<iframe|<object|<embed)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern VALID_SVG_PATTERN = Pattern.compile(
            "^\\s*<(svg|g|rect|circle|polygon|path|text|line|polyline|ellipse)[\\s\\S]*>",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Validates Organisation Block DTO
     * @param title Organisation title
     * @param description Organisation description
     * @param svgData SVG data for the block icon
     * @param address Business address
     * @param instagram Instagram handle (optional)
     * @param facebook Facebook page name (optional)
     * @param weeklyPromo Weekly promotion text (optional)
     * @param dailyPromo Daily promotion text (optional)
     * @return List of validation errors (empty if valid)
     */
    public List<String> validateOrganisationBlock(
            String title,
            String description,
            String svgData,
            String address,
            String instagram,
            String facebook,
            String weeklyPromo,
            String dailyPromo
    ) {
        List<String> errors = new ArrayList<>();

        // Required field validations
        errors.addAll(validateTitle(title, "Organisation"));
        errors.addAll(validateDescription(description, "Organisation"));
        errors.addAll(validateSvgData(svgData, "Organisation"));
        errors.addAll(validateAddress(address));

        // Optional field validations
        if (StringUtils.hasText(instagram)) {
            errors.addAll(validateInstagram(instagram));
        }
        if (StringUtils.hasText(facebook)) {
            errors.addAll(validateFacebook(facebook));
        }
        if (StringUtils.hasText(weeklyPromo)) {
            errors.addAll(validatePromoText(weeklyPromo, "Weekly"));
        }
        if (StringUtils.hasText(dailyPromo)) {
            errors.addAll(validatePromoText(dailyPromo, "Daily"));
        }

        return errors;
    }

    /**
     * Validates Navigation Block DTO
     * @param title Navigation/Street name
     * @param description Navigation description
     * @param svgData SVG data for the navigation block icon
     * @return List of validation errors (empty if valid)
     */
    public List<String> validateNavigationBlock(
            String title,
            String description,
            String svgData
    ) {
        List<String> errors = new ArrayList<>();

        errors.addAll(validateTitle(title, "Navigation"));
        errors.addAll(validateDescription(description, "Navigation"));
        errors.addAll(validateSvgData(svgData, "Navigation"));

        return errors;
    }

    /**
     * Validates title field
     */
    public List<String> validateTitle(String title, String blockType) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(title)) {
            errors.add(blockType + " title is required.");
            return errors;
        }

        String trimmedTitle = title.trim();

        if (trimmedTitle.length() < TITLE_MIN_LENGTH) {
            errors.add(blockType + " title must be at least " + TITLE_MIN_LENGTH + " characters.");
        }

        if (trimmedTitle.length() > TITLE_MAX_LENGTH) {
            errors.add(blockType + " title must not exceed " + TITLE_MAX_LENGTH + " characters.");
        }

        // Check for potentially malicious content
        if (containsHtmlTags(trimmedTitle)) {
            errors.add(blockType + " title must not contain HTML tags.");
        }

        return errors;
    }

    /**
     * Validates description field
     */
    public List<String> validateDescription(String description, String blockType) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(description)) {
            errors.add(blockType + " description is required.");
            return errors;
        }

        String trimmedDesc = description.trim();

        if (trimmedDesc.length() > DESCRIPTION_MAX_LENGTH) {
            errors.add(blockType + " description must not exceed " + DESCRIPTION_MAX_LENGTH + " characters.");
        }

        if (containsHtmlTags(trimmedDesc)) {
            errors.add(blockType + " description must not contain HTML tags.");
        }

        return errors;
    }

    /**
     * Validates SVG data
     */
    public List<String> validateSvgData(String svgData, String blockType) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(svgData)) {
            errors.add(blockType + " SVG data is required.");
            return errors;
        }

        String trimmedSvg = svgData.trim();

        if (trimmedSvg.length() > SVG_MAX_LENGTH) {
            errors.add(blockType + " SVG data exceeds maximum allowed size.");
        }

        // Check for dangerous content in SVG
        if (SVG_DANGEROUS_PATTERN.matcher(trimmedSvg).find()) {
            errors.add(blockType + " SVG data contains potentially dangerous content (scripts/event handlers).");
        }

        // Basic SVG structure validation
        if (!VALID_SVG_PATTERN.matcher(trimmedSvg).find()) {
            errors.add(blockType + " SVG data does not appear to be valid SVG markup.");
        }

        return errors;
    }

    /**
     * Validates address field
     */
    public List<String> validateAddress(String address) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(address)) {
            errors.add("Address is required.");
            return errors;
        }

        String trimmedAddress = address.trim();

        if (trimmedAddress.length() > ADDRESS_MAX_LENGTH) {
            errors.add("Address must not exceed " + ADDRESS_MAX_LENGTH + " characters.");
        }

        if (containsHtmlTags(trimmedAddress)) {
            errors.add("Address must not contain HTML tags.");
        }

        return errors;
    }

    /**
     * Validates Instagram handle
     */
    public List<String> validateInstagram(String instagram) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(instagram)) {
            return errors; // Optional field
        }

        String trimmedInstagram = instagram.trim();

        if (!INSTAGRAM_PATTERN.matcher(trimmedInstagram).matches()) {
            errors.add("Instagram handle is invalid. Use format: @username or username (alphanumeric, dots, underscores only).");
        }

        return errors;
    }

    /**
     * Validates Facebook page name
     */
    public List<String> validateFacebook(String facebook) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(facebook)) {
            return errors; // Optional field
        }

        String trimmedFacebook = facebook.trim();

        if (!FACEBOOK_PATTERN.matcher(trimmedFacebook).matches()) {
            errors.add("Facebook page name is invalid. Use alphanumeric characters, dots, hyphens, underscores only.");
        }

        return errors;
    }

    /**
     * Validates promotion text
     */
    public List<String> validatePromoText(String promoText, String promoType) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(promoText)) {
            return errors; // Optional field
        }

        String trimmedPromo = promoText.trim();

        if (trimmedPromo.length() > PROMO_MAX_LENGTH) {
            errors.add(promoType + " promotion text must not exceed " + PROMO_MAX_LENGTH + " characters.");
        }

        if (containsHtmlTags(trimmedPromo)) {
            errors.add(promoType + " promotion text must not contain HTML tags.");
        }

        return errors;
    }

    /**
     * Validates navigation ID format
     */
    public List<String> validateNavigationId(String navId) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(navId)) {
            errors.add("Navigation ID is required.");
            return errors;
        }

        try {
            Long id = Long.parseLong(navId);
            if (id < 1) {
                errors.add("Navigation ID must be a positive number.");
            }
        } catch (NumberFormatException e) {
            errors.add("Navigation ID must be a valid number.");
        }

        return errors;
    }

    /**
     * Helper method to check for HTML tags
     */
    private boolean containsHtmlTags(String text) {
        if (text == null) return false;
        return Pattern.compile("<[^>]+>").matcher(text).find();
    }

    /**
     * Sanitizes text input by escaping HTML entities
     */
    public String sanitizeText(String input) {
        if (input == null) return null;
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }

    /**
     * Trims and normalizes whitespace in text
     */
    public String normalizeText(String input) {
        if (input == null) return null;
        return input.trim().replaceAll("\\s+", " ");
    }
}