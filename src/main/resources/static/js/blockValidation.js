/**
 * Block Editor Client-Side Validation
 * Validates form inputs before submission
 */
const VALIDATION_RULES = {
    title: {
        minLength: 2,
        maxLength: 100,
        required: true
    },
    description: {
        maxLength: 500,
        required: true
    },
    address: {
        maxLength: 200,
        required: true
    },
    svgData: {
        maxLength: 50000,
        required: true
    },
    instagram: {
        pattern: /^@?[a-zA-Z0-9._]{1,30}$/,
        required: false
    },
    facebook: {
        pattern: /^[a-zA-Z0-9.\-_\s]{1,50}$/,
        required: false
    },
    promo: {
        maxLength: 300,
        required: false
    }
};

const SVG_DANGEROUS_PATTERN = /<script|javascript:|on\w+\s*=|<iframe|<object|<embed/i;

/**
 * Validates a single text field
 */
function validateTextField(value, fieldName, rules) {
    const errors = [];
    const trimmedValue = value ? value.trim() : '';

    if (rules.required && !trimmedValue) {
        errors.push(`${fieldName} is required.`);
        return errors;
    }

    if (!trimmedValue && !rules.required) {
        return errors;
    }

    if (rules.minLength && trimmedValue.length < rules.minLength) {
        errors.push(`${fieldName} must be at least ${rules.minLength} characters.`);
    }

    if (rules.maxLength && trimmedValue.length > rules.maxLength) {
        errors.push(`${fieldName} must not exceed ${rules.maxLength} characters.`);
    }

    if (rules.pattern && !rules.pattern.test(trimmedValue)) {
        errors.push(`${fieldName} format is invalid.`);
    }

    if (containsHtmlTags(trimmedValue) && fieldName !== 'SVG Data') {
        errors.push(`${fieldName} must not contain HTML tags.`);
    }

    return errors;
}

/**
 * Validates SVG data
 */
function validateSvgData(svgData, prefix = '') {
    const errors = [];
    const displayName = prefix ? `${prefix} SVG Data` : 'SVG Data';
    const trimmedSvg = svgData ? svgData.trim() : '';

    if (!trimmedSvg) {
        errors.push(`${displayName} is required.`);
        return errors;
    }

    if (trimmedSvg.length > VALIDATION_RULES.svgData.maxLength) {
        errors.push(`${displayName} exceeds maximum allowed size.`);
    }

    // Check for dangerous content
    if (SVG_DANGEROUS_PATTERN.test(trimmedSvg)) {
        errors.push(`${displayName} contains potentially dangerous content (scripts/event handlers are not allowed).`);
    }

    // Basic SVG structure validation
    if (!/<(svg|g|rect|circle|polygon|path|text|line|polyline|ellipse)/i.test(trimmedSvg)) {
        errors.push(`${displayName} does not appear to be valid SVG markup.`);
    }

    return errors;
}

function containsHtmlTags(text) {
    if (!text) return false;
    return /<[^>]+>/.test(text);
}

/**
 * Validates Organisation block fields
 */
function validateOrganisationBlock(prefix) {
    const errors = [];
    const displayPrefix = prefix === 'org' ? '' : (prefix === 'firstOrg' ? 'First Organisation ' : 'Second Organisation ');

    // Title
    const title = document.querySelector(`[name="${prefix}.title"]`)?.value || '';
    errors.push(...validateTextField(title, `${displayPrefix}Title`, VALIDATION_RULES.title));

    // Description
    const description = document.querySelector(`[name="${prefix}.description"]`)?.value || '';
    errors.push(...validateTextField(description, `${displayPrefix}Description`, VALIDATION_RULES.description));

    // SVG Data
    const svgData = document.querySelector(`[name="${prefix}.svgData"]`)?.value || '';
    errors.push(...validateSvgData(svgData, displayPrefix.trim()));

    // Address
    const address = document.querySelector(`[name="${prefix}.address"]`)?.value || '';
    errors.push(...validateTextField(address, `${displayPrefix}Address`, VALIDATION_RULES.address));

    // Instagram (optional)
    const instagram = document.querySelector(`[name="${prefix}.instagram"]`)?.value || '';
    if (instagram.trim()) {
        errors.push(...validateTextField(instagram, `${displayPrefix}Instagram`, VALIDATION_RULES.instagram));
    }

    // Facebook (optional)
    const facebook = document.querySelector(`[name="${prefix}.facebook"]`)?.value || '';
    if (facebook.trim()) {
        errors.push(...validateTextField(facebook, `${displayPrefix}Facebook`, VALIDATION_RULES.facebook));
    }

    // Weekly Promo (optional)
    const weeklyPromo = document.querySelector(`[name="${prefix}.weeklyPromo"]`)?.value || '';
    if (weeklyPromo.trim()) {
        errors.push(...validateTextField(weeklyPromo, `${displayPrefix}Weekly Promotion`, VALIDATION_RULES.promo));
    }

    // Daily Promo (optional)
    const dailyPromo = document.querySelector(`[name="${prefix}.dailyPromo"]`)?.value || '';
    if (dailyPromo.trim()) {
        errors.push(...validateTextField(dailyPromo, `${displayPrefix}Daily Promotion`, VALIDATION_RULES.promo));
    }

    return errors;
}

/**
 * Validates Navigation block fields
 */
function validateNavigationBlock() {
    const errors = [];

    // Title
    const title = document.querySelector('[name="nav.title"]')?.value || '';
    errors.push(...validateTextField(title, 'Navigation Title', VALIDATION_RULES.title));

    // SVG Data
    const svgData = document.querySelector('[name="nav.svgData"]')?.value || '';
    errors.push(...validateSvgData(svgData, 'Navigation'));

    return errors;
}

/**
 * Validates location selection
 */
function validateLocation() {
    const errors = [];
    const mainNavId = document.getElementById('mainNavId')?.value;
    const subNavId = document.getElementById('subNavId')?.value;

    const finalNavId = (subNavId && subNavId.trim()) ? subNavId : mainNavId;

    if (!finalNavId || !finalNavId.trim()) {
        errors.push('Please select a valid location for the block.');
    } else {
        const navIdNum = parseInt(finalNavId, 10);
        if (isNaN(navIdNum) || navIdNum < 1) {
            errors.push('Invalid location selected.');
        }
    }

    return errors;
}

/**
 * Displays validation errors in the UI
 */
function displayErrors(errors) {
    // Remove existing error container
    const existingErrors = document.querySelector('.validation-errors');
    if (existingErrors) {
        existingErrors.remove();
    }

    if (errors.length === 0) return;

    // Create error container
    const errorContainer = document.createElement('div');
    errorContainer.className = 'validation-errors';
    errorContainer.innerHTML = `
        <div class="error-header">
            <span class="error-icon">⚠️</span>
            <strong>Please correct the following errors:</strong>
        </div>
        <ul class="error-list">
            ${errors.map(error => `<li>${escapeHtml(error)}</li>`).join('')}
        </ul>
    `;

    // Insert at the top of the form
    const form = document.getElementById('blockEditorForm');
    form.insertBefore(errorContainer, form.firstChild);

    // Scroll to errors
    errorContainer.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * Clears all validation error displays
 */
function clearErrors() {
    const existingErrors = document.querySelector('.validation-errors');
    if (existingErrors) {
        existingErrors.remove();
    }

    // Remove field-level error indicators
    document.querySelectorAll('.field-error').forEach(el => el.classList.remove('field-error'));
}

/**
 * Validates the entire form based on selected block type
 */
function validateForm() {
    clearErrors();
    const errors = [];

    // Get selected block type
    const blockType = document.querySelector('input[name="typeChoice"]:checked')?.value;

    // Validate location
    errors.push(...validateLocation());

    if (blockType === 'Navigation') {
        // Validate navigation block
        errors.push(...validateNavigationBlock());
        // Validate both organisation blocks
        errors.push(...validateOrganisationBlock('firstOrg'));
        errors.push(...validateOrganisationBlock('secondOrg'));
    } else if (blockType === 'Organisation') {
        // Validate single organisation block
        errors.push(...validateOrganisationBlock('org'));
    }

    if (errors.length > 0) {
        displayErrors(errors);
        return false;
    }

    return true;
}

/**
 * Real-time validation for individual fields
 */
function validateFieldOnBlur(field) {
    const name = field.name;
    const value = field.value;
    let errors = [];

    // Determine field type and validate
    if (name.includes('.title')) {
        errors = validateTextField(value, 'Title', VALIDATION_RULES.title);
    } else if (name.includes('.description')) {
        errors = validateTextField(value, 'Description', VALIDATION_RULES.description);
    } else if (name.includes('.address')) {
        errors = validateTextField(value, 'Address', VALIDATION_RULES.address);
    } else if (name.includes('.svgData')) {
        errors = validateSvgData(value);
    } else if (name.includes('.instagram')) {
        if (value.trim()) {
            errors = validateTextField(value, 'Instagram', VALIDATION_RULES.instagram);
        }
    } else if (name.includes('.facebook')) {
        if (value.trim()) {
            errors = validateTextField(value, 'Facebook', VALIDATION_RULES.facebook);
        }
    } else if (name.includes('Promo')) {
        if (value.trim()) {
            errors = validateTextField(value, 'Promotion', VALIDATION_RULES.promo);
        }
    }

    // Show/hide field error indicator
    const fieldWrapper = field.closest('.editor-field') || field.parentElement;
    if (errors.length > 0) {
        field.classList.add('field-error');
        showFieldError(fieldWrapper, errors[0]);
    } else {
        field.classList.remove('field-error');
        hideFieldError(fieldWrapper);
    }
}

function showFieldError(wrapper, message) {
    hideFieldError(wrapper);
    const errorSpan = document.createElement('span');
    errorSpan.className = 'field-error-message';
    errorSpan.textContent = message;
    wrapper.appendChild(errorSpan);
}

function hideFieldError(wrapper) {
    const existing = wrapper.querySelector('.field-error-message');
    if (existing) {
        existing.remove();
    }
}

document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('blockEditorForm');

    if (form) {
        form.addEventListener('submit', function(e) {
            if (!validateForm()) {
                e.preventDefault();
                return false;
            }
        });

        form.querySelectorAll('input, textarea').forEach(field => {
            field.addEventListener('blur', function() {
                validateFieldOnBlur(this);
            });
        });

        form.querySelectorAll('input, textarea').forEach(field => {
            field.addEventListener('input', function() {
                this.classList.remove('field-error');
                const wrapper = this.closest('.editor-field') || this.parentElement;
                hideFieldError(wrapper);
            });
        });
    }
});

// Add CSS for validation error styling
const validationStyles = document.createElement('style');
validationStyles.textContent = `
    .validation-errors {
        background-color: #fee2e2;
        border: 1px solid #ef4444;
        border-radius: 8px;
        padding: 16px;
        margin-bottom: 20px;
    }

    .validation-errors .error-header {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 12px;
        color: #dc2626;
    }

    .validation-errors .error-list {
        margin: 0;
        padding-left: 24px;
        color: #991b1b;
    }

    .validation-errors .error-list li {
        margin-bottom: 4px;
    }

    .field-error {
        border-color: #ef4444 !important;
        background-color: #fef2f2 !important;
    }

    .field-error-message {
        display: block;
        color: #dc2626;
        font-size: 12px;
        margin-top: 4px;
    }

    input:focus.field-error,
    textarea:focus.field-error {
        outline-color: #ef4444;
        box-shadow: 0 0 0 3px rgba(239, 68, 68, 0.2);
    }
`;
document.head.appendChild(validationStyles);