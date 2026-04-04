const BLOCKS_PER_PAGE = 10;
const MAX_PAGES = 10;
const MAX_BLOCKS = BLOCKS_PER_PAGE * MAX_PAGES;

let currentPage = 1;
let totalBlocks = 0;

document.addEventListener('DOMContentLoaded', function() {
    // HTML의 data 속성에서 총 블록 수 가져오기
    const paginationData = document.getElementById('pagination-data');
    totalBlocks = parseInt(paginationData.dataset.totalBlocks) || 0;

    if (totalBlocks > MAX_BLOCKS) {
        console.warn(`Total blocks (${totalBlocks}) exceeds maximum (${MAX_BLOCKS}). Only first ${MAX_BLOCKS} blocks will be displayed.`);
        totalBlocks = MAX_BLOCKS;

        const allBlocks = document.querySelectorAll('.paginated-block');
        allBlocks.forEach((block, index) => {
            if (index >= MAX_BLOCKS) {
                block.remove();
            }
        });
    }

    updateTotalBlocks();
    renderPageNumbers();
    updatePagination();

    document.getElementById('prev-page').addEventListener('click', () => goToPage(currentPage - 1));
    document.getElementById('next-page').addEventListener('click', () => goToPage(currentPage + 1));

    document.addEventListener('keydown', function(e) {
        if (e.key === 'ArrowLeft') {
            goToPage(currentPage - 1);
        } else if (e.key === 'ArrowRight') {
            goToPage(currentPage + 1);
        }
    });
});

function updateTotalBlocks() {
    document.getElementById('total-blocks').textContent = totalBlocks;
}

function renderPageNumbers() {
    const totalPages = Math.ceil(totalBlocks / BLOCKS_PER_PAGE);
    const pageNumbersContainer = document.getElementById('page-numbers');
    pageNumbersContainer.innerHTML = '';

    for (let i = 1; i <= totalPages; i++) {
        const pageButton = document.createElement('button');
        pageButton.className = 'page-number';
        pageButton.textContent = i;
        pageButton.dataset.page = i;

        pageButton.addEventListener('click', () => goToPage(i));
        pageNumbersContainer.appendChild(pageButton);
    }
}

function goToPage(page) {
    const totalPages = Math.ceil(totalBlocks / BLOCKS_PER_PAGE);

    if (page < 1 || page > totalPages) {
        return;
    }

    currentPage = page;
    updatePagination();
}

function updatePagination() {
    const totalPages = Math.ceil(totalBlocks / BLOCKS_PER_PAGE);
    const startIndex = (currentPage - 1) * BLOCKS_PER_PAGE + 1;
    const endIndex = Math.min(currentPage * BLOCKS_PER_PAGE, totalBlocks);

    // 블록 표시/숨김
    const allBlocks = document.querySelectorAll('.paginated-block');
    allBlocks.forEach((block, index) => {
        const blockNumber = index + 1;
        if (blockNumber >= startIndex && blockNumber <= endIndex) {
            block.style.display = 'block';
        } else {
            block.style.display = 'none';
        }
    });

    // 페이지 번호 버튼 활성화 상태 업데이트
    const pageButtons = document.querySelectorAll('.page-number');
    pageButtons.forEach(button => {
        const pageNum = parseInt(button.dataset.page);
        if (pageNum === currentPage) {
            button.classList.add('active');
        } else {
            button.classList.remove('active');
        }
    });

    // 범위 정보 업데이트
    document.getElementById('current-range').textContent = `${startIndex}-${endIndex}`;

    // 이전/다음 버튼 활성화/비활성화
    document.getElementById('prev-page').disabled = currentPage === 1;
    document.getElementById('next-page').disabled = currentPage === totalPages || totalBlocks === 0;

    // 도로 길이 조정
    updateRoadLength();
}

function updateRoadLength() {
    const visibleBlocks = document.querySelectorAll('.paginated-block:not([style*="display: none"])');
    const totalVisibleBlocks = visibleBlocks.length + 1;
    const blockWidth = 200;
    const gap = 48;
    const padding = 96;

    const roadWidth = (totalVisibleBlocks * blockWidth) + ((totalVisibleBlocks - 1) * gap) + padding;
    document.documentElement.style.setProperty('--road-width', roadWidth + 'px');
}