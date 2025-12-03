// mainstreet.js

let draggedAddress = null;
let draggedSlotEl = null;

/* ------------------- DRAG AND DROP ------------------- */
function startDrag(event) {
    const slot = event.target.closest('.slot');
    if (!slot) return;
    draggedSlotEl = slot;
    draggedAddress = parseInt(slot.getAttribute('data-address'), 10);
    slot.classList.add('dragging');

    if (event.dataTransfer) {
        event.dataTransfer.setData('text/plain', draggedAddress);
        event.dataTransfer.effectAllowed = 'move';
    }
}

function allowDrop(event) {
    event.preventDefault();
    const slot = event.target.closest('.slot');
    if (!slot) return;

    if (slot.classList.contains('empty')) {
        const validSvg = slot.querySelector('.empty-indicator');
        if (validSvg && !validSvg.classList.contains('disabled')) {
            slot.classList.add('drop-target');
        }
    }
}

async function drop(event) {
    event.preventDefault();
    const slot = event.target.closest('.slot');
    if (!slot) return;

    document.querySelectorAll('.slot.drop-target').forEach(el => el.classList.remove('drop-target'));

    const targetAddress = parseInt(slot.getAttribute('data-address'), 10);

    if (!slot.classList.contains('empty')) {
        alert('Target is not empty.');
        cleanupDrag();
        return;
    }

    const disabledSvg = slot.querySelector('.empty-indicator.disabled');
    if (disabledSvg) {
        alert('This address is not available for moving.');
        cleanupDrag();
        return;
    }

    // GET BLOCK NAME from dragged element
    let draggedBlockEl = draggedSlotEl.querySelector('.block-card');
    let blockName = draggedBlockEl ? draggedBlockEl.querySelector('.block-title').innerText : "Unknown Block";

    const body = {
        from: draggedAddress,
        to: targetAddress,
        blockName: blockName // <-- send block name
    };

    try {
        const response = await fetch('/move-block', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });

        const message = await response.text();

        if (!response.ok) {
            alert("Move failed: " + message);
        } else {
            addNotification(message); // ✅ now shows block name
            location.reload();
        }
    } catch (err) {
        alert("Move failed (network): " + err.message);
    } finally {
        cleanupDrag();
    }
}


function cleanupDrag() {
    if (draggedSlotEl) draggedSlotEl.classList.remove('dragging');
    draggedSlotEl = null;
    draggedAddress = null;
}

document.addEventListener('dragleave', function (ev) {
    const slot = ev.target.closest('.slot');
    if (slot) slot.classList.remove('drop-target');
});

document.addEventListener('mouseup', cleanupDrag);

/* ------------------- DROPDOWN FORM MOVE ------------------- */
async function moveBlock() {
    const blockSelect = document.getElementById("select-block");
    const addressSelect = document.getElementById("select-address");

    const blockId = blockSelect.value;
    const targetAddress = addressSelect.value;

    // Get the block display name from the selected option
    const blockName = blockSelect.options[blockSelect.selectedIndex].text;

    if (!blockId || !targetAddress) {
        addNotification("Please select both a block and a destination address.");
        return;
    }

    try {
        const response = await fetch('/move-block', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                from: parseInt(blockId),
                to: parseInt(targetAddress),
                blockName: blockName // <-- send name
            })
        });

        const message = await response.text();

        if (!response.ok) {
            alert("Move failed: " + message);
        } else {
            addNotification(message);
            location.reload();
        }
    } catch (error) {
        alert("Error: " + error.message);
    }
}

/* ------------------- DISPLAY NOTIFICATION BOX ------------------- */
function showNotification(message) {
    const container = document.querySelector("#notification-container .notification-list");
    if (!container) return;

    const li = document.createElement("li");
    li.className = "notification-box";
    li.innerText = message;

    // Initial state for animation
    li.style.opacity = 0;
    li.style.transform = "translateY(-10px)";

    container.insertBefore(li, container.firstChild);


    // Animate in
    requestAnimationFrame(() => {
        li.style.transition = "opacity 0.4s ease, transform 0.4s ease";
        li.style.opacity = 1;
        li.style.transform = "translateY(0)";
    });

    // Auto-hide after 5 seconds
    /**
    setTimeout(() => {
        li.classList.add("hide");
        setTimeout(() => li.remove(), 300);
    }, 5000);*/
}



/* ------------------- ADD NOTIFICATION (persist in sessionStorage) ------------------- */
function addNotification(message) {
    let notifications = JSON.parse(sessionStorage.getItem('notifications') || '[]');
    notifications.push(message);
    sessionStorage.setItem('notifications', JSON.stringify(notifications));
    showNotification(message); // immediately display new message
}

/* ------------------- SHOW ALL NOTIFICATIONS ON PAGE LOAD ------------------- */
document.addEventListener('DOMContentLoaded', () => {
    const container = document.getElementById("notification-container");
    if (!container) return;

    const notifications = JSON.parse(sessionStorage.getItem('notifications') || '[]');
    notifications.forEach(msg => showNotification(msg));
});
