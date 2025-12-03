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

function drop(event) {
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

    const body = { from: draggedAddress, to: targetAddress };

    fetch('/move-block', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    }).then(async res => {
        if (res.ok) {
            location.reload();
        } else {
            const text = await res.text();
            alert('Move failed: ' + text);
            cleanupDrag();
        }
    }).catch(err => {
        console.error('Move request error', err);
        alert('Move failed (network).');
        cleanupDrag();
    });
}

function cleanupDrag() {
    if (draggedSlotEl) draggedSlotEl.classList.remove('dragging');
    draggedSlotEl = null;
    draggedAddress = null;
}

document.addEventListener('dragleave', function(ev) {
    const slot = ev.target.closest('.slot');
    if (slot) slot.classList.remove('drop-target');
});

document.addEventListener('mouseup', cleanupDrag);

/* ------------------- DROPDOWN FORM MOVE ------------------- */
function moveBlock() {
    const blockSelect = document.getElementById("select-block");
    const addressSelect = document.getElementById("select-address");

    const blockId = blockSelect.value;
    const targetAddress = addressSelect.value;

    if (!blockId || !targetAddress) {
        alert("Please select both a block and a destination address.");
        return;
    }

    fetch('/move-block', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            from: parseInt(blockId),
            to: parseInt(targetAddress)
        })
    })
        .then(async res => {
            if (!res.ok) {
                const text = await res.text();
                throw new Error(text || "Move failed");
            }
            location.reload(); // refresh map to reflect changes
        })
        .catch(err => {
            alert("Error: " + err.message);
        });
}
