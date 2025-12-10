/*==============================================================
                        SHARED HELPERS
================================================================*/


/**
 * Handle 'from-street' dropdown change and show relevant sub-street dropdowns
 */
function onFromStreetChange() {
    const fromStreet = document.getElementById("select-from-street").value;
    const secDropdown = document.getElementById("select-from-secondary-street");
    const tertDropdown = document.getElementById("select-from-tertiary-street");
    const blockSelect = document.getElementById("select-block");

    // Reset
    blockSelect.innerHTML = '<option value="">--Select Block--</option>';
    document.getElementById("fromStreet").value = "";
    document.getElementById("fromAddress").value = "";
    secDropdown.style.display = "none";
    tertDropdown.style.display = "none";

    // Show relevant dropdown
    if (fromStreet === "MAIN") {
        loadFromMainStreetDropdown();
        showMainStreetGrid();
        document.getElementById("fromStreet").value = "MAIN";
    } else if (fromStreet === "SECONDARY") {
        secDropdown.style.display = "inline";
        loadFromSecondaryStreetDropdown();
        secDropdown.addEventListener("change", () => {
            onSecondaryStreetChange();
            syncDestinationDropdowns(); // sync when secondary changes
        });
    } else if (fromStreet === "TERTIARY") {
        tertDropdown.style.display = "inline";
        loadFromTertiaryStreetDropdown();
        tertDropdown.addEventListener("change", () => {
            onTertiaryStreetChange();
            syncDestinationDropdowns(); // sync when tertiary changes
        });
    }

    // Sync destination street dropdowns
    syncDestinationDropdowns();
}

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
 * Shows the specified grid and hides the others.
 * @param {string} gridIdToShow - ID of the grid to display.
 */
function showOnlyGrid(gridIdToShow) {
    const grids = ["main-street-grid", "secondary-street-grid", "tertiary-street-grid"];
    grids.forEach(id => {
        document.getElementById(id).style.display = (id === gridIdToShow) ? "block" : "none";
    });
}

/**
 * Sync destination dropdowns to match the source dropdown selections
 */
function syncDestinationDropdowns() {
    const fromStreet = document.getElementById("select-from-street").value;
    const fromSecondary = document.getElementById("select-from-secondary-street").value;
    const fromTertiary = document.getElementById("select-from-tertiary-street").value;

    const destStreet = document.getElementById("select-street");
    const destSecondary = document.getElementById("select-secondary-street");
    const destTertiary = document.getElementById("select-tertiary-street");

    if (destStreet) {
        destStreet.value = fromStreet || "";
        // Trigger any listener that populates secondary options
        destStreet.dispatchEvent(new Event("change"));
    }

    // Mirror secondary after options are populated
    if (destSecondary) {
        // Wait for the options to be available
        setTimeout(() => {
            if (fromSecondary) {
                destSecondary.value = fromSecondary;
                destSecondary.dispatchEvent(new Event("change")); // trigger tertiary population if needed
            }
        }, 50); // delay ensures options exist
    }

    // Mirror tertiary after secondary is populated
    if (destTertiary) {
        setTimeout(() => {
            if (fromTertiary) {
                destTertiary.value = fromTertiary;
                destTertiary.dispatchEvent(new Event("change"));
            }
        }, 100); // slightly longer to wait for secondary → tertiary population
    }

    // Keep hidden
    if (destStreet) destStreet.style.display = "none";
    if (destSecondary) destSecondary.style.display = "none";
    if (destTertiary) destTertiary.style.display = "none";

    // Only display main street grid if MAIN is selected ----
    const mainGrid = document.getElementById("main-street-grid");
    if (mainGrid) {
        if (fromStreet === "MAIN") {
            mainGrid.style.display = "block"; // show main street grid
        } else {
            mainGrid.style.display = "none"; // hide it otherwise
        }
    }

    loadAvailableAddresses();

    console.log("[SYNC] Mirrored values:", {
        destStreet: destStreet?.value,
        destSecondary: destSecondary?.value,
        destTertiary: destTertiary?.value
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
async function moveBlockToStreet() {
    // List of all dropdown IDs to validate
    const dropdownIds = [
        "select-from-street",
        "select-from-secondary-street",
        "select-from-tertiary-street",
        "select-block",
        "select-address"
    ];

    let hasError = false;

    // Clear previous errors first
    dropdownIds.forEach(id => {
        const select = document.getElementById(id);
        const errorDiv = document.getElementById(`${id}-error`);
        if (select && errorDiv) {
            errorDiv.style.display = "none";
            select.style.borderColor = "";
        }
    });

    // Validate visible dropdowns
    for (const id of dropdownIds) {
        const select = document.getElementById(id);
        const errorDiv = document.getElementById(`${id}-error`);

        if (select && errorDiv && select.offsetParent !== null) { // only validate visible
            if (!select.value) {
                errorDiv.textContent = "Please select an option.";
                errorDiv.style.display = "block";
                select.style.borderColor = "red";
                if (!hasError) select.focus(); // focus first invalid field
                hasError = true;
            }
        }
    }

    if (hasError) return; // Stop execution if any validation failed

    const blockSelect = document.getElementById("select-block");
    const streetSelect = document.getElementById("select-street");
    const addressSelect = document.getElementById("select-address");
    const fromStreetInput = document.getElementById("fromStreet");
    const fromAddressInput = document.getElementById("fromAddress");


    if (!blockSelect.value || !streetSelect.value || !addressSelect.value) return;

    // Get the navigationId based on destination street
    let navigationId = null;
    if (streetSelect.value === "SECONDARY") {
        navigationId = document.getElementById("select-secondary-street").value;
        if (!navigationId) return;
    } else if (streetSelect.value === "TERTIARY") {
        navigationId = document.getElementById("select-tertiary-street").value;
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

    // Debug: log all values before sending
    console.log("Form values to send:", body);

    try {
        const res = await fetch("/move-block-cross-street", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });
        if (!res.ok) throw new Error("Move failed");

        // Refresh grids and dropdowns based on destination street
        if (streetSelect.value === "SECONDARY") {
            showSecondaryStreetGrid(navigationId);
            loadAvailableAddresses();
            loadSecondaryStreetBlocksForFromDropdown(navigationId);
        } else if (streetSelect.value === "TERTIARY") {
            showTertiaryStreetGrid(navigationId);
            loadAvailableAddresses();
            loadTertiaryStreetBlocksForFromDropdown(navigationId);
        } else if (streetSelect.value === "MAIN") {
            showMainStreetGrid();
            loadFromMainStreetDropdown();
            loadAvailableAddresses();
        }

        //Show notification for dropdown move
        showNotification(`Block ${blockName} moved from address ${fromAddress} to address ${addressSelect.value} `);

        // Reset selection
        blockSelect.value = "";
        addressSelect.value = "";
        fromStreetInput.value = "";
        fromAddressInput.value = "";

    } catch (err) {
        console.error(err);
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

    // Clear container
    container.innerHTML = `
        <h2>Main Street Grid</h2>
        <a href="/main"><button type="button">Back to Home</button></a>
        <div class="street-grid" id="main-grid-inner" style="display: flex; flex-wrap: nowrap; overflow-x: auto;"></div>
    `;

    const gridContainer = document.getElementById("main-grid-inner");

    fetch("/main-blocks")
        .then(res => res.json())
        .then(slots => {
            if (!slots.length) {
                gridContainer.innerHTML = "<p>No blocks found.</p>";
                return;
            }

            const lastOccupiedIndex = slots.reduce((last, slot, idx) => slot.block ? idx : last, -1);
            let gridHtml = '';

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

            gridContainer.innerHTML = gridHtml;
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

                    //  Update the "from" inputs
                    const fromStreetInput = document.getElementById("fromStreet");
                    const fromAddressInput = document.getElementById("fromAddress");
                    if (fromStreetInput) fromStreetInput.value = "MAIN";
                    if (fromAddressInput) fromAddressInput.value = fromAddress;

                    // Load available addresses explicitly for MAIN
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
         <p>Drag and drop a block to a new position in the grid. Only valid positions are allowed. Release the block to move it.</p>
             <a href="/secondary?navigationId=${navId}"><button type="button">Back to Secondary Overview</button></a>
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
function loadFromTertiaryStreetDropdown() {
    const drop = document.getElementById("select-from-tertiary-street");
    drop.innerHTML = '<option value="">--Select Tertiary Street--</option>';

    fetch("/tertiary-streets")
        .then(res => res.json())
        .then(data => {
            data.forEach(street => {
                const navId = street.targetNavigationId || street.blockId;
                const opt = document.createElement("option");
                opt.value = navId;
                opt.textContent = street.displayName || "Unnamed";
                drop.appendChild(opt);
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
         <p>Drag and drop a block to a new position in the grid. Only valid positions are allowed. Release the block to move it.</p>
           <a href="/tertiary?navigationId=${navId}"><button type="button">Back to Tertiary Overview</button></a>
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

function goBack() {
    history.back();
    setTimeout(() => location.reload(), 100);
}