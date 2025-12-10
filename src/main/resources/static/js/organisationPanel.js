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

function toggleSection(sectionId, content) {
    const section = document.getElementById(sectionId);
    if (!content || content.trim() === "") {
        section.style.display = "none";
    } else {
        section.style.display = "block";
    }
}

/**Fetch and show information panel*/
function loadOrganisationPanel(blockId) {
    fetch(`/organisation/${blockId}`)
        .then(response => response.json())
        .then(data => {
            //Fill user interface with loaded data
            console.log("Data loaded:", data); // THIS SHOWS FETCHED DATA
            document.getElementById("panel-title").innerText = data.title || "No Title";
            document.getElementById("panel-description").innerText = data.description || "";
            document.getElementById("panel-infoText").innerText = data.infoText || "";

            //Display promos
            const promoDiv = document.getElementById("panel-promos");
            promoDiv.innerHTML = "";
            (data.promos || []).forEach(p => {
                promoDiv.innerHTML += `<div class="promo">${p.text}</div>`;
            });

            // Display links
            const linksDiv = document.getElementById("panel-links");
            linksDiv.innerHTML = "";
            (data.links || []).forEach(l => {
                if (l.url) {
                    const linkText = l.description || l.url; // use description if exists, otherwise use URL
                    linksDiv.innerHTML += `<strong>${l.linkType}:</strong> <a href="${l.url}" target="_blank">${linkText}</a><br>`;
                }
            });

            // Helper function
            function toggleSection(sectionId, hasContent) {
                const section = document.getElementById(sectionId);
                if (section) {
                    section.style.display = hasContent ? "block" : "none";
                }
            }

            // Description
            toggleSection(
                "section-description",
                data.description && data.description.trim() !== ""
            );

            // Additional Info
            toggleSection(
                "section-infoText",
                data.infoText && data.infoText.trim() !== ""
            );

            // Promotions
            toggleSection(
                "section-promos",
                (data.promos || []).length > 0
            );

            // Links
            toggleSection(
                "section-links",
                (data.links || []).length > 0
            );

            //Show information panel
            document.getElementById("info-panel").classList.remove("hidden");
        })
        //Handle errors
        .catch(err => console.error("Error loading panel:", err));
}
