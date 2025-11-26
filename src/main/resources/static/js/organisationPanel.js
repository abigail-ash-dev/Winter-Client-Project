document.addEventListener("DOMContentLoaded", () => {

    document.querySelectorAll(".organisation-block").forEach(block => {
        block.addEventListener("click", () => {
            const id = block.getAttribute("data-id");
            console.log("Clicked organisation ID:", id); // THIS WILL SHOW IN BROWSER CONSOLE
            loadOrganisationPanel(id);
        });
    });

    document.getElementById("close-panel")?.addEventListener("click", () => {
        document.getElementById("info-panel").classList.add("hidden");
    });
});

function loadOrganisationPanel(blockId) {
    fetch(`/organisation/${blockId}`)
        .then(response => response.json())
        .then(data => {
            console.log("Data loaded:", data); // THIS SHOWS FETCHED DATA
            document.getElementById("panel-title").innerText = data.title || "No Title";
            document.getElementById("panel-description").innerText = data.description || "";
            document.getElementById("panel-infoText").innerText = data.infoText || "";

            const promoDiv = document.getElementById("panel-promos");
            promoDiv.innerHTML = "";
            (data.promos || []).forEach(p => {
                promoDiv.innerHTML += `<div class="promo">${p.text}</div>`;
            });

            const linksDiv = document.getElementById("panel-links");
            linksDiv.innerHTML = "";
            (data.links || []).forEach(l => {
                linksDiv.innerHTML += `<strong>${l.linkType}:</strong> ${l.description}<br>`;
            });

            document.getElementById("info-panel").classList.remove("hidden");
        })
        .catch(err => console.error("Error loading panel:", err));
}
