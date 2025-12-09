/*==============================================================
                    SET FROM ADDRESS
================================================================*/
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

/*==============================================================
                    HANDLE FROM-STREET CHANGE
================================================================*/
function onFromStreetChange() {
    const fromStreet = document.getElementById("select-from-street").value;

    const secDropdown = document.getElementById("select-from-secondary-street");
    const tertDropdown = document.getElementById("select-from-tertiary-street");
    const blockSelect = document.getElementById("select-block");

    blockSelect.innerHTML = '<option value="">--Select Block--</option>';
    document.getElementById("fromStreet").value = "";
    document.getElementById("fromAddress").value = "";
    secDropdown.style.display = "none";
    tertDropdown.style.display = "none";

    if (fromStreet === "MAIN") {
        loadFromMainStreetDropdown();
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
/*==============================================================
                    MAIN STREET DROPDOWN
================================================================*/
/* ---------------------------------------
   LOAD BLOCKS FROM MAIN STREET (SOURCE)
---------------------------------------- */
function loadFromMainStreetDropdown() {
    const drop = document.getElementById("select-block");
    const selectedValue = drop.value; // preserve current selection

    drop.innerHTML = '<option value="">--Select Block--</option>';

    fetch("/main-blocks")
        .then(r => r.json())
        .then(slots => {
            slots.forEach(slot => {

                // ONLY show non-empty slots
                if (!slot.block) return;

                const opt = document.createElement("option");
                opt.value = slot.block.blockId;
                opt.textContent = slot.block.displayName;
                opt.setAttribute("data-address", slot.address);
                drop.appendChild(opt);
            });

            // Restore previous selection if it still exists
            if (selectedValue) {
                drop.value = selectedValue;
            }
        })
        .catch(err => console.error("Error loading main blocks:", err));
}



/* ---------------------------------------
   POPULATE SECONDARY STREET LIST (SOURCE)
---------------------------------------- */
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
                if (!slot.block) return; // skip empty slots
                const o = document.createElement("option");
                o.value = slot.block.blockId;
                o.textContent = slot.block.displayName;
                o.setAttribute("data-address", slot.address); // slot.address instead of block.address
                blockSelect.appendChild(o);
            });
        })
        .catch(err => console.error(err));
}


/* ---------------------------------------
   POPULATE TERTIARY STREET LIST (SOURCE)
---------------------------------------- */
function loadFromTertiaryStreetDropdown() {
    const drop = document.getElementById("select-from-tertiary-street");
    drop.innerHTML = '<option value="">--Select Tertiary Street--</option>';

    fetch("/tertiary-streets")
        .then(r => r.json())
        .then(data => {
            data.forEach(street => {
                const navId = street.targetNavigationId || street.blockId; // make sure navId exists
                const opt = document.createElement("option");
                opt.value = navId; // this is critical
                opt.textContent = street.displayName || "Unnamed";
                drop.appendChild(opt);
            });
        })
        .catch(err => console.error(err));
}

/* ---------------------------------------
   HANDLE TERTIARY STREET CHANGE
---------------------------------------- */
function onTertiaryStreetChange() {
    const tertiarySelect = document.getElementById("select-from-tertiary-street");
    const blockSelect = document.getElementById("select-block");
    const navId = tertiarySelect.value;

    // Clear previous blocks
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
                o.setAttribute("data-address", slot.address); // critical for setFromAddress
                blockSelect.appendChild(o);
            });
        })
        .catch(err => console.error("Error fetching tertiary blocks:", err));
}



/* ---------------------------------------
   LOAD SECONDARY STREETS (DESTINATION)
---------------------------------------- */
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

/* ---------------------------------------
   LOAD TERTIARY STREETS (DESTINATION)
---------------------------------------- */
function loadTertiaryStreets() {
    const tertDropdown = document.getElementById("select-tertiary-street");
    tertDropdown.innerHTML = '<option value="">--Select Tertiary Street--</option>';

    fetch("/tertiary-streets")
        .then(res => res.json())
        .then(data => {
            if (!Array.isArray(data)) return;

            data.forEach(street => {
                const option = document.createElement("option");
                option.value = street.targetNavigationId;   // correct navigationId
                option.textContent = street.displayName;
                tertDropdown.appendChild(option);
            });
        });
}

/*==============================================================
                    DESTINATION STREET HANDLERS
================================================================*/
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

/* ---------------------------------------
   LOAD AVAILABLE DESTINATION ADDRESSES
---------------------------------------- */
function loadAvailableAddresses() {
    const street = document.getElementById("select-street").value;
    let url = `/available-slots?street=${street}`;

    if (street === "SECONDARY") {
        const val = document.getElementById("select-secondary-street").value;
        if (!val) return;
        url += `&navigationId=${parseInt(val)}`;
    } else if (street === "TERTIARY") {
        const val = document.getElementById("select-tertiary-street").value;
        if (!val) return;
        url += `&navigationId=${parseInt(val)}`;
    }
    // MAIN street: do not add navigationId at all

    fetch(url)
        .then(r => r.json())
        .then(slots => {
            const addressSelect = document.getElementById("select-address");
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



/* ---------------------------------------
   MOVE BLOCK TO STREET (UPDATED)
---------------------------------------- */
async function moveBlockToStreet() {
    const blockSelect = document.getElementById("select-block");
    const streetSelect = document.getElementById("select-street");
    const addressSelect = document.getElementById("select-address");
    const fromStreetInput = document.getElementById("fromStreet");
    const fromAddressInput = document.getElementById("fromAddress");

    // Get navigationId based on street type
    let navigationId = null;
    if (streetSelect.value === "SECONDARY") {
        navigationId = parseInt(document.getElementById("select-secondary-street").value) || null;
        if (!navigationId) {
            alert("Please select a secondary street.");
            return;
        }
    } else if (streetSelect.value === "TERTIARY") {
        navigationId = parseInt(document.getElementById("select-tertiary-street").value) || null;
        if (!navigationId) {
            alert("Please select a tertiary street.");
            return;
        }
    }

    // Validation
    if (!blockSelect.value || !streetSelect.value || !addressSelect.value) {
        alert("Please select block, target street, and address.");
        return;
    }

    const blockName = blockSelect.options[blockSelect.selectedIndex].text;
    const fromStreet = fromStreetInput.value;
    const fromAddress = parseInt(fromAddressInput.value);

    const body = {
        blockId: parseInt(blockSelect.value),
        blockName: blockName,
        fromStreet: fromStreet,
        fromAddress: fromAddress,
        toStreet: streetSelect.value,
        toAddress: parseInt(addressSelect.value),
        navigationId: navigationId
    };

    try {
        const res = await fetch("/move-block-cross-street", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });

        const msg = await res.text();
        if (!res.ok) {
            alert(msg);
            return;
        }

        alert(msg);

        // ---------------- UPDATE UI BASED ON STREET ----------------
        if (streetSelect.value === "SECONDARY") {
            showSecondaryStreetGrid(navigationId);
            loadAvailableAddresses();
            loadSecondaryStreetBlocksForFromDropdown(navigationId);
        } else if (streetSelect.value === "TERTIARY") {
            showTertiaryStreetGrid(navigationId);
            loadAvailableAddresses();
            loadTertiaryStreetBlocksForFromDropdown(navigationId);
        } else if (streetSelect.value === "MAIN") {
            // FIX: Refresh MAIN street grid and dropdown
            showMainStreetGrid();
            loadFromMainStreetDropdown();
            loadAvailableAddresses();
        }
        // -----------------------------------------------------------

        // Reset selections
        blockSelect.value = "";
        addressSelect.value = "";
        fromStreetInput.value = "";
        fromAddressInput.value = "";

    } catch (err) {
        alert("Network error: " + err.message);
    }
}


/* ---------------------------------------
   HANDLE SECONDARY STREET DESTINATION CHANGE
---------------------------------------- */
function onSecondaryStreetDestinationChange(navId) {
    console.log("Secondary street selected, navId:", navId);

    // Show the grid
    showSecondaryStreetGrid(navId);

    // Load available addresses
    loadAvailableAddresses();
}

/* ---------------------------------------
   SHOW SECONDARY STREET GRID
---------------------------------------- */
function showSecondaryStreetGrid(navId) {
    const gridContainer = document.getElementById("secondary-street-grid");
    if (!navId) {
        gridContainer.innerHTML = "";
        return;
    }

    fetch(`/secondary-blocks?navigationId=${navId}`)
        .then(res => res.json())
        .then(slots => {
            if (!slots.length) {
                gridContainer.innerHTML = "<p>No blocks found.</p>";
                return;
            }

            // Find the last occupied slot index
            const lastOccupiedIndex = slots.reduce((last, slot, idx) => {
                return slot.block ? idx : last;
            }, -1);

            let html = '<div class="street-grid">';
            slots.forEach((slot, idx) => {
                const address = slot.address || `label-${slot.block?.blockId}`;
                const isOccupied = slot.block != null;

                // Only render empty slots up to 1 after the last occupied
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

                html += `</div>`; // end slot
            });
            html += '</div>'; // end street-grid

            gridContainer.innerHTML = html;
        })
        .catch(err => console.error(err));
}
function loadSecondaryStreetBlocksForFromDropdown(navigationId) {
    const blockSelect = document.getElementById("select-block");
    blockSelect.innerHTML = '<option value="">--Select Block--</option>';

    fetch(`/secondary-blocks?navigationId=${navigationId}`)
        .then(res => res.json())
        .then(slots => {
            slots.forEach(slot => {
                if (!slot.block) return; // skip empty slots

                const o = document.createElement("option");
                o.value = slot.block.blockId;
                o.textContent = slot.block.displayName;
                o.setAttribute("data-address", slot.address);
                blockSelect.appendChild(o);
            });
        })
        .catch(err => console.error(err));
}

/* ---------------------------------------
   SECONDARY STREET DRAG & DROP HANDLERS
---------------------------------------- */
let draggedBlockId = null;

function startSecondaryDrag(event) {
    const blockCard = event.target.closest('.block-card');
    if (!blockCard) return;
    draggedBlockId = blockCard.dataset.blockid;
    event.dataTransfer.setData("text/plain", draggedBlockId);
    event.dataTransfer.effectAllowed = "move";
}

function allowSecondaryDrop(event) {
    event.preventDefault();
}

function dropSecondary(event) {
    event.preventDefault();
    if (!draggedBlockId) return;

    const slot = event.currentTarget.closest('.slot');
    if (!slot) return;

    const targetAddress = parseInt(slot.dataset.address);
    const navId = parseInt(document.getElementById("select-secondary-street").value);

    // Find the dragged block's display name and original address
    const draggedBlockCard = document.querySelector(`.block-card[data-blockid="${draggedBlockId}"]`);
    const fromAddress = parseInt(draggedBlockCard.closest('.slot').dataset.address);
    const blockName = draggedBlockCard.querySelector('.block-title').textContent;

    fetch("/move-secondary-block", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            from: fromAddress,
            to: targetAddress,
            navigationId: navId,
            blockName: blockName
        })
    })
        .then(res => res.text())
        .then(msg => {
            alert(msg);

            showSecondaryStreetGrid(navId);
            loadAvailableAddresses();
            loadSecondaryStreetBlocksForFromDropdown(navId);  // <-- ADD THIS

        })
        .catch(err => console.error(err))
        .finally(() => {
            draggedBlockId = null;
        });
}

/* ---------------------------------------------------------
   HANDLE TERTIARY STREET DESTINATION CHANGE
--------------------------------------------------------- */
function onTertiaryStreetDestinationChange(navId) {
    console.log("Tertiary street selected, navId:", navId);

    showTertiaryStreetGrid(navId);
    loadAvailableAddresses();
}

/* ---------------------------------------------------------
   SHOW TERTIARY STREET GRID
--------------------------------------------------------- */
function showTertiaryStreetGrid(navId) {
    const gridContainer = document.getElementById("tertiary-street-grid");
    if (!navId) {
        gridContainer.innerHTML = "";
        return;
    }

    fetch(`/tertiary-blocks?navigationId=${navId}`)
        .then(res => res.json())
        .then(slots => {
            if (!slots.length) {
                gridContainer.innerHTML = "<p>No blocks found.</p>";
                return;
            }

            // Same logic as secondary: show only up to last occupied slot
            const lastOccupiedIndex = slots.reduce((last, slot, idx) => {
                return slot.block ? idx : last;
            }, -1);

            let html = '<div class="street-grid">';

            slots.forEach((slot, idx) => {
                const address = slot.address;
                const isOccupied = slot.block != null;

                // Skip empty slots beyond (last + 1)
                if (!isOccupied && idx > lastOccupiedIndex + 1) return;

                const extraClass = isOccupied ? ' occupied' : ' empty';
                const displayName = isOccupied ? slot.block.displayName : 'Empty';

                html += `<div class="slot${extraClass}" data-address="${address}">`;
                html += `<div class="slot-index">${address}</div>`;

                if (isOccupied) {
                    html += `
                        <div class="block-card"
                             data-blockid="${slot.block.blockId}"
                             draggable="true"
                             ondragstart="startTertiaryDrag(event)">
                             <div class="block-title">${displayName}</div>
                        </div>`;
                } else {
                    html += `
                        <div class="empty-slot"
                             ondragover="allowTertiaryDrop(event)"
                             ondrop="dropTertiary(event)">
                             <div class="empty-indicator-wrapper">
                                <svg class="empty-indicator" width="40" height="40" viewBox="0 0 40 40">
                                    <circle cx="20" cy="20" r="9" stroke="#1976d2" stroke-width="2" fill="transparent"/>
                                    <path d="M14 20 L20 14 L26 20" stroke="#1976d2" stroke-width="2" fill="none"/>
                                </svg>
                                <div class="drop-label">DROP HERE</div>
                             </div>
                        </div>`;
                }

                html += `</div>`; // slot end
            });

            html += '</div>'; // grid end
            gridContainer.innerHTML = html;
        })
        .catch(err => console.error(err));
}

/* ---------------------------------------------------------
   LOAD TERTIARY STREET BLOCKS FOR FROM-DROPDOWN
--------------------------------------------------------- */
function loadTertiaryStreetBlocksForFromDropdown(navigationId) {
    const blockSelect = document.getElementById("select-block");
    blockSelect.innerHTML = '<option value="">--Select Block--</option>';

    fetch(`/tertiary-blocks?navigationId=${navigationId}`)
        .then(res => res.json())
        .then(slots => {
            slots.forEach(slot => {
                if (!slot.block) return; // skip empty slots

                const o = document.createElement("option");
                o.value = slot.block.blockId;          // like secondary
                o.textContent = slot.block.displayName; // like secondary
                o.setAttribute("data-address", slot.address);
                blockSelect.appendChild(o);
            });
        })
        .catch(err => console.error(err));
}


/* ---------------------------------------------------------
   TERTIARY DRAG & DROP HANDLERS
--------------------------------------------------------- */
let draggedTertiaryBlockId = null;

function startTertiaryDrag(event) {
    const blockCard = event.target.closest('.block-card');
    if (!blockCard) return;

    draggedTertiaryBlockId = blockCard.dataset.blockid;
    event.dataTransfer.setData("text/plain", draggedTertiaryBlockId);
    event.dataTransfer.effectAllowed = "move";
}

function allowTertiaryDrop(event) {
    event.preventDefault();
}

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
        body: JSON.stringify({
            from: fromAddress,
            to: targetAddress,
            navigationId: navId,
            blockName: blockName
        })
    })
        .then(res => res.text())
        .then(msg => {
            alert(msg);

            // Refresh tertiary grid and dropdowns
            showTertiaryStreetGrid(navId);
            loadAvailableAddresses();
            loadTertiaryStreetBlocksForFromDropdown(navId);
        })
        .catch(err => console.error(err))
        .finally(() => {
            draggedTertiaryBlockId = null;
        });
}
/*==============================================================
                    MAIN STREET
================================================================ */
// Populate Main Street block dropdown
function populateMainStreetBlocks() {
    const blockSelect = document.getElementById("select-block");
    blockSelect.innerHTML = '<option value="">--Select Block--</option>';

    (window.mainBlocks || []).forEach(slot => {
        const option = document.createElement("option");

        // Use slot.block if it exists, otherwise fallback to address
        const blockId = slot.block ? slot.block.blockId : slot.address;
        const displayName = slot.block ? slot.block.displayName : `Empty-${String(slot.address).padStart(2, '0')}`;

        option.value = blockId;
        option.textContent = displayName;
        option.setAttribute("data-address", slot.address);
        blockSelect.appendChild(option);
    });

    document.getElementById("fromStreet").value = "MAIN";
}

// Render Main Street grid
function showMainStreetGrid() {
    const container = document.getElementById("main-street-grid");
    container.innerHTML = "";

    fetch("/main-blocks")
        .then(res => res.json())
        .then(slots => {
            if (!slots.length) {
                container.innerHTML = "<p>No blocks found.</p>";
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

                gridHtml += '</div>'; // end slot
            });

            gridHtml += '</div>'; // end street-grid
            container.innerHTML = gridHtml;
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

function allowMainDrop(event) {
    event.preventDefault();
}

function dropMain(event) {
    event.preventDefault();
    if (!draggedMainBlockId) return;

    const slot = event.currentTarget.closest('.slot');
    if (!slot) return;

    const targetAddress = parseInt(slot.dataset.address);

    // Get dragged block info
    const draggedBlockCard = document.querySelector(`.block-card[data-blockid="${draggedMainBlockId}"]`);
    const fromAddress = parseInt(draggedBlockCard.closest('.slot').dataset.address);
    const blockName = draggedBlockCard.querySelector('.block-title').textContent;

    fetch("/move-main-block", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            from: fromAddress,
            to: targetAddress,
            blockName: blockName
        })
    })
        .then(res => res.text())
        .then(msg => {
            alert(msg);

            // Fetch updated main blocks and redraw grid
            fetch("/main-blocks")
                .then(res => res.json())
                .then(slots => {
                    // Update global mainBlocks
                    window.mainBlocks = slots;

                    // Redraw grid
                    const container = document.getElementById("main-street-grid");
                    container.innerHTML = "";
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
                        gridHtml += `</div>`;
                    });
                    gridHtml += '</div>';
                    container.innerHTML = gridHtml;

                    // Update dropdown and addresses
                    loadFromMainStreetDropdown();
                    loadAvailableAddresses();
                });
        })
        .catch(err => console.error(err))
        .finally(() => draggedMainBlockId = null);
}

