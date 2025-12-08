/* ---------------------------------------
   SET FROM ADDRESS
---------------------------------------- */
function setFromAddress() {
    const blockSelect = document.getElementById("select-block");
    const fromAddressInput = document.getElementById("fromAddress");
    const fromStreetInput = document.getElementById("fromStreet");

    const selectedBlock = blockSelect.options[blockSelect.selectedIndex];
    const addr = selectedBlock.getAttribute("data-address");
    const navId = selectedBlock.getAttribute("data-navigation-id"); // <-- get nav id

    fromAddressInput.value = addr ? addr : "";
    fromStreetInput.value = document.getElementById("select-from-street").value;
}



/* ---------------------------------------
   HANDLE FROM-STREET CHANGE
---------------------------------------- */
function onFromStreetChange() {
    const fromStreet = document.getElementById("select-from-street").value;

    const secDropdown = document.getElementById("select-from-secondary-street");
    const tertDropdown = document.getElementById("select-from-tertiary-street");
    const blockSelect = document.getElementById("select-block");

    // Reset dropdowns and block selection
    blockSelect.innerHTML = '<option value="">--Select Block--</option>';
    document.getElementById("fromStreet").value = "";
    document.getElementById("fromAddress").value = "";
    secDropdown.style.display = "none";
    tertDropdown.style.display = "none";

    if (fromStreet === "MAIN") {
        loadBlocksFromMain();
    } else if (fromStreet === "SECONDARY") {
        secDropdown.style.display = "inline";
        loadFromSecondaryStreetDropdown();
    } else if (fromStreet === "TERTIARY") {
        tertDropdown.style.display = "inline";
        loadFromTertiaryStreetDropdown();
    }
}

/* ---------------------------------------
   LOAD BLOCKS FOR MAIN STREET
---------------------------------------- */
function loadBlocksFromMain() {
    const blockSelect = document.getElementById("select-block");

    (window.mainBlocks || []).forEach(b => {
        const o = document.createElement("option");
        o.value = b.blockId;
        o.textContent = b.displayName;
        o.setAttribute("data-address", b.address);
        blockSelect.appendChild(o);
    });

    document.getElementById("fromStreet").value = "MAIN";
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
        .then(blocks => {
            blocks.forEach(b => {
                const o = document.createElement("option");
                o.value = b.blockId;
                o.textContent = b.displayName;
                o.setAttribute("data-address", b.address);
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
                const opt = document.createElement("option");
                // Use targetNavigationId instead of blockId
                opt.value = street.targetNavigationId;  // <- correct navigationId
                opt.textContent = street.displayName;
                drop.appendChild(opt);
            });
        })
        .catch(err => console.error(err));
}

/* ---------------------------------------
   HANDLE TERTIARY STREET CHANGE
---------------------------------------- */
function onTertiaryStreetChange() {
    const tertDropdown = document.getElementById("select-from-tertiary-street");
    const selectedNavId = tertDropdown.value;  // now correctly holds navigationId
    const blockSelect = document.getElementById("select-block");


    blockSelect.innerHTML = '<option value="">--Select Block--</option>';
    document.getElementById("fromAddress").value = "";

    if (!selectedNavId) return;

    fetch(`/tertiary-blocks?navigationId=${selectedNavId}`)
        .then(res => res.json())
        .then(blocks => {
            blocks.forEach(b => {
                const o = document.createElement("option");
                o.value = b.blockId;
                o.textContent = b.displayName || b.name;
                o.setAttribute("data-address", b.address);
                blockSelect.appendChild(o);
            });
        })
        .catch(err => console.error(err));

    document.getElementById("fromStreet").value = "TERTIARY";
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

/* ---------------------------------------
   DESTINATION STREET CHANGE
---------------------------------------- */
function onStreetTypeChange() {
    const street = document.getElementById("select-street").value;
    const secondaryDropdown = document.getElementById("select-secondary-street");
    const tertiaryDropdown = document.getElementById("select-tertiary-street");

    // Reset both dropdowns
    secondaryDropdown.style.display = "none";
    tertiaryDropdown.style.display = "none";

    if (street === "SECONDARY") {
        secondaryDropdown.style.display = "inline";
        loadSecondaryStreets();
    }
    else if (street === "TERTIARY") {
        tertiaryDropdown.style.display = "inline";
        loadTertiaryStreets();
    }

    loadAvailableAddresses();
}

/* ---------------------------------------
   LOAD AVAILABLE DESTINATION ADDRESSES
---------------------------------------- */
function loadAvailableAddresses() {
    const street = document.getElementById("select-street").value;
    let navigationId = "";

    if (street === "MAIN") {
        navigationId = "";
    }
    else if (street === "SECONDARY") {
        navigationId = document.getElementById("select-secondary-street").value;
        if (!navigationId) return;
    }
    else if (street === "TERTIARY") {
        navigationId = document.getElementById("select-tertiary-street").value;
        if (!navigationId) return;
    }

    fetch(`/available-slots?street=${street}&navigationId=${navigationId}`)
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
        });
}

/* ---------------------------------------
   MOVE BLOCK
---------------------------------------- */
async function moveBlockToStreet() {
    const blockSelect = document.getElementById("select-block");
    const streetSelect = document.getElementById("select-street");
    const addressSelect = document.getElementById("select-address");
    const navigationIdInput = document.getElementById("select-secondary-street");

    const fromStreetInput = document.getElementById("fromStreet");
    const fromAddressInput = document.getElementById("fromAddress");

    if (!blockSelect.value || !streetSelect.value || !addressSelect.value) {
        alert("Please select block, target street, and address.");
        return;
    }

    let navigationId = null;
    if (streetSelect.value === "SECONDARY") {
        navigationId = navigationIdInput.value ? parseInt(navigationIdInput.value) : null;
        if (!navigationId) {
            alert("Please select a secondary street.");
            return;
        }
    }

    const blockName = blockSelect.options[blockSelect.selectedIndex].text;

    const body = {
        blockId: parseInt(blockSelect.value),
        fromStreet: fromStreetInput.value,
        fromAddress: parseInt(fromAddressInput.value),
        toStreet: streetSelect.value,
        toAddress: parseInt(addressSelect.value),
        navigationId: navigationId,
        blockName: blockName
    };

    try {
        const res = await fetch("/move-block-cross-street", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });

        const msg = await res.text();
        if (!res.ok) alert(msg);
        else {
            alert(msg);
            location.reload();
        }
    } catch (err) {
        alert("Network error: " + err.message);
    }
}
