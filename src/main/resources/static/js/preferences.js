// Appliquer thème et taille
function applyPreferences() {
    const theme = localStorage.getItem('theme') || 'light';
    document.body.classList.remove('theme-light', 'theme-dark');
    document.body.classList.add('theme-' + theme);

    const fontSize = localStorage.getItem('fontSize') || 'normal';
    document.body.classList.remove('font-small', 'font-normal', 'font-large');
    document.body.classList.add('font-' + fontSize);
}

function saveTheme(theme) {
    localStorage.setItem('theme', theme);
    applyPreferences();
}

function saveFontSize(size) {
    localStorage.setItem('fontSize', size);
    applyPreferences();
}

// Afficher le modal de confirmation
function showDeconnexionModal() {
    const modalHtml = `
        <div class="modal fade" id="deconnexionModal" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header bg-danger text-white">
                        <h5 class="modal-title"><i class="fas fa-sign-out-alt"></i> Confirmation</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        Êtes-vous sûr de vouloir vous déconnecter ?<br>
                        L'application va s'arrêter complètement.
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Non</button>
                        <button type="button" class="btn btn-danger" onclick="confirmerDeconnexion()">Oui, déconnexion</button>
                    </div>
                </div>
            </div>
        </div>
    `;
    
    // Raha efa misy ny modal, esory aloha
    const existingModal = document.getElementById('deconnexionModal');
    if (existingModal) existingModal.remove();
    
    document.body.insertAdjacentHTML('beforeend', modalHtml);
    new bootstrap.Modal(document.getElementById('deconnexionModal')).show();
}

function confirmerDeconnexion() {
    window.location.href = "/deconnexion?confirm=true";
}

document.addEventListener('DOMContentLoaded', () => {
    applyPreferences();
});