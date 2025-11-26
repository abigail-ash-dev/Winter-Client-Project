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
                totalWidth += gap; // 블록 사이 간격
            }
        });

        const roadWidth = Math.max(totalWidth, street.scrollWidth);
        street.style.setProperty('--road-width', roadWidth + 'px');
    }
}

window.addEventListener('DOMContentLoaded', updateStreetWidth);

window.addEventListener('resize', updateStreetWidth);

function createTrees(roadWidth) {
    let treesContainer = document.querySelector('.trees-container');
    if (treesContainer) {
        treesContainer.remove();
    }

    treesContainer = document.createElement('div');
    treesContainer.className = 'trees-container';

    const groundDecoration = document.querySelector('.ground-decoration');
    if (!groundDecoration) return;

    // 나무 간격 (약 500px마다 하나씩, 가로등과 다른 위치)
    const treeSpacing = 500;
    const treeCount = Math.ceil(roadWidth / treeSpacing);

    for (let i = 0; i < treeCount; i++) {
        const treeSvg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
        treeSvg.setAttribute('class', 'tree');
        treeSvg.setAttribute('viewBox', '0 0 100 150');
        treeSvg.setAttribute('xmlns', 'http://www.w3.org/2000/svg');

        // 나무 위치를 좌우 번갈아가며 배치
        const leftPosition = (i * treeSpacing + 100) + 'px';
        treeSvg.style.left = leftPosition;

        // 좌우 번갈아가며 (홀수는 위쪽, 짝수는 아래쪽에 배치하여 다양성)
        if (i % 2 === 0) {
            treeSvg.style.bottom = '200px';
        } else {
            treeSvg.style.bottom = '180px';
        }

        treeSvg.innerHTML = `
            <!-- 나무 줄기 -->
            <rect x="40" y="90" width="20" height="60" fill="#8B4513"/>
            <!-- 나무 잎 (3층) -->
            <polygon points="50,20 20,70 80,70" fill="#228B22"/>
            <polygon points="50,40 25,80 75,80" fill="#2E8B57"/>
            <polygon points="50,60 30,95 70,95" fill="#3CB371"/>
        `;

        treesContainer.appendChild(treeSvg);
    }

    groundDecoration.appendChild(treesContainer);
}

// 완전히 로드된 후 다시 실행
window.addEventListener('load', () => {
    setTimeout(updateStreetWidth, 100);
});