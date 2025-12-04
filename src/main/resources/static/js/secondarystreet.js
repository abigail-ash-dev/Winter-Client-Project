let draggedSlot = null;
let draggedAddress = null;

/* ----------------------- DRAG ------------------------ */
function startSecondaryDrag(event) {
    const slot = event.target.closest('.slot');
    if (!slot) return;

    draggedSlot = slot;
    draggedAddress = parseInt(slot.getAttribute('data-address'));

    slot.classList.add('dragging');

    event.dataTransfer.setData("text/plain", draggedAddress);
    event.dataTransfer.effectAllowed = "move";
}

function allowSecondaryDrop(event) {
    event.preventDefault();
    const slot = event.target.closest('.slot');
    if (!slot || !slot.classList.contains('empty')) return;

    const disabled = slot.querySelector('.empty-indicator.disabled');
    if (!disabled) slot.classList.add('drop-target');
}

/* ----------------------- DROP ------------------------ */
async function dropSecondary(event) {
    event.preventDefault();
    const slot = event.target.closest('.slot');
    if (!slot) return;

    const targetAddress = parseInt(slot.getAttribute('data-address'));
    const disabled = slot.querySelector('.empty-indicator.disabled');

    if (disabled) {
        alert("This address is not available.");
        cleanup();
        return;
    }

    let blockName = draggedSlot.querySelector('.block-title').innerText;

    // 🔥 IMPORTANT: GET navigationId
    const navigationId = parseInt(
        document.querySelector("main").dataset.navigationid
    );

    const body = {
        from: draggedAddress,
        to: targetAddress,
        blockName: blockName,
        navigationId: navigationId     // 🔥 SEND IT
    };

    try {
        const res = await fetch("/move-secondary-block", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });

        const text = await res.text();

        if (!res.ok) alert(text);
        else {
            addNotification(text);
            location.reload();
        }
    } catch (e) {
        alert("Network error: " + e.message);
    }

    cleanup();
}


/* ---------------- CLEANUP ---------------- */
function cleanup() {
    if (draggedSlot) draggedSlot.classList.remove("dragging");
    draggedSlot = null;
    draggedAddress = null;

    document.querySelectorAll(".drop-target")
        .forEach(el => el.classList.remove("drop-target"));
}

/* ---------------- DROPDOWN MOVE ---------------- */
async function moveSecondaryBlock() {
    const selectBlock = document.getElementById("select-block");
    const selectAddress = document.getElementById("select-address");

    if (!selectBlock.value || !selectAddress.value) {
        addNotification("Select block and destination");
        return;
    }

    const blockName = selectBlock.options[selectBlock.selectedIndex].text;

    // Get navigationId from the page (assuming it's stored in a hidden element or data attribute)
    const navigationId = parseInt(document.querySelector('main').getAttribute('data-navigationid'));

    const body = {
        from: parseInt(selectBlock.value),
        to: parseInt(selectAddress.value),
        blockName: blockName,
        navigationId: navigationId
    };

    try {
        const res = await fetch("/move-secondary-block", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });

        const msg = await res.text();

        if (!res.ok) alert(msg);
        else {
            addNotification(msg);
            location.reload();
        }
    } catch (e) {
        alert("Network error: " + e.message);
    }
}

