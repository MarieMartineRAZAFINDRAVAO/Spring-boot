document.addEventListener('DOMContentLoaded', () => {
    const table = document.querySelector('.card-dark .table');
    if (!table) return;

    const theadRow = table.querySelector('thead tr');
    if (theadRow && !theadRow.querySelector('th:last-child')?.innerText.includes('Actions')) {
        const th = document.createElement('th');
        th.innerText = 'Actions';
        theadRow.appendChild(th);
    }

    const rows = table.querySelectorAll('tbody tr');
    rows.forEach(row => {
        if (row.querySelector('.action-cell')) return;

        const cells = row.querySelectorAll('td');
        if (cells.length < 6) return;

        const statut = cells[5]?.innerText.trim();
        const idCell = cells[0];
        if (!idCell) return;
        const empruntId = idCell.innerText.trim();

        const actionCell = document.createElement('td');
        actionCell.className = 'action-cell';

        if (statut === 'Terminé') {
            const factureBtn = document.createElement('a');
            factureBtn.href = `/emprunts/facture/${empruntId}`;
            factureBtn.className = 'btn btn-sm btn-info me-1';
            factureBtn.target = '_blank';
            factureBtn.innerHTML = '<i class="fas fa-file-invoice"></i> Facture';
            actionCell.appendChild(factureBtn);
        }

        const deleteBtn = document.createElement('a');
        deleteBtn.href = `/emprunts/supprimer/${empruntId}`;
        deleteBtn.className = 'btn btn-sm btn-danger';
        deleteBtn.innerHTML = '<i class="fas fa-trash"></i> Supprimer';
        deleteBtn.onclick = () => confirm('Supprimer définitivement cet emprunt ?');
        actionCell.appendChild(deleteBtn);

        row.appendChild(actionCell);
    });
});