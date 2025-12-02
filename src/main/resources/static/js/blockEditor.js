const mainCategory = document.getElementById('mainCategory');
const subCategory = document.getElementById('subCategory');

const mainNavId = document.getElementById('mainNavId');
const subNavId = document.getElementById('subNavId');
mainCategory.addEventListener('change', function () {
    const selected = this.value;
    const selectedOption = this.options[this.selectedIndex];

    mainNavId.value = selectedOption.dataset.navId || '1';

    subCategory.innerHTML = '<option value="" data-nav-id="" data-position="">None (Stay on Secondary)</option>';
    subCategory.disabled = true;
    subCategory.classList.add('location_hidden');
    subNavId.value = '';

    if (selected && mainNavId.value !== '1') {
        subCategory.disabled = false;
        subCategory.classList.remove('location_hidden');

        hierarchyList
            .filter(item => item.level === 'TERTIARY' && item.parentCategory === selected)
            .forEach(item => {
                subCategory.innerHTML += `<option value="${item.category}" data-nav-id="${item.navigationId}" data-position="${item.position}">${item.category}</option>`;
            });
    }
});

subCategory.addEventListener('change', function () {
    const selectedOption = this.options[this.selectedIndex];
    subNavId.value = selectedOption.dataset.navId || '';
});