// Set max date to today for date inputs
document.addEventListener('DOMContentLoaded', function() {
    const dateInputs = document.querySelectorAll('input[type="date"]');
    const today = new Date().toISOString().split('T')[0];

    dateInputs.forEach(input => {
        input.setAttribute('max', today);
    });

    // Load recent items on home page
    loadRecentItems();
});

// Load recent items
async function loadRecentItems() {
    const container = document.getElementById('recentItems');
    if (!container) return;

    try {
        const response = await fetch('/api/items/recent');
        const items = await response.json();

        container.innerHTML = items.map(item => `
            <div class="col-md-3">
                <div class="item-card card h-100">
                    <div class="position-relative">
                        <img src="${item.imagePath ? '/uploads/' + item.imagePath : '/images/no-image.png'}" 
                             class="card-img-top" alt="${item.name}">
                        <span class="badge position-absolute top-0 end-0 m-2 
                                     ${item.type === 'LOST' ? 'bg-danger' : 'bg-success'}">
                            ${item.type}
                        </span>
                    </div>
                    <div class="card-body">
                        <h6 class="card-title">${item.name}</h6>
                        <p class="card-text small text-muted">
                            <i class="fas fa-map-marker-alt me-1"></i>${item.location}
                        </p>
                    </div>
                    <div class="card-footer bg-white">
                        <a href="/item/${item.id}" class="btn btn-outline-primary btn-sm w-100">
                            View Details
                        </a>
                    </div>
                </div>
            </div>
        `).join('');
    } catch (error) {
        container.innerHTML = '<p class="text-muted text-center">Unable to load items</p>';
    }
}

// Form validation
function validateForm(formId) {
    const form = document.getElementById(formId);
    if (!form) return true;

    let isValid = true;
    const requiredFields = form.querySelectorAll('[required]');

    requiredFields.forEach(field => {
        if (!field.value.trim()) {
            field.classList.add('is-invalid');
            isValid = false;
        } else {
            field.classList.remove('is-invalid');
        }
    });

    return isValid;
}
