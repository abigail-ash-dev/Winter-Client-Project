document.addEventListener('DOMContentLoaded', function() {
    const hierarchyList = window.hierarchyList || [];

    const mainCategory = document.getElementById('mainCategory');
    const subCategory = document.getElementById('subCategory');
    const mainNavId = document.getElementById('mainNavId');
    const subNavId = document.getElementById('subNavId');
    const svgData = document.getElementById('svgData');

    const svgTemplates = {
        original: `<g id="store">
            <rect x="50" y="100" width="200" height="160" fill="#f57c00"></rect>
            <polygon points="40,100 150,10 260,100" fill="#d84315"></polygon>
            <rect x="55" y="105" width="190" height="30" fill="#fff9c4" stroke="#d84315" stroke-width="1"></rect>
            <text x="150" y="124" font-family="serif" font-size="15" fill="#5d4037" text-anchor="middle" font-weight="bold">TEMPORARY_TITLE_SECTION</text>
            <rect x="65" y="145" width="40" height="40" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <rect x="195" y="145" width="40" height="40" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <rect x="120" y="180" width="60" height="80" fill="#5d4037"></rect>
            <rect x="125" y="185" width="43" height="70" fill="#B3E5FC"></rect>
            <circle cx="175" cy="220" r="4" fill="#F1C40F"></circle>
            <circle cx="150" cy="60" r="22" fill="#ff9800" opacity="0.7"></circle>
            <g stroke="#FFFFFF" stroke-width="2" fill="none" stroke-linecap="round" stroke-linejoin="round">
                <path d="M 138 55 H 162 L 158 50 H 142 Z"></path>
                <path d="M 138 55 V 58 H 162 V 55"></path>
                <path d="M 142 58 V 70 H 158 V 58"></path>
                <path d="M 147 70 V 64 A 3 3 0 0 1 153 64 V 70"></path>
            </g>
        </g>`,
        chimney: `<g id="store">
            <rect x="50" y="100" width="200" height="160" fill="#f57c00"></rect>
            <polygon points="40,100 150,10 260,100" fill="#d84315"></polygon>
            <rect x="200" y="30" width="25" height="50" fill="#5d4037"></rect>
            <rect x="55" y="105" width="190" height="30" fill="#fff9c4" stroke="#d84315" stroke-width="1"></rect>
            <text x="150" y="124" font-family="serif" font-size="15" fill="#5d4037" text-anchor="middle" font-weight="bold">TEMPORARY_TITLE_SECTION</text>
            <circle cx="85" cy="165" r="22" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></circle>
            <circle cx="215" cy="165" r="22" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></circle>
            <rect x="120" y="180" width="60" height="80" fill="#5d4037"></rect>
            <rect x="125" y="185" width="43" height="70" fill="#B3E5FC"></rect>
            <circle cx="175" cy="220" r="4" fill="#F1C40F"></circle>
            <circle cx="150" cy="60" r="22" fill="#ff9800" opacity="0.7"></circle>
            <g stroke="#FFFFFF" stroke-width="2" fill="none" stroke-linecap="round" stroke-linejoin="round">
                <path d="M 138 55 H 162 L 158 50 H 142 Z"></path>
                <path d="M 138 55 V 58 H 162 V 55"></path>
                <path d="M 142 58 V 70 H 158 V 58"></path>
                <path d="M 147 70 V 64 A 3 3 0 0 1 153 64 V 70"></path>
            </g>
        </g>`,
        arch: `<g id="store">
            <rect x="50" y="100" width="200" height="160" fill="#f57c00"></rect>
            <polygon points="40,100 150,10 260,100" fill="#d84315"></polygon>
            <rect x="55" y="105" width="190" height="30" fill="#fff9c4" stroke="#d84315" stroke-width="1"></rect>
            <text x="150" y="124" font-family="serif" font-size="15" fill="#5d4037" text-anchor="middle" font-weight="bold">TEMPORARY_TITLE_SECTION</text>
            <rect x="65" y="145" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <rect x="195" y="145" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <path d="M120 260 L120 200 Q150 160 180 200 L180 260 Z" fill="#5d4037"></path>
            <circle cx="170" cy="220" r="4" fill="#F1C40F"></circle>
            <rect x="60" y="245" width="30" height="15" fill="#8B4513"></rect>
            <ellipse cx="75" cy="240" rx="12" ry="8" fill="#228B22"></ellipse>
            <rect x="210" y="245" width="30" height="15" fill="#8B4513"></rect>
            <ellipse cx="225" cy="240" rx="12" ry="8" fill="#228B22"></ellipse>
            <circle cx="150" cy="60" r="22" fill="#ff9800" opacity="0.7"></circle>
            <g stroke="#FFFFFF" stroke-width="2" fill="none" stroke-linecap="round" stroke-linejoin="round">
                <path d="M 138 55 H 162 L 158 50 H 142 Z"></path>
                <path d="M 138 55 V 58 H 162 V 55"></path>
                <path d="M 142 58 V 70 H 158 V 58"></path>
                <path d="M 147 70 V 64 A 3 3 0 0 1 153 64 V 70"></path>
            </g>
        </g>`,
        awning: `<g id="store">
            <rect x="50" y="100" width="200" height="160" fill="#f57c00"></rect>
            <polygon points="40,100 150,10 260,100" fill="#d84315"></polygon>
            <rect x="55" y="105" width="190" height="30" fill="#fff9c4" stroke="#d84315" stroke-width="1"></rect>
            <text x="150" y="124" font-family="serif" font-size="15" fill="#5d4037" text-anchor="middle" font-weight="bold">TEMPORARY_TITLE_SECTION</text>
            <polygon points="55,140 85,130 115,140" fill="#d84315"></polygon>
            <rect x="60" y="140" width="22" height="35" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <rect x="88" y="140" width="22" height="35" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <polygon points="185,140 215,130 245,140" fill="#d84315"></polygon>
            <rect x="190" y="140" width="22" height="35" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <rect x="218" y="140" width="22" height="35" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <rect x="120" y="180" width="60" height="80" fill="#5d4037"></rect>
            <rect x="125" y="185" width="43" height="70" fill="#B3E5FC"></rect>
            <circle cx="175" cy="220" r="4" fill="#F1C40F"></circle>
            <circle cx="150" cy="60" r="22" fill="#ff9800" opacity="0.7"></circle>
            <g stroke="#FFFFFF" stroke-width="2" fill="none" stroke-linecap="round" stroke-linejoin="round">
                <path d="M 138 55 H 162 L 158 50 H 142 Z"></path>
                <path d="M 138 55 V 58 H 162 V 55"></path>
                <path d="M 142 58 V 70 H 158 V 58"></path>
                <path d="M 147 70 V 64 A 3 3 0 0 1 153 64 V 70"></path>
            </g>
        </g>`
    };

    // set SVG initial value
    svgData.value = svgTemplates.original;

    // select SVG
    document.querySelectorAll('input[name="svgChoice"]').forEach(radio => {
        radio.addEventListener('change', function() {
            svgData.value = svgTemplates[this.value];
        });
    });

    // select the main category
    mainCategory.addEventListener('change', function() {
        const selected = this.value;
        const selectedOption = this.options[this.selectedIndex];

        mainNavId.value = selectedOption.dataset.navId || '1';

        subCategory.innerHTML = '<option value="" data-nav-id="" data-position="">None (Stay on Secondary)</option>';
        subCategory.disabled = true;
        subCategory.classList.add('location_hidden');
        subNavId.value = '';

        if (selected && mainNavId.value !== '1') {
            subCategory.disabled = false;
            subCategory.classList.remove('location_hidden');

            hierarchyList
                .filter(item => item.level === 'TERTIARY' && item.parentCategory === selected)
                .forEach(item => {
                    subCategory.innerHTML += `<option value="${item.category}" data-nav-id="${item.navigationId}" data-position="${item.position}">${item.category}</option>`;
                });
        }
    });

    // select the subcategory
    subCategory.addEventListener('change', function() {
        const selectedOption = this.options[this.selectedIndex];
        subNavId.value = selectedOption.dataset.navId || '';
    });

    // check SVG before submitting the form
    document.querySelector('form').addEventListener('submit', function(e) {
        const selectedRadio = document.querySelector('input[name="svgChoice"]:checked');
        if (selectedRadio) {
            let svg = svgTemplates[selectedRadio.value];

            // get final title value
            const titleValue = document.getElementById('title').value;

            // replace temp text with final title
            svg = svg.replace(/TEMPORARY_TITLE_SECTION/g, titleValue);

            svgData.value = svg;
        }
    });
});