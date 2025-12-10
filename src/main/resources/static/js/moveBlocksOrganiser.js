/*==============================================================
                        SHARED HELPERS
================================================================*/

/**
 * Set the 'from' address and street based on selected block
 */
function setFromAddress() {
    const blockSelect = document.getElementById("select-block");
    const fromAddressInput = document.getElementById("fromAddress");
    const fromStreetInput = document.getElementById("fromStreet");

    const selectedBlock = blockSelect.options[blockSelect.selectedIndex];
    const addr = selectedBlock?.getAttribute("data-address");
    const navId = selectedBlock?.getAttribute("data-navigation-id");

    fromAddressInput.value = addr || "";
    fromStreetInput.value = document.getElementById("select-from-street").value;
}

/**
 * Handle 'from-street' dropdown change and show relevant sub-street dropdowns
 */
function onFromStreetChange() {
    const fromStreet = document.getElementById("select-from-street").value;

    const secDropdown = document.getElementById("select-from-secondary-street");
    const tertDropdown = document.getElementById("select-from-tertiary-street");
    const blockSelect = document.getElementById("select-block");

    // Reset block dropdown and from inputs
    blockSelect.innerHTML = '<option value="">--Select Block--</option>';
    document.getElementById("fromStreet").value = "";
    document.getElementById("fromAddress").value = "";

    // Hide all secondary/tertiary dropdowns
    secDropdown.style.display = "none";
    tertDropdown.style.display = "none";

    // Hide all grids
    document.getElementById("main-street-grid").innerHTML = "";
    document.getElementById("secondary-street-grid").innerHTML = "";
    document.getElementById("tertiary-street-grid").innerHTML = "";

    // Show relevant dropdown and grid
    if (fromStreet === "MAIN") {
        loadFromMainStreetDropdown();
        showMainStreetGrid();
        document.getElementById("fromStreet").value = "MAIN";
    } else if (fromStreet === "SECONDARY") {
        secDropdown.style.display = "inline";
        loadFromSecondaryStreetDropdown();
        secDropdown.addEventListener("change", onSecondaryStreetChange);
    } else if (fromStreet === "TERTIARY") {
        tertDropdown.style.display = "inline";
        loadFromTertiaryStreetDropdown();
        tertDropdown.addEventListener("change", onTertiaryStreetChange);
    }
}

/**
 * Shows the specified grid and hides the others.
 * @param {string} gridIdToShow - ID of the grid to display.
 */
function showOnlyGrid(gridIdToShow) {
    const grids = ["main-street-grid", "secondary-street-grid", "tertiary-street-grid"];
    grids.forEach(id => {
        document.getElementById(id).style.display = (id === gridIdToShow) ? "block" : "none";
    });
}

/*==============================================================
                        DESTINATION STREET HANDLERS
================================================================*/

/**
 * Handle street type selection for destination
 */
function onStreetTypeChange() {
    const street = document.getElementById("select-street").value;
    const secDropdown = document.getElementById("select-secondary-street");
    const tertDropdown = document.getElementById("select-tertiary-street");

    secDropdown.style.display = "none";
    tertDropdown.style.display = "none";

    switch(street) {
        case "MAIN":
            showMainStreetGrid();
            loadFromMainStreetDropdown();
            loadAvailableAddresses();
            break;
        case "SECONDARY":
            secDropdown.style.display = "inline";
            loadSecondaryStreets();
            break;
        case "TERTIARY":
            tertDropdown.style.display = "inline";
            loadTertiaryStreets();
            break;
        default:
            document.getElementById("select-block").innerHTML = '<option value="">--Select Block--</option>';
            document.getElementById("main-street-grid").innerHTML = "";
    }
}

/**
 * Load available addresses for destination selection based on street type
 */
function loadAvailableAddresses(street = null) {
    if (!street) {
        street = document.getElementById("select-street")?.value;
    }

    if (!street) return;

    let url = `/available-slots?street=${street}`;
    let navId = null;

    if (street === "SECONDARY") {
        navId = document.getElementById("select-secondary-street")?.value;
        if (!navId) return;
        navId = parseInt(navId);
        url += `&navigationId=${navId}`;
    } else if (street === "TERTIARY") {
        navId = document.getElementById("select-tertiary-street")?.value;
        if (!navId) return;
        navId = parseInt(navId);
        url += `&navigationId=${navId}`;
    }

    // -------------------------------------
    // ⭐ NEW: Load the correct grid automatically
    // -------------------------------------
    if (street === "MAIN") {
        showMainStreetGrid();
    } else if (street === "SECONDARY") {
        showSecondaryStreetGrid(navId);
    } else if (street === "TERTIARY") {
        showTertiaryStreetGrid(navId);
    }

    // -------------------------------------
    // Fetch available addresses into dropdown
    // -------------------------------------
    fetch(url)
        .then(r => r.json())
        .then(slots => {
            const addressSelect = document.getElementById("select-address");
            if (!addressSelect) return;

            addressSelect.innerHTML = '<option value="">--Select Address--</option>';

            if (!Array.isArray(slots)) return;

            slots.forEach(slot => {
                const option = document.createElement("option");
                option.value = slot.address;
                option.textContent = slot.address;
                addressSelect.appendChild(option);
            });
        })
        .catch(err => console.error(err));
}

function populateHiddenDropdowns() {
    // Load latestStreetInfo from localStorage
    window.latestStreetInfo = JSON.parse(localStorage.getItem('latestStreetInfo') || "{}");

    if (!window.latestStreetInfo) {
        console.warn("No latestStreetInfo found in localStorage.");
        return;
    }

    const fromStreetSelect = document.getElementById("select-from-street");
    const streetSelect = document.getElementById("select-street");
    const blockSelect = document.getElementById("select-block");
    const secondarySelect = document.getElementById("select-secondary-street");
    const tertiarySelect = document.getElementById("select-tertiary-street");
    const fromSecondarySelect = document.getElementById("select-from-secondary-street");
    const fromTertiarySelect = document.getElementById("select-from-tertiary-street");

    // Clear previous options
    [fromStreetSelect, streetSelect, blockSelect, secondarySelect, tertiarySelect, fromSecondarySelect, fromTertiarySelect].forEach(sel => {
        if (sel) sel.innerHTML = "";
    });

    // ---------- FROM STREET LOGIC ----------
    let fromStreetValue = "MAIN";
    const mainNavId = parseInt(window.latestStreetInfo.mainNavId || '0', 10);
    const subNavId = parseInt(window.latestStreetInfo.subNavId || '0', 10);

    if (mainNavId === 1 && subNavId === 0) {
        fromStreetValue = "MAIN";
    } else if (mainNavId >= 2 && mainNavId <= 6 && subNavId === 0) {
        fromStreetValue = "SECONDARY";
    } else if (mainNavId >= 2 && mainNavId <= 6 && subNavId >= 7 && subNavId <= 16) {
        fromStreetValue = "TERTIARY";
    }

    // ---------- FROM / STREET SELECT ----------
    if (fromStreetSelect) {
        const fromOption = document.createElement("option");
        fromOption.value = fromStreetValue;
        fromOption.text = fromStreetValue === "MAIN" ? "Main Street" :
            fromStreetValue === "SECONDARY" ? "Secondary Street" :
                "Tertiary Street";
        fromStreetSelect.appendChild(fromOption);
        fromStreetSelect.value = fromStreetValue;
    }

    // Sync select-street with select-from-street
    if (streetSelect) {
        const streetOption = document.createElement("option");
        streetOption.value = fromStreetValue;
        streetOption.text = fromStreetValue === "MAIN" ? "Main Street" :
            fromStreetValue === "SECONDARY" ? "Secondary Street" :
                "Tertiary Street";
        streetSelect.appendChild(streetOption);
        streetSelect.value = fromStreetValue;
    }

    // ---------- BLOCK ----------
    if (blockSelect && window.latestStreetInfo.blockName) {
        const blockOption = document.createElement("option");
        blockOption.value = window.latestStreetInfo.blockName;
        blockOption.text = window.latestStreetInfo.blockName;
        blockSelect.appendChild(blockOption);
        blockSelect.value = window.latestStreetInfo.blockName;
    }

    // ---------- SECONDARY / TERTIARY STREETS ----------
    if (window.latestStreetInfo.subStreet) {
        if (secondarySelect) {
            const secOption = document.createElement("option");
            secOption.value = window.latestStreetInfo.subStreet;
            secOption.text = window.latestStreetInfo.subStreet;
            secondarySelect.appendChild(secOption);
            secondarySelect.value = window.latestStreetInfo.subStreet;
        }
        if (tertiarySelect) {
            const terOption = document.createElement("option");
            terOption.value = window.latestStreetInfo.subStreet;
            terOption.text = window.latestStreetInfo.subStreet;
            tertiarySelect.appendChild(terOption);
            tertiarySelect.value = window.latestStreetInfo.subStreet;
        }
    }

    // ---------- FROM SECONDARY STREET ----------
    if (fromSecondarySelect) {
        const secOption = document.createElement("option");
        secOption.value = mainNavId || '';
        secOption.text = window.latestStreetInfo.mainStreet || '';
        fromSecondarySelect.appendChild(secOption);
        fromSecondarySelect.value = mainNavId || '';
    }

    // ---------- FROM TERTIARY STREET ----------
    if (fromTertiarySelect) {
        const terOption = document.createElement("option");
        terOption.value = subNavId || '';
        terOption.text = window.latestStreetInfo.mainStreet || '';
        fromTertiarySelect.appendChild(terOption);
        fromTertiarySelect.value = subNavId || '';
    }

    // ----- SYNC: secondary street -----
    if (secondarySelect && fromSecondarySelect) {
        const secOption = document.createElement("option");
        secOption.value = fromSecondarySelect.value;
        secOption.text = fromSecondarySelect.options[0].text; // same display name
        secondarySelect.appendChild(secOption);
        secondarySelect.value = fromSecondarySelect.value;
    }

    // ----- SYNC: tertiary street -----
    if (tertiarySelect && fromTertiarySelect) {
        const terOption = document.createElement("option");
        terOption.value = fromTertiarySelect.value;
        terOption.text = fromTertiarySelect.options[0].text; // same display name
        tertiarySelect.appendChild(terOption);
        tertiarySelect.value = fromTertiarySelect.value;
    }

    // ---------- DEBUG LOG ----------
    const hiddenDropdowns = [
        "select-from-street",
        "select-from-secondary-street",
        "select-from-tertiary-street",
        "select-block",
        "select-street",
        "select-secondary-street",
        "select-tertiary-street"
    ];

    hiddenDropdowns.forEach(id => {
        const select = document.getElementById(id);
        if (!select) return;
        const values = Array.from(select.options).map(opt => ({
            value: opt.value,
            text: opt.text,
            selected: opt.selected
        }));
        console.log(`Dropdown "${id}":`, values);
    });
}






/**
 * Move block to selected street and address
 */
async function moveBlockToStreet() {
    // Grab hidden selects populated from latestStreetInfo
    const fromStreetSelect = document.getElementById("select-from-street");
    const fromSecondarySelect = document.getElementById("select-from-secondary-street");
    const fromTertiarySelect = document.getElementById("select-from-tertiary-street");
    const blockSelect = document.getElementById("select-block");

    const streetSelect = document.getElementById("select-street");
    const secondarySelect = document.getElementById("select-secondary-street");
    const tertiarySelect = document.getElementById("select-tertiary-street");
    const addressSelect = document.getElementById("select-address");

    const fromStreetInput = document.getElementById("fromStreet");
    const fromAddressInput = document.getElementById("fromAddress");

    // Ensure required info is present
    if (!blockSelect.value || !streetSelect.value || !addressSelect.value) return;

    // Use latestStreetInfo for the "from" values
    const latest = window.latestStreetInfo || {};
    fromStreetInput.value = latest.mainStreet || "";
    fromAddressInput.value = latest.subStreet || ""; // Assuming same address is used
    blockSelect.value = latest.blockName || "";

    // Determine destination navigationId
    let navigationId = null;
    if (streetSelect.value === "SECONDARY") {
        navigationId = secondarySelect.value || latest.mainNavId;
        if (!navigationId) return;
    } else if (streetSelect.value === "TERTIARY") {
        navigationId = tertiarySelect.value || latest.subNavId;
        if (!navigationId) return;
    }

    const blockName = blockSelect.options[blockSelect.selectedIndex].text;
    const fromStreet = fromStreetInput.value;
    const fromAddress = fromAddressInput.value;

    const body = {
        blockId: blockSelect.value,
        blockName,
        fromStreet,
        fromAddress,
        toStreet: streetSelect.value,
        toAddress: addressSelect.value,
        navigationId
    };

    try {
        const res = await fetch("/move-block-cross-street", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });
        if (!res.ok) throw new Error("Move failed");

        // Refresh grids based on destination street
        if (streetSelect.value === "SECONDARY") {
            showSecondaryStreetGrid(navigationId);
        } else if (streetSelect.value === "TERTIARY") {
            showTertiaryStreetGrid(navigationId);
        } else if (streetSelect.value === "MAIN") {
            showMainStreetGrid();
        }

        // Reload available addresses (assuming same function works for all streets)
        loadAvailableAddresses();

        // Populate hidden dropdowns again to reflect new state
        populateHiddenDropdowns(window.latestStreetInfo);

        // Show notification
        showNotification(`Block ${blockName} moved from address ${fromAddress} to address ${addressSelect.value}`);

        // Reset user-selectable dropdowns
        addressSelect.value = "";
    } catch (err) {
        console.error(err);
    }
}



/*==============================================================
                        MAIN STREET
================================================================*/


/**
 * Render Main Street grid
 */
function showMainStreetGrid() {
    showOnlyGrid("main-street-grid");
    const container = document.getElementById("main-street-grid");
    container.innerHTML = `
        <h2>Main Street Grid</h2>
         <button type="button" class="editor-back-btn" onclick="history.back()">← Back</button>
    `;

    fetch("/main-blocks")
        .then(res => res.json())
        .then(slots => {
            if (!slots.length) {
                container.innerHTML += "<p>No blocks found.</p>";
                return;
            }

            const lastOccupiedIndex = slots.reduce((last, slot, idx) => slot.block ? idx : last, -1);
            let gridHtml = '<div class="street-grid">';

            slots.forEach((slot, idx) => {
                const address = slot.address;
                const isOccupied = !!slot.block;
                if (!isOccupied && idx > lastOccupiedIndex + 1) return;
                const extraClass = isOccupied ? ' occupied' : ' empty';
                const displayName = isOccupied ? slot.block.displayName : 'Empty';

                gridHtml += `<div class="slot${extraClass}" data-address="${address}">`;
                gridHtml += `<div class="slot-index">${address}</div>`;

                if (isOccupied) {
                    gridHtml += `<div class="block-card" data-blockid="${slot.block.blockId}" draggable="true" ondragstart="startMainDrag(event)">
                                    <div class="block-title">${displayName}</div>
                                 </div>`;
                } else {
                    gridHtml += `<div class="empty-slot" ondragover="allowMainDrop(event)" ondrop="dropMain(event)">
                                    <div class="empty-indicator-wrapper">
                                        <svg class="empty-indicator" width="40" height="40" viewBox="0 0 40 40">
                                            <circle cx="20" cy="20" r="9" stroke="#2e7d32" stroke-width="2" fill="transparent"/>
                                            <path d="M14 20 L20 14 L26 20" stroke="#2e7d32" stroke-width="2" fill="none"/>
                                        </svg>
                                        <div class="drop-label">DROP HERE</div>
                                    </div>
                                 </div>`;
                }

                gridHtml += '</div>';
            });

            gridHtml += '</div>';
            container.innerHTML += gridHtml;
        })
        .catch(err => console.error("Error rendering main street grid:", err));
}

/*==============================================================
                    MAIN STREET DRAG & DROP
================================================================*/
let draggedMainBlockId = null;

function startMainDrag(event) {
    const blockCard = event.target.closest('.block-card');
    if (!blockCard) return;
    draggedMainBlockId = blockCard.dataset.blockid;
    event.dataTransfer.setData("text/plain", draggedMainBlockId);
    event.dataTransfer.effectAllowed = "move";
}

function allowMainDrop(event) { event.preventDefault(); }

function dropMain(event) {
    event.preventDefault();
    if (!draggedMainBlockId) return;

    const slot = event.currentTarget.closest('.slot');
    if (!slot) return;

    const targetAddress = parseInt(slot.dataset.address);
    const draggedBlockCard = document.querySelector(`.block-card[data-blockid="${draggedMainBlockId}"]`);
    const fromAddress = parseInt(draggedBlockCard.closest('.slot').dataset.address);
    const blockName = draggedBlockCard.querySelector('.block-title').textContent;

    fetch("/move-main-block", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ from: fromAddress, to: targetAddress, blockName: blockName })
    })
        .then(() => {
            fetch("/main-blocks")
                .then(res => res.json())
                .then(slots => {
                    window.mainBlocks = slots;
                    showMainStreetGrid();
                    loadFromMainStreetDropdown();

                    // ✅ Update the "from" inputs
                    const fromStreetInput = document.getElementById("fromStreet");
                    const fromAddressInput = document.getElementById("fromAddress");
                    if (fromStreetInput) fromStreetInput.value = "MAIN";
                    if (fromAddressInput) fromAddressInput.value = fromAddress;

                    // ✅ Load available addresses explicitly for MAIN
                    loadAvailableAddresses("MAIN");

                    // Show notification
                    showNotification(`Block ${blockName} moved from ${fromAddress} to ${targetAddress}`);
                });
        })
        .finally(() => draggedMainBlockId = null);
}

/*==============================================================
                        SECONDARY STREET
================================================================*/

/* Load secondary streets (destination) */
function loadSecondaryStreets() {
    const secondaryDropdown = document.getElementById("select-secondary-street");
    secondaryDropdown.innerHTML = '<option value="">--Select Secondary Street--</option>';

    fetch("/secondary-streets")
        .then(res => res.json())
        .then(data => {
            if (!Array.isArray(data)) return;
            data.forEach(street => {
                const option = document.createElement("option");
                option.value = street.blockId;
                option.textContent = street.displayName;
                secondaryDropdown.appendChild(option);
            });
        });
}

/* Populate 'from' secondary street dropdown */
function loadFromSecondaryStreetDropdown() {
    const drop = document.getElementById("select-from-secondary-street");
    drop.innerHTML = '<option value="">--Select Secondary Street--</option>';

    fetch("/secondary-streets")
        .then(r => r.json())
        .then(data => {
            data.forEach(street => {
                const opt = document.createElement("option");
                opt.value = street.blockId;
                opt.textContent = street.displayName;
                drop.appendChild(opt);
            });
        });
}

/* Handle secondary street selection (from dropdown) */
function onSecondaryStreetChange() {
    const secDropdown = document.getElementById("select-from-secondary-street");
    const selectedNavId = secDropdown.value;
    const blockSelect = document.getElementById("select-block");

    blockSelect.innerHTML = '<option value="">--Select Block--</option>';
    document.getElementById("fromAddress").value = "";

    if (!selectedNavId) return;

    fetch(`/secondary-blocks?navigationId=${selectedNavId}`)
        .then(res => res.json())
        .then(slots => {
            slots.forEach(slot => {
                if (!slot.block) return;
                const o = document.createElement("option");
                o.value = slot.block.blockId;
                o.textContent = slot.block.displayName;
                o.setAttribute("data-address", slot.address);
                blockSelect.appendChild(o);
            });
        });
}

/* Load blocks for 'from' dropdown for a secondary street */
function loadSecondaryStreetBlocksForFromDropdown(navigationId) {
    const blockSelect = document.getElementById("select-block");
    blockSelect.innerHTML = '<option value="">--Select Block--</option>';

    if (typeof addBlock === "function") {
        // remove previous secondary blocks from allBlocks
        window.allBlocks = window.allBlocks.filter(b => b.streetType !== "SECONDARY");
    }

    fetch(`/secondary-blocks?navigationId=${navigationId}`)
        .then(res => res.json())
        .then(slots => {
            slots.forEach(slot => {
                if (!slot.block) return;

                const o = document.createElement("option");
                o.value = slot.block.blockId;
                o.textContent = slot.block.displayName;
                o.setAttribute("data-address", slot.address);
                blockSelect.appendChild(o);

                // Add to global allBlocks array
                if (typeof addBlock === "function") {
                    addBlock(slot.block.blockId, slot.block.displayName, "SECONDARY", navigationId);
                }
            });
        });
}


/* Handle secondary street destination selection */
function onSecondaryStreetDestinationChange(navId) {
    showSecondaryStreetGrid(navId);
    loadAvailableAddresses();
}

/* Show secondary street grid */
function showSecondaryStreetGrid(navId) {
    showOnlyGrid("secondary-street-grid");
    const gridContainer = document.getElementById("secondary-street-grid");
    if (!navId) { gridContainer.innerHTML = ""; return; }

    gridContainer.innerHTML = `
        <h2>Secondary Street Grid</h2>
          <button type="button" class="editor-back-btn" onclick="history.back()">← Back</button>
    `;

    fetch(`/secondary-blocks?navigationId=${navId}`)
        .then(res => res.json())
        .then(slots => {
            if (!slots.length) { gridContainer.innerHTML += "<p>No blocks found.</p>"; return; }

            const lastOccupiedIndex = slots.reduce((last, slot, idx) => slot.block ? idx : last, -1);
            let html = '<div class="street-grid">';

            slots.forEach((slot, idx) => {
                const address = slot.address || `label-${slot.block?.blockId}`;
                const isOccupied = !!slot.block;
                if (!isOccupied && idx > lastOccupiedIndex + 1) return;

                const extraClass = isOccupied ? ' occupied' : ' empty';
                const displayName = isOccupied ? slot.block.displayName : 'Empty';

                html += `<div class="slot${extraClass}" data-address="${address}">`;
                html += `<div class="slot-index">${address}</div>`;

                if (isOccupied) {
                    html += `<div class="block-card" data-blockid="${slot.block.blockId}" draggable="true" ondragstart="startSecondaryDrag(event)">
                                <div class="block-title">${displayName}</div>
                             </div>`;
                } else {
                    html += `<div class="empty-slot" ondragover="allowSecondaryDrop(event)" ondrop="dropSecondary(event)">
                                <div class="empty-indicator-wrapper">
                                    <svg class="empty-indicator" width="40" height="40" viewBox="0 0 40 40">
                                        <circle cx="20" cy="20" r="9" stroke="#1976d2" stroke-width="2" fill="transparent"/>
                                        <path d="M14 20 L20 14 L26 20" stroke="#1976d2" stroke-width="2" fill="none"/>
                                    </svg>
                                    <div class="drop-label">DROP HERE</div>
                                </div>
                             </div>`;
                }

                html += `</div>`;
            });

            html += '</div>';
            gridContainer.innerHTML += html;
        });
}

/* SECONDARY DRAG & DROP HANDLERS */
let draggedBlockId = null;

function startSecondaryDrag(event) {
    const blockCard = event.target.closest('.block-card');
    if (!blockCard) return;
    draggedBlockId = blockCard.dataset.blockid;
    event.dataTransfer.setData("text/plain", draggedBlockId);
    event.dataTransfer.effectAllowed = "move";
}

function allowSecondaryDrop(event) { event.preventDefault(); }

function dropSecondary(event) {
    event.preventDefault();
    if (!draggedBlockId) return;

    const slot = event.currentTarget.closest('.slot');
    if (!slot) return;

    const targetAddress = parseInt(slot.dataset.address);
    const navId = parseInt(document.getElementById("select-secondary-street").value);
    const draggedBlockCard = document.querySelector(`.block-card[data-blockid="${draggedBlockId}"]`);
    const fromAddress = parseInt(draggedBlockCard.closest('.slot').dataset.address);
    const blockName = draggedBlockCard.querySelector('.block-title').textContent;

    fetch("/move-secondary-block", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ from: fromAddress, to: targetAddress, navigationId: navId, blockName: blockName })
    })
        .then(() => {
            showSecondaryStreetGrid(navId);
            loadAvailableAddresses();
            loadSecondaryStreetBlocksForFromDropdown(navId);

            //  Show notification here
            showNotification(`Block ${blockName} moved from ${fromAddress} to ${targetAddress}`);
        })
        .finally(() => draggedBlockId = null);
}

/*==============================================================
                        TERTIARY STREET
================================================================*/

/* Load tertiary streets (destination) */
function loadTertiaryStreets() {
    const tertDropdown = document.getElementById("select-tertiary-street");
    tertDropdown.innerHTML = '<option value="">--Select Tertiary Street--</option>';

    fetch("/tertiary-streets")
        .then(res => res.json())
        .then(data => {
            data.forEach(street => {
                const option = document.createElement("option");
                option.value = street.targetNavigationId;
                option.textContent = street.displayName;
                tertDropdown.appendChild(option);
            });
        });
}

/* Load tertiary streets (from dropdown) */
function loadTertiaryStreetBlocksForFromDropdown(navigationId) {
    const blockSelect = document.getElementById("select-block");
    blockSelect.innerHTML = '<option value="">--Select Block--</option>';

    if (typeof addBlock === "function") {
        // remove previous tertiary blocks from allBlocks
        window.allBlocks = window.allBlocks.filter(b => b.streetType !== "TERTIARY");
    }

    fetch(`/tertiary-blocks?navigationId=${navigationId}`)
        .then(res => res.json())
        .then(slots => {
            slots.forEach(slot => {
                if (!slot.block) return;

                const o = document.createElement("option");
                o.value = slot.block.blockId;
                o.textContent = slot.block.displayName;
                o.setAttribute("data-address", slot.address);
                blockSelect.appendChild(o);

                // Add to global allBlocks array
                if (typeof addBlock === "function") {
                    addBlock(slot.block.blockId, slot.block.displayName, "TERTIARY", navigationId);
                }
            });
        });
}
/* Handle tertiary street selection (from dropdown) */
function onTertiaryStreetChange() {
    const tertiarySelect = document.getElementById("select-from-tertiary-street");
    const blockSelect = document.getElementById("select-block");
    const navId = tertiarySelect.value;

    blockSelect.innerHTML = '<option value="">--Select Block--</option>';
    document.getElementById("fromAddress").value = "";

    if (!navId) return;

    fetch(`/tertiary-blocks?navigationId=${navId}`)
        .then(res => res.json())
        .then(slots => {
            slots.forEach(slot => {
                if (!slot.block) return;
                const o = document.createElement("option");
                o.value = slot.block.blockId;
                o.textContent = slot.block.displayName;
                o.setAttribute("data-address", slot.address);
                blockSelect.appendChild(o);
            });
        });
}

/* Load tertiary blocks for 'from' dropdown */
function loadTertiaryStreetBlocksForFromDropdown(navigationId) {
    const blockSelect = document.getElementById("select-block");
    blockSelect.innerHTML = '<option value="">--Select Block--</option>';

    fetch(`/tertiary-blocks?navigationId=${navigationId}`)
        .then(res => res.json())
        .then(slots => {
            slots.forEach(slot => {
                if (!slot.block) return;
                const o = document.createElement("option");
                o.value = slot.block.blockId;
                o.textContent = slot.block.displayName;
                o.setAttribute("data-address", slot.address);
                blockSelect.appendChild(o);
            });
        });
}

/* Handle tertiary street destination selection */
function onTertiaryStreetDestinationChange(navId) {
    showTertiaryStreetGrid(navId);
    loadAvailableAddresses();
}

/* Show tertiary street grid */
function showTertiaryStreetGrid(navId) {
    showOnlyGrid("tertiary-street-grid");
    const gridContainer = document.getElementById("tertiary-street-grid");
    if (!navId) { gridContainer.innerHTML = ""; return; }

    gridContainer.innerHTML = `
        <h2>Tertiary Street Grid</h2>
          <button type="button" class="editor-back-btn" onclick="history.back()">← Back</button>
    `;

    fetch(`/tertiary-blocks?navigationId=${navId}`)
        .then(res => res.json())
        .then(slots => {
            if (!slots.length) { gridContainer.innerHTML += "<p>No blocks found.</p>"; return; }

            const lastOccupiedIndex = slots.reduce((last, slot, idx) => slot.block ? idx : last, -1);
            let html = '<div class="street-grid">';

            slots.forEach((slot, idx) => {
                const address = slot.address;
                const isOccupied = !!slot.block;
                if (!isOccupied && idx > lastOccupiedIndex + 1) return;

                const extraClass = isOccupied ? ' occupied' : ' empty';
                const displayName = isOccupied ? slot.block.displayName : 'Empty';

                html += `<div class="slot${extraClass}" data-address="${address}">`;
                html += `<div class="slot-index">${address}</div>`;

                if (isOccupied) {
                    html += `<div class="block-card" data-blockid="${slot.block.blockId}" draggable="true" ondragstart="startTertiaryDrag(event)">
                                <div class="block-title">${displayName}</div>
                             </div>`;
                } else {
                    html += `<div class="empty-slot" ondragover="allowTertiaryDrop(event)" ondrop="dropTertiary(event)">
                                <div class="empty-indicator-wrapper">
                                    <svg class="empty-indicator" width="40" height="40" viewBox="0 0 40 40">
                                        <circle cx="20" cy="20" r="9" stroke="#1976d2" stroke-width="2" fill="transparent"/>
                                        <path d="M14 20 L20 14 L26 20" stroke="#1976d2" stroke-width="2" fill="none"/>
                                    </svg>
                                    <div class="drop-label">DROP HERE</div>
                                </div>
                             </div>`;
                }

                html += `</div>`;
            });

            html += '</div>';
            gridContainer.innerHTML += html;
        });
}

/* TERTIARY DRAG & DROP HANDLERS */
let draggedTertiaryBlockId = null;

function startTertiaryDrag(event) {
    const blockCard = event.target.closest('.block-card');
    if (!blockCard) return;
    draggedTertiaryBlockId = blockCard.dataset.blockid;
    event.dataTransfer.setData("text/plain", draggedTertiaryBlockId);
    event.dataTransfer.effectAllowed = "move";
}

function allowTertiaryDrop(event) { event.preventDefault(); }

function dropTertiary(event) {
    event.preventDefault();
    if (!draggedTertiaryBlockId) return;

    const slot = event.currentTarget.closest('.slot');
    if (!slot) return;

    const targetAddress = parseInt(slot.dataset.address);
    const navId = parseInt(document.getElementById("select-tertiary-street").value);
    const draggedBlockCard = document.querySelector(`.block-card[data-blockid="${draggedTertiaryBlockId}"]`);
    const fromAddress = parseInt(draggedBlockCard.closest('.slot').dataset.address);
    const blockName = draggedBlockCard.querySelector('.block-title').textContent;

    fetch("/move-tertiary-block", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ from: fromAddress, to: targetAddress, navigationId: navId, blockName: blockName })
    })
        .then(() => {
            showTertiaryStreetGrid(navId);
            loadAvailableAddresses();
            loadTertiaryStreetBlocksForFromDropdown(navId);

            //  Show notification here
            showNotification(`Block ${blockName} moved from ${fromAddress} to ${targetAddress}`);
        })
        .finally(() => draggedTertiaryBlockId = null);
}

/*==============================================================
                        MAIN STREET DROPDOWN (SOURCE)
================================================================*/
function loadFromMainStreetDropdown() {
    const drop = document.getElementById("select-block");
    const selectedValue = drop.value;

    drop.innerHTML = '<option value="">--Select Block--</option>';

    fetch("/main-blocks")
        .then(r => r.json())
        .then(slots => {
            slots.forEach(slot => {
                if (!slot.block) return;

                const opt = document.createElement("option");
                opt.value = slot.block.blockId;
                opt.textContent = slot.block.displayName;
                opt.setAttribute("data-address", slot.address);
                drop.appendChild(opt);
            });

            if (selectedValue) drop.value = selectedValue;
        })
        .catch(err => console.error("Error loading main blocks:", err));
}
function loadCorrectStreetGrid() {
    const info = window.latestStreetInfo;
    if (!info) {
        console.error("Missing stored street data.");
        return;
    }

    // Hide all grids first
    showOnlyGrid(null);

    // MAIN STREET
    if (info.mainStreet === "MAIN") {
        showMainStreetGrid();
        return;
    }

    // SECONDARY STREET
    if (info.mainStreet === "SECONDARY") {
        const navId = info.mainNavId;   // THIS is the correct one
        showSecondaryStreetGrid(navId);
        return;
    }

    // TERTIARY STREET
    if (info.mainStreet === "TERTIARY") {
        const navId = info.subNavId;   // THIS is the correct one
        showTertiaryStreetGrid(navId);
        return;
    }
}

