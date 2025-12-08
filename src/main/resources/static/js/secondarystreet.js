(function() {
    let draggedSlot = null;
    let draggedAddress = null;
    let draggedBlockId = null;

    /* ----------------------- DRAG ------------------------ */
    function startSecondaryDrag(event) {
        const slot = event.target.closest('.slot');
        if (!slot || !slot.querySelector('.block-card')) return;

        draggedSlot = slot;
        draggedAddress = parseInt(slot.getAttribute('data-address'));
        draggedBlockId = slot.querySelector('.block-card').dataset.blockid;

        slot.classList.add('dragging');
        event.dataTransfer.setData("text/plain", draggedBlockId);
        event.dataTransfer.effectAllowed = "move";
    }

    function allowSecondaryDrop(event) {
        event.preventDefault();
        const slot = event.target.closest('.slot');
        if (!slot || !slot.classList.contains('empty')) return;
        slot.classList.add('drop-target');
    }

    /* ----------------------- DROP ------------------------ */
    async function dropSecondary(event) {
        event.preventDefault();
        if (!draggedSlot || !draggedBlockId) return;

        const slot = event.target.closest('.slot');
        if (!slot) return;

        const targetAddress = parseInt(slot.getAttribute('data-address'));
        const navigationId = parseInt(document.querySelector('main').dataset.navigationid);

        const body = {
            from: draggedAddress,
            to: targetAddress,
            blockId: parseInt(draggedBlockId),
            navigationId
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
                alert(msg);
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
        draggedBlockId = null;

        document.querySelectorAll(".drop-target").forEach(el => el.classList.remove("drop-target"));
    }

    // Expose globally
    window.startSecondaryDrag = startSecondaryDrag;
    window.allowSecondaryDrop = allowSecondaryDrop;
    window.dropSecondary = dropSecondary;
})();
