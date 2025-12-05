function setFromAddress() {
    const blockSelect = document.getElementById("select-block");
    const fromAddressInput = document.getElementById("fromAddress");

    // Assuming blockId corresponds to main/secondary/tertiary address
    // Here we just set it to 1 for testing or fetch dynamically
    if (blockSelect.value) {
        fromAddressInput.value = "1"; // Replace with actual address if available
    } else {
        fromAddressInput.value = "";
    }
}

function loadSecondaryStreets() {
    const secondaryDropdown = document.getElementById("select-secondary-street");

    // Clear current options
    secondaryDropdown.innerHTML = '<option value="">--Select Secondary Street--</option>';

    // Fetch from backend
    fetch("/secondary-streets")
        .then(res => res.json())
        .then(data => {
            if (!Array.isArray(data)) return;

            data.forEach(street => {
                const option = document.createElement("option");
                option.value = street.blockId;      // use blockId as navigationId
                option.textContent = street.displayName;
                secondaryDropdown.appendChild(option);
            });
        });
}

function onStreetTypeChange() {
    const street = document.getElementById("select-street").value;
    const secondaryDropdown = document.getElementById("select-secondary-street");

    if (street === "SECONDARY") {
        secondaryDropdown.style.display = "inline";
        loadSecondaryStreets(); // populate dropdown when SECONDARY selected
    } else {
        secondaryDropdown.style.display = "none";
        loadAvailableAddresses(); // for main/tertiary if needed
    }
}


function loadAvailableAddresses() {
    const street = document.getElementById("select-street").value;
    let navigationId = "";

    if (street === "MAIN") {
        navigationId = ""; // main street does not need navigationId
    } else if (street === "SECONDARY") {
        navigationId = document.getElementById("select-secondary-street").value;
        if (!navigationId) return; // do nothing until a secondary street is selected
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




async function moveBlockToStreet() {
    const blockSelect = document.getElementById("select-block");
    const streetSelect = document.getElementById("select-street");
    const addressSelect = document.getElementById("select-address");
    const navigationIdInput = document.getElementById("select-secondary-street"); // use secondary street dropdown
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

