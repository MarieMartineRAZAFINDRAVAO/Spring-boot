document.getElementById('categorieSelect').addEventListener('change', function() {
    let catId = this.value;
    let livreSelect = document.getElementById('livreSelect');
    if (!catId) {
        livreSelect.disabled = true;
        livreSelect.innerHTML = '<option value="">Sélectionnez d\'abord une catégorie</option>';
        return;
    }
    fetch('/emprunts/livresParCategorie?idcat=' + catId)
        .then(res => res.json())
        .then(data => {
            livreSelect.disabled = false;
            livreSelect.innerHTML = '<option value="">Choisir un livre</option>';
            data.forEach(l => {
                let opt = document.createElement('option');
                opt.value = l.idlivre;
                opt.textContent = `${l.titrelivre} (${l.quantitedisponible} disponible${l.quantitedisponible > 1 ? 's' : ''})`;
                if (l.quantitedisponible <= 0) opt.disabled = true;
                livreSelect.appendChild(opt);
            });
        });
});