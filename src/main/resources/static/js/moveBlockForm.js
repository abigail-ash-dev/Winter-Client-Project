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

async function loadAvailableAddresses() {
    const streetSelect = document.getElementById('select-street');
    const addressSelect = document.getElementById('select-address');
    const navigationIdInput = document.getElementById('navigationId');

    const street = streetSelect.value;
    if (!street) return;

    const navigationId = navigationIdInput ? navigationIdInput.value : null;
    let url = `/available-slots?street=${street}`;
    if (navigationId) url += `&navigationId=${navigationId}`; // Only send if exists

    try {
        const res = await fetch(url);
        const slots = await res.json();

        addressSelect.innerHTML = '<option value="">--Select Address--</option>';

        slots.forEach(slot => {
            const opt = document.createElement('option');
            opt.value = slot.address;
            opt.text = slot.address;
            addressSelect.add(opt);
        });
    } catch (err) {
        alert("Failed to load available slots: " + err.message);
    }
}


async function moveBlockToStreet() {
    const blockSelect = document.getElementById("select-block");
    const streetSelect = document.getElementById("select-street");
    const addressSelect = document.getElementById("select-address");
    const navigationIdInput = document.getElementById("navigationId");
    const fromStreetInput = document.getElementById("fromStreet");
    const fromAddressInput = document.getElementById("fromAddress");

    if (!blockSelect.value || !streetSelect.value || !addressSelect.value) {
        alert("Please select block, target street, and address.");
        return;
    }

    const blockName = blockSelect.options[blockSelect.selectedIndex].text;
    const body = {
        blockId: parseInt(blockSelect.value),
        fromStreet: fromStreetInput.value,
        fromAddress: parseInt(fromAddressInput.value),
        toStreet: streetSelect.value,
        toAddress: parseInt(addressSelect.value),
        navigationId: navigationIdInput.value ? parseInt(navigationIdInput.value) : null,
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
