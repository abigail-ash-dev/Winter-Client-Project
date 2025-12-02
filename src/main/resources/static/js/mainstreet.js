// mainstreet.js
let draggedAddress = null;
let draggedSlotEl = null;

function startDrag(event) {
    // find closest slot element
    const slot = event.target.closest('.slot');
    if (!slot) return;
    draggedSlotEl = slot;
    draggedAddress = parseInt(slot.getAttribute('data-address'), 10);

    // visual
    slot.classList.add('dragging');

    // set transfer (some browsers need this)
    if (event.dataTransfer) {
        event.dataTransfer.setData('text/plain', draggedAddress);
        event.dataTransfer.effectAllowed = 'move';
    }
}

function allowDrop(event) {
    event.preventDefault();
    // optionally highlight valid targets on dragover
    const slot = event.target.closest('.slot');
    if (!slot) return;

    // highlight if empty + has valid indicator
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

    // remove highlight
    document.querySelectorAll('.slot.drop-target').forEach(el => el.classList.remove('drop-target'));

    const targetAddress = parseInt(slot.getAttribute('data-address'), 10);

    if (!slot.classList.contains('empty')) {
        alert('Target is not empty.');
        cleanupDrag();
        return;
    }

    // check if target shows validMove (i.e. not disabled)
    const disabledSvg = slot.querySelector('.empty-indicator.disabled');
    if (disabledSvg) {
        alert('This address is not available for moving.');
        cleanupDrag();
        return;
    }

    // confirm and send to backend
    const body = { from: draggedAddress, to: targetAddress };

    fetch('/move-block', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    }).then(async res => {
        if (res.ok) {
            // reload to reflect new positions; could do fancy DOM move instead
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

// remove drop-target highlights when leaving
document.addEventListener('dragleave', function(ev) {
    const slot = ev.target.closest('.slot');
    if (slot) slot.classList.remove('drop-target');
});

// cleanup on mouseup (in case)
document.addEventListener('mouseup', cleanupDrag);
