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
        showMainStreetGrid();
        document.getElementById("fromStreet").value = "MAIN";
    } else if (fromStreet === "SECONDARY") {
        secDropdown.style.display = "inline";
        secDropdown.addEventListener("change", onSecondaryStreetChange);
    } else if (fromStreet === "TERTIARY") {
        tertDropdown.style.display = "inline";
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

    if (street === "SECONDARY") {
        const val = document.getElementById("select-secondary-street")?.value;
        if (!val) return;
        url += `&navigationId=${parseInt(val)}`;
    } else if (street === "TERTIARY") {
        const val = document.getElementById("select-tertiary-street")?.value;
        if (!val) return;
        url += `&navigationId=${parseInt(val)}`;
    }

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

/**
 * Move block to selected street and address
 */
/**
 * Move block to selected street and address
 */
async function moveBlockToStreet() {
    const blockSelect = document.getElementById("select-block");
    const streetSelect = document.getElementById("select-street");
    const addressSelect = document.getElementById("select-address");
    const fromStreetInput = document.getElementById("fromStreet");
    const fromAddressInput = document.getElementById("fromAddress");

    if (!blockSelect.value || !streetSelect.value || !addressSelect.value) {
        console.warn("One or more required fields are empty.");
        return;
    }

    // Get the navigationId based on destination street
    let navigationId = null;
    if (streetSelect.value === "MAIN") {
        navigationId = window.latestStreetInfo.mainNavId || 1; // fallback if missing
    } else if (streetSelect.value === "SECONDARY") {
        navigationId = document.getElementById("select-secondary-street")?.value;
        if (!navigationId) {
            console.warn("Secondary street navigationId is missing");
            return;
        }
    } else if (streetSelect.value === "TERTIARY") {
        navigationId = document.getElementById("select-tertiary-street")?.value;
        if (!navigationId) {
            console.warn("Tertiary street navigationId is missing");
            return;
        }
    }

    const blockName = blockSelect.options[blockSelect.selectedIndex]?.text;
    const fromStreet = fromStreetInput?.value;
    const fromAddress = fromAddressInput?.value;

    // --- DEBUG: log all values before sending ---
    console.log("=== MOVE BLOCK DEBUG ===");
    console.log("blockId:", blockSelect.value);
    console.log("blockName:", blockName);
    console.log("fromStreet:", fromStreet);
    console.log("fromAddress:", fromAddress);
    console.log("toStreet:", streetSelect.value);
    console.log("toAddress:", addressSelect.value);
    console.log("navigationId:", navigationId);
    console.log("========================");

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

        // --- DEBUG: log raw response ---
        console.log("Server response:", res);

        if (!res.ok) {
            const errText = await res.text();
            console.error("Move failed. Server response text:", errText);
            throw new Error(`Move failed: ${errText}`);
        }

        // Refresh grids and dropdowns based on destination street
        if (streetSelect.value === "SECONDARY") {
            showSecondaryStreetGrid(navigationId);
            loadAvailableAddresses();
        } else if (streetSelect.value === "TERTIARY") {
            showTertiaryStreetGrid(navigationId);
            loadAvailableAddresses();
        } else if (streetSelect.value === "MAIN") {
            showMainStreetGrid();
            loadAvailableAddresses();
        }

        // Refresh dropdowns to reflect updated block location
        populateHiddenDropdowns();
        // Show notification for dropdown move
        showNotification(`Block ${blockName} moved from address ${fromAddress} to address ${addressSelect.value}`);

        // Reset selection
        blockSelect.value = "";
        addressSelect.value = "";
        fromStreetInput.value = "";
        fromAddressInput.value = "";

    } catch (err) {
        console.error("Error during moveBlockToStreet:", err);
    }
}



/*==============================================================
                        MAIN STREET
================================================================*/

/**
 * Populate Main Street block dropdown
 */
function populateMainStreetBlocks() {
    const blockSelect = document.getElementById("select-block");
    blockSelect.innerHTML = '<option value="">--Select Block--</option>';

    (window.mainBlocks || []).forEach(slot => {
        const option = document.createElement("option");
        const blockId = slot.block ? slot.block.blockId : slot.address;
        const displayName = slot.block ? slot.block.displayName : `Empty-${String(slot.address).padStart(2, '0')}`;

        option.value = blockId;
        option.textContent = displayName;
        option.setAttribute("data-address", slot.address);
        blockSelect.appendChild(option);
    });

    document.getElementById("fromStreet").value = "MAIN";
}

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
            //  Show notification here
            showNotification(`Block ${blockName} moved from ${fromAddress} to ${targetAddress}`);
        })
        .finally(() => draggedTertiaryBlockId = null);
}

/*==============================================================
                        SHARED HELPERS
================================================================*/

/**
 * Populate all hidden dropdowns from localStorage/latestStreetInfo
 * and autofill the "from" inputs.
 */
function populateHiddenDropdowns() {
    // Load latestStreetInfo from localStorage
    window.latestStreetInfo = JSON.parse(localStorage.getItem('latestStreetInfo') || "{}");
    if (!window.latestStreetInfo) {
        console.warn("No latestStreetInfo found in localStorage.");
        return;
    }

    // DOM references
    const selects = {
        fromStreet: document.getElementById("select-from-street"),
        toStreet: document.getElementById("select-street"),
        block: document.getElementById("select-block"),
        secondary: document.getElementById("select-secondary-street"),
        tertiary: document.getElementById("select-tertiary-street"),
        fromSecondary: document.getElementById("select-from-secondary-street"),
        fromTertiary: document.getElementById("select-from-tertiary-street"),
        fromAddress: document.getElementById("fromAddress")
    };

    // Clear previous options
    Object.values(selects).forEach(sel => { if (sel) sel.innerHTML = ""; });

    // ---------- DETERMINE FROM STREET ----------
    let fromStreetValue = "MAIN";
    const mainNavId = parseInt(window.latestStreetInfo.mainNavId || '0', 10);
    const subNavId = parseInt(window.latestStreetInfo.subNavId || '0', 10);

    if (mainNavId === 1 && subNavId === 0) fromStreetValue = "MAIN";
    else if (mainNavId >= 2 && mainNavId <= 6 && subNavId === 0) fromStreetValue = "SECONDARY";
    else if (mainNavId >= 2 && mainNavId <= 6 && subNavId >= 7 && subNavId <= 16) fromStreetValue = "TERTIARY";

    const streetDisplayName = fromStreetValue === "MAIN" ? "Main Street" :
        fromStreetValue === "SECONDARY" ? "Secondary Street" : "Tertiary Street";

    // ---------- POPULATE FROM / TO STREET SELECTS ----------
    if (selects.fromStreet) {
        const opt = new Option(streetDisplayName, fromStreetValue);
        selects.fromStreet.add(opt);
        selects.fromStreet.value = fromStreetValue;
    }
    if (selects.toStreet) {
        const opt = new Option(streetDisplayName, fromStreetValue);
        selects.toStreet.add(opt);
        selects.toStreet.value = fromStreetValue;
    }

    // ---------- POPULATE BLOCK & FROM ADDRESS ----------
    if (selects.block && window.latestStreetInfo.blockName) {
        selects.block.innerHTML = "";
        const blockSelect = selects.block;
        const storedBlockId = window.latestStreetInfo.blockId;

        // Helper to add option and fill FROM fields
        const addOptionAndFill = (blockId, address) => {
            const opt = new Option(window.latestStreetInfo.blockName, blockId);
            opt.setAttribute("data-address", address || window.latestStreetInfo.address || "");
            blockSelect.add(opt);
            blockSelect.value = blockId;

            // Update latestStreetInfo address if provided
            if (address) window.latestStreetInfo.address = address;

            // Now fill FROM fields safely
            fillFromFields();

            console.log("Block option loaded:", {
                blockName: window.latestStreetInfo.blockName,
                blockId,
                fromStreet: fromStreetValue,
                fromAddress: window.latestStreetInfo.address
            });
        };

        // Function to fetch latest address based on street type
        const fetchLatestAddress = () => {
            const navIdForAddress = (fromStreetValue === "MAIN") ? mainNavId : subNavId;
            if (!navIdForAddress) return Promise.resolve(""); // nothing to fetch

            return fetch(`/api/blocks/latest-address?navId=${navIdForAddress}`)
                .then(r => r.ok ? r.text() : "")
                .catch(err => {
                    console.error("Failed to fetch latest fromAddress:", err);
                    return "";
                });
        };

        // If storedBlockId exists, use it
        if (storedBlockId && storedBlockId !== "0") {
            fetchLatestAddress().then(address => addOptionAndFill(storedBlockId, address));
        } else {
            // Otherwise fetch latest block ID first
            fetch("/api/blocks/latest-id")
                .then(r => r.ok ? r.text() : "")
                .then(blockId => {
                    if (!blockId || blockId === "0") {
                        console.warn("Invalid blockId fetched from server:", blockId);

                        if (storedBlockId && storedBlockId !== "0") {
                            console.log("Falling back to stored blockId:", storedBlockId);
                            fetchLatestAddress().then(address => addOptionAndFill(storedBlockId, address));
                        } else {
                            console.error("No valid blockId available at all.");
                        }
                        return;
                    }

                    // Store new blockId
                    window.latestStreetInfo.blockId = blockId;
                    localStorage.setItem("latestStreetInfo", JSON.stringify(window.latestStreetInfo));

                    // Fetch latest address and then add option
                    fetchLatestAddress().then(address => addOptionAndFill(blockId, address));
                })
                .catch(err => console.error("Failed to fetch latest block ID:", err));
        }
    }


    // ---------- POPULATE SECONDARY / TERTIARY STREETS ----------
    if (window.latestStreetInfo.subStreet) {
        if (selects.secondary) {
            const opt = new Option(window.latestStreetInfo.subStreet, window.latestStreetInfo.subStreet);
            selects.secondary.add(opt);
            selects.secondary.value = window.latestStreetInfo.subStreet;
        }
        if (selects.tertiary) {
            const opt = new Option(window.latestStreetInfo.subStreet, window.latestStreetInfo.subStreet);
            selects.tertiary.add(opt);
            selects.tertiary.value = window.latestStreetInfo.subStreet;
        }
    }

    // ---------- FROM SECONDARY / TERTIARY ----------
    if (selects.fromSecondary) {
        const opt = new Option(window.latestStreetInfo.mainStreet || "", mainNavId || "");
        selects.fromSecondary.add(opt);
        selects.fromSecondary.value = mainNavId || "";
    }
    if (selects.fromTertiary) {
        const opt = new Option(window.latestStreetInfo.mainStreet || "", subNavId || "");
        selects.fromTertiary.add(opt);
        selects.fromTertiary.value = subNavId || "";
    }

    // ---------- SYNC SECONDARY / TERTIARY ----------
    if (selects.secondary && selects.fromSecondary) {
        const opt = new Option(selects.fromSecondary.options[0].text, selects.fromSecondary.value);
        selects.secondary.add(opt);
        selects.secondary.value = selects.fromSecondary.value;
    }
    if (selects.tertiary && selects.fromTertiary) {
        const opt = new Option(selects.fromTertiary.options[0].text, selects.fromTertiary.value);
        selects.tertiary.add(opt);
        selects.tertiary.value = selects.fromTertiary.value;
    }

    // ---------- LOAD ADDRESSES ----------
    const toStreet = selects.toStreet?.value;
    if (toStreet) loadAvailableAddresses(toStreet);

    // ---------- SHOW GRID ----------
    switch (toStreet) {
        case "MAIN":
            showMainStreetGrid();
            break;
        case "SECONDARY":
            const secNavId = parseInt(selects.secondary?.value || 0);
            if (secNavId) showSecondaryStreetGrid(secNavId);
            break;
        case "TERTIARY":
            const tertNavId = parseInt(selects.tertiary?.value || 0);
            if (tertNavId) showTertiaryStreetGrid(tertNavId);
            break;
    }
}


/**
 * Autofill FROM inputs using selected block / street info
 */
function fillFromFields() {
    const blockSelect = document.getElementById("select-block");
    const fromStreetInput = document.getElementById("fromStreet");
    const fromAddressInput = document.getElementById("fromAddress");

    if (!blockSelect || !fromStreetInput || !fromAddressInput) return;

    const selectedBlock = blockSelect.options[blockSelect.selectedIndex];
    const addr = selectedBlock?.getAttribute("data-address") || window.latestStreetInfo?.address || "";

    fromStreetInput.value = document.getElementById("select-from-street")?.value || "";
    fromAddressInput.value = addr;

    console.log("From fields set:", { fromStreet: fromStreetInput.value, fromAddress: fromAddressInput.value });
}

/*==============================================================
                        CALL POPULATE ON LOAD
================================================================*/
document.addEventListener("DOMContentLoaded", () => {
    populateHiddenDropdowns();
});


