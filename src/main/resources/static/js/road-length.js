/**
 * Dynamically set the street length
 */
function updateStreetWidth() {
    const street = document.querySelector('.street');
    if (street) {
        const blocks = street.querySelectorAll('.block, .first-block');
        const gap = 48;
        const padding = 48;

        let totalWidth = padding * 2;

        blocks.forEach((block, index) => {
            totalWidth += block.offsetWidth;
            if (index < blocks.length - 1) {
                totalWidth += gap;
            }
        });

        const roadWidth = Math.max(totalWidth, street.scrollWidth);
        street.style.setProperty('--road-width', roadWidth + 'px');
    }
}

window.addEventListener('DOMContentLoaded', updateStreetWidth);

window.addEventListener('resize', updateStreetWidth);