document.addEventListener('DOMContentLoaded', function() {
    const searchInput = document.getElementById('searchInput');
    if (!searchInput) return;
    const tbody = document.getElementById('tableBody');

    function load(keyword) {
        fetch(`/adherents/search?keyword=${encodeURIComponent(keyword)}`)
            .then(res => res.json())
            .then(data => {
                let html = '';
                if (data.length === 0) html = '<tr><td colspan="7" class="text-center">Aucun adhérent trouvé</td></tr>';
                else {
                    data.forEach(a => {
                        html += `<tr>
                            <td>${a.idadh}</td>
                            <td>${escapeHtml(a.nomadh)}</td>
                            <td>${escapeHtml(a.prenomadh)}</td>
                            <td>${escapeHtml(a.adrsadh || '')}</td>
                            <td>${escapeHtml(a.carriereadh || '')}</td>
                            <td>${escapeHtml(a.teladh || '')}</td>
                            <td>
                                <a href="/adherents/edit/${a.idadh}" class="btn btn-sm btn-warning rounded-pill"><i class="fas fa-edit"></i> Modifier</a>
                                <a href="/adherents/delete/${a.idadh}" class="btn btn-sm btn-danger rounded-pill" onclick="return confirm('Supprimer ?')"><i class="fas fa-trash"></i> Supprimer</a>
                            </td>
                        </tr>`;
                    });
                }
                tbody.innerHTML = html;
            });
    }
    function escapeHtml(str) {
        if (!str) return '';
        return str.replace(/[&<>]/g, function(m) {
            if (m === '&') return '&amp;';
            if (m === '<') return '&lt;';
            if (m === '>') return '&gt;';
            return m;
        });
    }
    let timer;
    searchInput.addEventListener('input', function() {
        clearTimeout(timer);
        timer = setTimeout(() => load(searchInput.value), 400);
    });
});