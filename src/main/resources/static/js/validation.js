// validation.js
document.addEventListener('DOMContentLoaded', function() {
    const nom = document.getElementById('nom');
    const prenom = document.getElementById('prenom');
    const tel = document.getElementById('tel');

    function validateNameField(input) {
        let val = input.value;
        val = val.replace(/[^a-zA-ZÀ-ÿ\s\-]/g, '');
        val = val.replace(/\b\w/g, (c) => c.toUpperCase());
        input.value = val;
        if (val.length === 0) input.classList.add('is-invalid');
        else input.classList.remove('is-invalid');
    }
    if (nom) {
        nom.addEventListener('input', () => validateNameField(nom));
        validateNameField(nom);
    }
    if (prenom) {
        prenom.addEventListener('input', () => validateNameField(prenom));
        validateNameField(prenom);
    }
    if (tel) {
        tel.addEventListener('input', function() {
            let val = this.value.replace(/\D/g, '');
            if (val.length > 10) val = val.slice(0, 10);
            this.value = val;
            // Raha tsy 10 isa dia invalid
            if (val.length !== 10 && val.length > 0) {
                this.classList.add('is-invalid');
            } else {
                this.classList.remove('is-invalid');
            }
        });
        const form = document.getElementById('adherentForm');
        if (form) {
            form.addEventListener('submit', function(e) {
                let telVal = tel.value;
                // Tsy manery ny prefix, fa manery ny isa 10
                if (telVal.length > 0 && !/^\d{10}$/.test(telVal)) {
                    e.preventDefault();
                    tel.classList.add('is-invalid');
                    alert('Le numéro de téléphone doit contenir exactement 10 chiffres.');
                }
                if (!nom.value.trim()) {
                    e.preventDefault();
                    nom.classList.add('is-invalid');
                }
                if (!prenom.value.trim()) {
                    e.preventDefault();
                    prenom.classList.add('is-invalid');
                }
            });
        }
    }
});