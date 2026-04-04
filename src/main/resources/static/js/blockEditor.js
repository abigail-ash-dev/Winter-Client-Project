document.addEventListener('DOMContentLoaded', function () {
    const hierarchyList = window.hierarchyList || [];
    const form = document.getElementById('blockEditorForm');

    const typeRadios = document.querySelectorAll('input[name="typeChoice"]');
    const navigationSection = document.querySelector('.navigation-section');
    const organisationSection = document.querySelector('.organisation-section');

    function toggleSections() {
        const selectedType = document.querySelector('input[name="typeChoice"]:checked').value;
        const subLocationSection = document.getElementById('subLocationSection');

        if (selectedType === 'Navigation') {
            form.action = '/block-editor/nav';

            navigationSection.classList.remove('hidden');
            organisationSection.classList.add('hidden');

            subLocationSection.classList.add('hidden');

            // activate navigation section's fields
            navigationSection.querySelectorAll('input, textarea, select').forEach(el => {
                el.disabled = false;
                if (el.dataset.required === 'true') {
                    el.setAttribute('required', '');
                }
            });

            // inactivate organisation section's fields
            organisationSection.querySelectorAll('input, textarea, select').forEach(el => {
                el.disabled = true;
                if (el.hasAttribute('required')) {
                    el.dataset.required = 'true';
                    el.removeAttribute('required');
                }
            });
        } else {
            form.action = '/block-editor/org';

            navigationSection.classList.add('hidden');
            organisationSection.classList.remove('hidden');

            subLocationSection.classList.remove('hidden');

            // activate organisation section's fields
            organisationSection.querySelectorAll('input, textarea, select').forEach(el => {
                el.disabled = false;
                if (el.dataset.required === 'true') {
                    el.setAttribute('required', '');
                }
            });

            // inactivate navigation section's fields
            navigationSection.querySelectorAll('input, textarea, select').forEach(el => {
                el.disabled = true;
                if (el.hasAttribute('required')) {
                    el.dataset.required = 'true';
                    el.removeAttribute('required');
                }
            });
        }
    }


    typeRadios.forEach(radio => {
        radio.addEventListener('change', toggleSections);
    });

    toggleSections();

    const mainCategory = document.getElementById('mainCategory');
    const subCategory = document.getElementById('subCategory');
    const mainNavId = document.getElementById('mainNavId');
    const subNavId = document.getElementById('subNavId');

    const svgTemplates = {
        original: `<g id="store">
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
        </g>`,
        nav_original: `<g id="store">
            <rect x="50" y="100" width="200" height="160" fill="#4CAF50"></rect>
            <polygon points="40,100 150,10 260,100" fill="#2E7D32"></polygon>
            <rect x="65" y="145" width="40" height="40" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <rect x="195" y="145" width="40" height="40" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <rect x="120" y="180" width="60" height="80" fill="#5d4037"></rect>
            <rect x="125" y="185" width="43" height="70" fill="#B3E5FC"></rect>
            <circle cx="175" cy="220" r="4" fill="#FFEB3B"></circle>
            <circle cx="150" cy="60" r="22" fill="#43A047" opacity="0.7"></circle>
            <g>
                <path d="M 138 75 L 162 75 L 155 45 L 145 45 Z" fill="#FFFFFF"></path>
                <line x1="150" y1="75" x2="150" y2="45" stroke="#43A047" stroke-width="2" stroke-dasharray="4,3"></line>
            </g>
        </g>
        <g id="sign" transform="translate(235, 180)">
            <rect x="-5" y="0" width="10" height="80" fill="#8B5A2B" stroke="#5D4037" stroke-width="1"/>
            <path d="M -50 10 L 40 10 L 50 25 L 40 40 L -50 40 Z" fill="#CDB38B" stroke="#8B5A2B" stroke-width="2"/>
            <text x="0" y="30" font-family="serif" font-size="14" fill="#3E2723" text-anchor="middle" font-weight="bold">TEMPORARY_TITLE_SECTION</text>
        </g>`,
        nav_chimney: `<g id="store">
            <rect x="50" y="100" width="200" height="160" fill="#4CAF50"></rect>
            <polygon points="40,100 150,10 260,100" fill="#2E7D32"></polygon>
            <rect x="200" y="30" width="25" height="50" fill="#5d4037"></rect>
            <circle cx="85" cy="165" r="22" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></circle>
            <circle cx="215" cy="165" r="22" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></circle>
            <rect x="120" y="180" width="60" height="80" fill="#5d4037"></rect>
            <rect x="125" y="185" width="43" height="70" fill="#B3E5FC"></rect>
            <circle cx="175" cy="220" r="4" fill="#FFEB3B"></circle>
            <circle cx="150" cy="60" r="22" fill="#43A047" opacity="0.7"></circle>
            <g>
                <path d="M 138 75 L 162 75 L 155 45 L 145 45 Z" fill="#FFFFFF"></path>
                <line x1="150" y1="75" x2="150" y2="45" stroke="#43A047" stroke-width="2" stroke-dasharray="4,3"></line>
            </g>
        </g>
        <g id="sign" transform="translate(235, 180)">
            <rect x="-5" y="0" width="10" height="80" fill="#8B5A2B" stroke="#5D4037" stroke-width="1"/>
            <path d="M -50 10 L 40 10 L 50 25 L 40 40 L -50 40 Z" fill="#CDB38B" stroke="#8B5A2B" stroke-width="2"/>
            <text x="0" y="30" font-family="serif" font-size="14" fill="#3E2723" text-anchor="middle" font-weight="bold">TEMPORARY_TITLE_SECTION</text>
            <circle cx="175" cy="220" r="4" fill="#F1C40F"></circle>
            <circle cx="150" cy="60" r="22" fill="#ff9800" opacity="0.7"></circle>
        </g>`,
        nav_arch: `<g id="store">
            <rect x="50" y="100" width="200" height="160" fill="#f57c00"></rect>
            <polygon points="40,100 150,10 260,100" fill="#d84315"></polygon>
            <rect x="55" y="105" width="190" height="30" fill="#fff9c4" stroke="#d84315" stroke-width="1"></rect>
            <text x="150" y="124" font-family="serif" font-size="15" fill="#5d4037" text-anchor="middle" font-weight="bold">TEMPORARY_TITLE_SECTION</text>
            <rect x="50" y="100" width="200" height="160" fill="#4CAF50"></rect>
            <polygon points="40,100 150,10 260,100" fill="#2E7D32"></polygon>
            <rect x="65" y="145" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <rect x="195" y="145" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <path d="M120 260 L120 200 Q150 160 180 200 L180 260 Z" fill="#5d4037"></path>
            <circle cx="170" cy="220" r="4" fill="#F1C40F"></circle>
            <circle cx="150" cy="60" r="22" fill="#ff9800" opacity="0.7"></circle>
            <circle cx="170" cy="220" r="4" fill="#FFEB3B"></circle>
            <rect x="60" y="245" width="30" height="15" fill="#8B4513"></rect>
            <ellipse cx="75" cy="240" rx="12" ry="8" fill="#228B22"></ellipse>
            <rect x="210" y="245" width="30" height="15" fill="#8B4513"></rect>
            <ellipse cx="225" cy="240" rx="12" ry="8" fill="#228B22"></ellipse>
            <circle cx="150" cy="60" r="22" fill="#43A047" opacity="0.7"></circle>
            <g>
                <path d="M 138 75 L 162 75 L 155 45 L 145 45 Z" fill="#FFFFFF"></path>
                <line x1="150" y1="75" x2="150" y2="45" stroke="#43A047" stroke-width="2" stroke-dasharray="4,3"></line>
            </g>
        </g>
        <g id="sign" transform="translate(235, 180)">
            <rect x="-5" y="0" width="10" height="80" fill="#8B5A2B" stroke="#5D4037" stroke-width="1"/>
            <path d="M -50 10 L 40 10 L 50 25 L 40 40 L -50 40 Z" fill="#CDB38B" stroke="#8B5A2B" stroke-width="2"/>
            <text x="0" y="30" font-family="serif" font-size="14" fill="#3E2723" text-anchor="middle" font-weight="bold">TEMPORARY_TITLE_SECTION</text>
        </g>`,
        nav_awning: `<g id="store">
            <rect x="50" y="100" width="200" height="160" fill="#f57c00"></rect>
            <polygon points="40,100 150,10 260,100" fill="#d84315"></polygon>
            <rect x="55" y="105" width="190" height="30" fill="#fff9c4" stroke="#d84315" stroke-width="1"></rect>
            <text x="150" y="124" font-family="serif" font-size="15" fill="#5d4037" text-anchor="middle" font-weight="bold">TEMPORARY_TITLE_SECTION</text>
            <polygon points="55,140 85,130 115,140" fill="#d84315"></polygon>
            <rect x="50" y="100" width="200" height="160" fill="#4CAF50"></rect>
            <polygon points="40,100 150,10 260,100" fill="#2E7D32"></polygon>
            <polygon points="55,140 85,130 115,140" fill="#2E7D32"></polygon>
            <rect x="60" y="140" width="22" height="35" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <rect x="88" y="140" width="22" height="35" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <polygon points="185,140 215,130 245,140" fill="#d84315"></polygon>
            <polygon points="185,140 215,130 245,140" fill="#2E7D32"></polygon>
            <rect x="190" y="140" width="22" height="35" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <rect x="218" y="140" width="22" height="35" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"></rect>
            <rect x="120" y="180" width="60" height="80" fill="#5d4037"></rect>
            <rect x="125" y="185" width="43" height="70" fill="#B3E5FC"></rect>
            <circle cx="175" cy="220" r="4" fill="#F1C40F"></circle>
            <circle cx="150" cy="60" r="22" fill="#ff9800" opacity="0.7"></circle>
            <circle cx="175" cy="220" r="4" fill="#FFEB3B"></circle>
            <circle cx="150" cy="60" r="22" fill="#43A047" opacity="0.7"></circle>
            <g>
                <path d="M 138 75 L 162 75 L 155 45 L 145 45 Z" fill="#FFFFFF"></path>
                <line x1="150" y1="75" x2="150" y2="45" stroke="#43A047" stroke-width="2" stroke-dasharray="4,3"></line>
            </g>
        </g>
        <g id="sign" transform="translate(235, 180)">
            <rect x="-5" y="0" width="10" height="80" fill="#8B5A2B" stroke="#5D4037" stroke-width="1"/>
            <path d="M -50 10 L 40 10 L 50 25 L 40 40 L -50 40 Z" fill="#CDB38B" stroke="#8B5A2B" stroke-width="2"/>
            <text x="0" y="30" font-family="serif" font-size="14" fill="#3E2723" text-anchor="middle" font-weight="bold">TEMPORARY_TITLE_SECTION</text>
        </g>`
    };

    // prefix list
    const prefixes = ['firstOrg', 'secondOrg', 'org', 'nav'];

    // bind each prefix's SVG initial setting and event
    prefixes.forEach(prefix => {
        const svgDataInput = document.getElementById(prefix + 'SvgData');
        const svgRadios = document.querySelectorAll(`input[name="${prefix}SvgChoice"]`);

        if (svgDataInput) {
            svgDataInput.value = svgTemplates.original;

            svgRadios.forEach(radio => {
                radio.addEventListener('change', function () {
                    svgDataInput.value = svgTemplates[this.value];
                });
            });
        }
    });

    // select the main category
    mainCategory.addEventListener('change', function () {
        const selected = this.value;
        const selectedOption = this.options[this.selectedIndex];

        mainNavId.value = selectedOption.dataset.navId || '1';

        subCategory.innerHTML = '<option value="" data-nav-id="" data-position="">None (Stay on Main Category)</option>';
        subNavId.value = '';

        hierarchyList
            .filter(item => item.level === 'TERTIARY' && item.parentCategory === selected)
            .forEach(item => {
                subCategory.innerHTML += `<option value="${item.category}" data-nav-id="${item.navigationId}" data-position="${item.position}">${item.category}</option>`;
            });
    });

    // select the subcategory
    subCategory.addEventListener('change', function () {
        const selectedOption = this.options[this.selectedIndex];
        subNavId.value = selectedOption.dataset.navId || '';
    });

    // handling all svgs when submitting
    document.querySelector('form').addEventListener('submit', function (e) {
        //-------------------------------------------------------------------------------------------------------------
        // ---  TO STORE NAME,STREETS AND NAV IDs FOR USE IN MOVEBLOCKORGANISER.JS ---
        // Determine which prefix to use based on type
        const selectedType = document.querySelector('input[name="typeChoice"]:checked').value;
        const mainPrefix = selectedType === 'Navigation' ? 'nav' : 'org';
        const blockTitleInput = document.getElementById(mainPrefix + 'Title');

        const streetInfo = {
            blockName: blockTitleInput ? blockTitleInput.value : '',
            mainStreet: mainCategory.value,
            subStreet: subCategory.value,
            mainNavId: mainNavId.value,
            subNavId: subNavId.value
        };

        // Persist to localStorage
        localStorage.setItem('latestStreetInfo', JSON.stringify(streetInfo));
        console.log('Street info saved to localStorage:', streetInfo);

        // Update dropdowns immediately
        if (typeof populateHiddenDropdowns === "function") {
            populateHiddenDropdowns();
        }
        // --- END-----------------------------------------------------------------------------------------------------

        prefixes.forEach(prefix => {
            const selectedRadio = document.querySelector(`input[name="${prefix}SvgChoice"]:checked`);
            const svgDataInput = document.getElementById(prefix + 'SvgData');
            const titleInput = document.getElementById(prefix + 'Title');

            if (selectedRadio && svgDataInput && titleInput) {
                let svg = svgTemplates[selectedRadio.value];
                const titleValue = titleInput.value;
                svg = svg.replace(/TEMPORARY_TITLE_SECTION/g, titleValue);
                svgDataInput.value = svg;
            }
        });
    });
});