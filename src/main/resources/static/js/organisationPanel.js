/**
 * Detects when the user clicks an organisation block on the map.
 * Fetches the organisation panel data from:/organisation/{blockId}
 * Fills the info panel with title, description, promos, links, etc.
 * Shows the info panel.
 * Allows the panel to be closed.
 * */

//wait for page to load fully
document.addEventListener("DOMContentLoaded", () => {

    //Add click listeners to all organisation blocks
    document.querySelectorAll(".organisation-block").forEach(block => {
        block.addEventListener("click", () => {
            const id = block.getAttribute("data-id");
            console.log("Clicked organisation ID:", id); // THIS WILL SHOW IN BROWSER CONSOLE
            loadOrganisationPanel(id);
        });
    });

    //Hide info panel when X/close button is clicked
    document.getElementById("close-panel")?.addEventListener("click", () => {
        document.getElementById("info-panel").classList.add("hidden");
    });
});

/**Fetch and show information panel. In case of a null link or promo block, the entire block (title + info) is hidden*/
function loadOrganisationPanel(blockId) {
    fetch(`/organisation/${blockId}`)
        .then(response => response.json())
        .then(data => {
            // Fill user interface with loaded data
            console.log("Data loaded:", data);
            document.getElementById("panel-title").innerText = data.title || "No Title";
            document.getElementById("panel-description").innerText = data.description || "";
            document.getElementById("panel-infoText").innerText = data.infoText || "";

            // Filter promos with actual content
            const realPromos = (data.promos || []).filter(p => p.text && p.text.trim() !== "");
            const promoDiv = document.getElementById("panel-promos");
            promoDiv.innerHTML = "";
            realPromos.forEach(p => {
                promoDiv.innerHTML += `<div class="promo">${p.text}</div>`;
            });

            // Filter links with valid URL
            const realLinks = (data.links || []).filter(l => l.description && l.description.trim() !== "");
            const linksDiv = document.getElementById("panel-links");
            linksDiv.innerHTML = "";
            realLinks.forEach(l => {
                const linkText = l.description || l.url;
                linksDiv.innerHTML += `<strong>${l.linkType}:</strong> <a href="${l.description}" target="_blank">${linkText}</a><br>`;
            });

            // Helper function to hide/show sections
            function toggleSection(sectionId, hasContent) {
                const section = document.getElementById(sectionId);
                if (section) {
                    section.style.display = hasContent ? "block" : "none";
                }
            }

            // Show/hide sections based on actual content
            toggleSection("section-description", data.description && data.description.trim() !== "");
            toggleSection("section-infoText", data.infoText && data.infoText.trim() !== "");
            toggleSection("section-promos", realPromos.length > 0);
            toggleSection("section-links", realLinks.length > 0);

            // Show information panel
            document.getElementById("info-panel").classList.remove("hidden");
        })
        .catch(err => console.error("Error loading panel:", err));
}
