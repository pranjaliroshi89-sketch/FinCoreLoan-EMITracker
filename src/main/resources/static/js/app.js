let monthlyChart = null;
let distributionChart = null;
let allEmisCache = [];
let currentReportData = [];
let currentReportHeaders = [];

document.addEventListener('DOMContentLoaded', () => {
    loadCurrentAdmin();
    loadDashboard();
});

function formatCurrency(val) {
    const num = Number(val || 0);
    return '₹' + num.toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function showToast(message, isError = false) {
    const toastEl = document.getElementById('liveToast');
    toastEl.className = `toast align-items-center border-0 text-white ${isError ? 'bg-danger' : 'bg-success'}`;
    document.getElementById('toastMessage').textContent = message;
    new bootstrap.Toast(toastEl).show();
}

function switchSection(section, btn) {
    document.querySelectorAll('main section').forEach(s => s.classList.add('d-none'));
    document.getElementById(`section-${section}`).classList.remove('d-none');

    document.querySelectorAll('.nav-item-btn').forEach(b => b.classList.remove('active'));
    if (btn) btn.classList.add('active');

    const titles = {
        dashboard: 'Executive Dashboard',
        borrowers: 'Borrower Management',
        loans: 'Loan Management',
        emis: 'EMI Payment Management',
        reports: 'Reports & Analytics'
    };
    document.getElementById('pageTitle').textContent = titles[section] || 'Dashboard';

    if (section === 'dashboard') loadDashboard();
    if (section === 'borrowers') loadBorrowers();
    if (section === 'loans') loadLoans();
    if (section === 'emis') loadEmis();
    if (section === 'reports') generateReport();
}

async function apiFetch(url, options = {}) {
    const res = await fetch(url, {
        headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
        ...options
    });
    if (res.status === 401 || res.redirected && res.url.includes('login.html')) {
        window.location.href = '/login.html';
        return null;
    }
    if (!res.ok) {
        const err = await res.json().catch(() => ({ message: 'Request failed' }));
        throw new Error(err.message || 'Operation failed');
    }
    if (res.status === 204) return null;
    return res.json();
}

async function loadCurrentAdmin() {
    try {
        const data = await apiFetch('/api/dashboard/me');
        if (data) document.getElementById('adminUsername').textContent = data.username;
    } catch (e) {}
}

// ==================== DASHBOARD ====================
async function loadDashboard() {
    try {
        const data = await apiFetch('/api/dashboard/summary');
        if (!data) return;

        document.getElementById('kpiTotalBorrowers').textContent = data.totalBorrowers;
        document.getElementById('kpiTotalLoans').textContent = data.totalLoans;
        document.getElementById('kpiActiveLoans').textContent = data.activeLoans;
        document.getElementById('kpiTotalLoanAmount').textContent = formatCurrency(data.totalLoanAmount);
        document.getElementById('kpiTotalEmiCollected').textContent = formatCurrency(data.totalEmiCollected);
        document.getElementById('kpiPendingEmis').textContent = data.pendingEmis;
        document.getElementById('kpiOverdueEmis').textContent = data.overdueEmis;
        document.getElementById('kpiOutstandingBalance').textContent = formatCurrency(data.totalOutstandingBalance);

        renderCharts(data.monthlyCollections || [], data.loanDistribution || {});
        renderDashboardTables(data.recentTransactions || [], data.upcomingPayments || []);
    } catch (e) {
        showToast(e.message, true);
    }
}

function renderCharts(monthly, distribution) {
    const mCtx = document.getElementById('monthlyCollectionChart').getContext('2d');
    if (monthlyChart) monthlyChart.destroy();
    monthlyChart = new Chart(mCtx, {
        type: 'bar',
        data: {
            labels: monthly.map(m => m.month),
            datasets: [{
                label: 'EMI Collected (₹)',
                data: monthly.map(m => m.amount),
                backgroundColor: '#0d9488',
                borderRadius: 6
            }]
        },
        options: { responsive: true, plugins: { legend: { display: false } } }
    });

    const dCtx = document.getElementById('loanDistributionChart').getContext('2d');
    if (distributionChart) distributionChart.destroy();
    distributionChart = new Chart(dCtx, {
        type: 'doughnut',
        data: {
            labels: Object.keys(distribution),
            datasets: [{
                data: Object.values(distribution),
                backgroundColor: ['#1e3a8a', '#0d9488', '#3b82f6', '#f59e0b', '#6366f1']
            }]
        },
        options: { responsive: true, plugins: { legend: { position: 'bottom' } } }
    });
}

function renderDashboardTables(recentTx, upcoming) {
    const txBody = document.getElementById('recentTxTable');
    txBody.innerHTML = recentTx.length ? recentTx.map(t => `
        <tr>
            <td class="fw-medium">${t.borrowerName}</td>
            <td>#${t.installmentNumber}</td>
            <td class="text-success fw-semibold">${formatCurrency(t.paidAmount)}</td>
            <td>${t.paymentDate || '-'}</td>
            <td>${statusBadge(t.paymentStatus)}</td>
        </tr>
    `).join('') : '<tr><td colspan="5" class="text-center text-muted py-3">No transactions yet</td></tr>';

    const upBody = document.getElementById('upcomingEmiTable');
    upBody.innerHTML = upcoming.length ? upcoming.map(u => `
        <tr>
            <td class="fw-medium">${u.borrowerName}</td>
            <td>#${u.installmentNumber}</td>
            <td>${u.dueDate}</td>
            <td class="fw-semibold">${formatCurrency(u.remainingAmount)}</td>
        </tr>
    `).join('') : '<tr><td colspan="4" class="text-center text-muted py-3">No upcoming payments</td></tr>';
}

function statusBadge(status) {
    const map = {
        ACTIVE: 'bg-primary bg-opacity-10 text-primary',
        COMPLETED: 'bg-success bg-opacity-10 text-success',
        PAID: 'bg-success bg-opacity-10 text-success',
        PENDING: 'bg-warning bg-opacity-10 text-warning',
        PARTIALLY_PAID: 'bg-info bg-opacity-10 text-info',
        OVERDUE: 'bg-danger bg-opacity-10 text-danger',
        DEFAULTED: 'bg-danger bg-opacity-10 text-danger',
        CLOSED: 'bg-secondary bg-opacity-10 text-secondary'
    };
    return `<span class="badge-status ${map[status] || 'bg-light text-dark'}">${status}</span>`;
}

// ==================== BORROWERS ====================
async function loadBorrowers() {
    const q = document.getElementById('borrowerSearch').value;
    const borrowers = await apiFetch(`/api/borrowers${q ? '?search=' + encodeURIComponent(q) : ''}`);
    const tbody = document.getElementById('borrowersTableBody');
    tbody.innerHTML = borrowers.map(b => `
        <tr>
            <td>#${b.id}</td>
            <td class="fw-semibold">${b.fullName}</td>
            <td>${b.email}</td>
            <td>${b.phoneNumber}</td>
            <td>${b.dateOfBirth}</td>
            <td>${b.registrationDate}</td>
            <td>
                <button class="btn btn-sm btn-outline-primary me-1" onclick="viewBorrowerDetails(${b.id})" title="View"><i class="bi bi-eye"></i></button>
                <button class="btn btn-sm btn-outline-secondary me-1" onclick='openBorrowerModal(${JSON.stringify(b)})' title="Edit"><i class="bi bi-pencil"></i></button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteBorrower(${b.id})" title="Delete"><i class="bi bi-trash"></i></button>
            </td>
        </tr>
    `).join('');
}

function openBorrowerModal(b = null) {
    document.getElementById('borrowerModalTitle').textContent = b ? 'Edit Borrower' : 'Add Borrower';
    document.getElementById('borrowerId').value = b ? b.id : '';
    document.getElementById('bFullName').value = b ? b.fullName : '';
    document.getElementById('bEmail').value = b ? b.email : '';
    document.getElementById('bPhone').value = b ? b.phoneNumber : '';
    document.getElementById('bAddress').value = b ? b.address : '';
    document.getElementById('bDob').value = b ? b.dateOfBirth : '';
    document.getElementById('bGovId').value = b ? (b.governmentIdRef || '') : '';
    new bootstrap.Modal(document.getElementById('borrowerModal')).show();
}

async function saveBorrower(e) {
    e.preventDefault();
    const id = document.getElementById('borrowerId').value;
    const payload = {
        fullName: document.getElementById('bFullName').value,
        email: document.getElementById('bEmail').value,
        phoneNumber: document.getElementById('bPhone').value,
        address: document.getElementById('bAddress').value,
        dateOfBirth: document.getElementById('bDob').value,
        governmentIdRef: document.getElementById('bGovId').value
    };
    try {
        await apiFetch(id ? `/api/borrowers/${id}` : '/api/borrowers', {
            method: id ? 'PUT' : 'POST',
            body: JSON.stringify(payload)
        });
        bootstrap.Modal.getInstance(document.getElementById('borrowerModal')).hide();
        showToast(`Borrower ${id ? 'updated' : 'added'} successfully`);
        loadBorrowers();
    } catch (err) {
        showToast(err.message, true);
    }
}

async function deleteBorrower(id) {
    if (!confirm('Are you sure you want to delete this borrower and all associated loans?')) return;
    try {
        await apiFetch(`/api/borrowers/${id}`, { method: 'DELETE' });
        showToast('Borrower deleted');
        loadBorrowers();
    } catch (err) {
        showToast(err.message, true);
    }
}

async function viewBorrowerDetails(id) {
    const [b, loans, emis] = await Promise.all([
        apiFetch(`/api/borrowers/${id}`),
        apiFetch(`/api/loans?borrowerId=${id}`),
        apiFetch(`/api/emis?borrowerId=${id}`)
    ]);
    document.getElementById('detailsModalTitle').textContent = `Borrower Profile: ${b.fullName}`;
    document.getElementById('detailsModalBody').innerHTML = `
        <div class="row mb-3 small">
            <div class="col-md-6"><strong>Email:</strong> ${b.email}<br><strong>Phone:</strong> ${b.phoneNumber}</div>
            <div class="col-md-6"><strong>Address:</strong> ${b.address}<br><strong>Gov ID:</strong> ${b.governmentIdRef || 'N/A'}</div>
        </div>
        <h6 class="fw-bold">Associated Loans (${loans.length})</h6>
        <ul class="list-group mb-3 small">
            ${loans.map(l => `<li class="list-group-item d-flex justify-content-between"><span>Loan #${l.id} (${l.loanTypeDisplay}) - ${formatCurrency(l.principalAmount)}</span>${statusBadge(l.loanStatus)}</li>`).join('') || '<li class="list-group-item text-muted">No loans</li>'}
        </ul>
        <h6 class="fw-bold">Recent EMI History (${emis.length})</h6>
        <div class="table-responsive" style="max-height:220px">
            <table class="table table-sm small"><thead><tr><th>Loan</th><th>Inst</th><th>Due</th><th>Paid</th><th>Status</th></tr></thead>
            <tbody>${emis.map(e => `<tr><td>#${e.loanId}</td><td>#${e.installmentNumber}</td><td>${e.dueDate}</td><td>${formatCurrency(e.paidAmount)}</td><td>${statusBadge(e.paymentStatus)}</td></tr>`).join('')}</tbody></table>
        </div>
    `;
    new bootstrap.Modal(document.getElementById('detailsModal')).show();
}

// ==================== LOANS ====================
async function loadLoans() {
    const status = document.getElementById('loanStatusFilter').value;
    const loans = await apiFetch(`/api/loans${status ? '?status=' + status : ''}`);
    document.getElementById('loansTableBody').innerHTML = loans.map(l => `
        <tr>
            <td>#${l.id}</td>
            <td class="fw-semibold">${l.borrowerName}</td>
            <td>${l.loanTypeDisplay}</td>
            <td>${formatCurrency(l.principalAmount)}</td>
            <td>${l.annualInterestRate}%</td>
            <td>${l.tenureMonths}m</td>
            <td class="fw-semibold text-primary">${formatCurrency(l.monthlyEmiAmount)}</td>
            <td>${formatCurrency(l.outstandingPrincipal)}</td>
            <td>${statusBadge(l.loanStatus)}</td>
            <td>
                <button class="btn btn-sm btn-outline-primary" onclick="viewLoanSchedule(${l.id})" title="EMI Schedule"><i class="bi bi-calendar3"></i></button>
            </td>
        </tr>
    `).join('');
}

async function openLoanModal() {
    const borrowers = await apiFetch('/api/borrowers');
    document.getElementById('lBorrowerId').innerHTML = borrowers.map(b => `<option value="${b.id}">${b.fullName} (${b.email})</option>`).join('');
    document.getElementById('lStartDate').value = new Date().toISOString().split('T')[0];
    new bootstrap.Modal(document.getElementById('loanModal')).show();
}

async function previewEmi() {
    const p = document.getElementById('lPrincipal').value;
    const r = document.getElementById('lRate').value;
    const n = document.getElementById('lTenure').value;
    if (p > 0 && r >= 0 && n > 0) {
        const res = await apiFetch(`/api/loans/calculate-emi?principal=${p}&rate=${r}&tenure=${n}`);
        document.getElementById('previewMonthlyEmi').textContent = formatCurrency(res.monthlyEmi);
        document.getElementById('previewTotalInterest').textContent = formatCurrency(res.totalInterest);
        document.getElementById('previewTotalRepayment').textContent = formatCurrency(res.totalRepayment);
    }
}

async function saveLoan(e) {
    e.preventDefault();
    const payload = {
        borrowerId: Number(document.getElementById('lBorrowerId').value),
        loanType: document.getElementById('lType').value,
        principalAmount: Number(document.getElementById('lPrincipal').value),
        annualInterestRate: Number(document.getElementById('lRate').value),
        tenureMonths: Number(document.getElementById('lTenure').value),
        loanStartDate: document.getElementById('lStartDate').value
    };
    try {
        await apiFetch('/api/loans', { method: 'POST', body: JSON.stringify(payload) });
        bootstrap.Modal.getInstance(document.getElementById('loanModal')).hide();
        showToast('Loan created and EMI schedule generated!');
        loadLoans();
    } catch (err) {
        showToast(err.message, true);
    }
}

async function viewLoanSchedule(loanId) {
    const emis = await apiFetch(`/api/emis?loanId=${loanId}`);
    document.getElementById('detailsModalTitle').textContent = `Loan #${loanId} — EMI Schedule`;
    document.getElementById('detailsModalBody').innerHTML = `
        <div class="table-responsive" style="max-height:400px">
            <table class="table table-sm small">
                <thead><tr><th>Inst #</th><th>Due Date</th><th>EMI</th><th>Paid</th><th>Status</th><th>Paid Date</th></tr></thead>
                <tbody>${emis.map(e => `<tr><td>#${e.installmentNumber}</td><td>${e.dueDate}</td><td>${formatCurrency(e.emiAmount)}</td><td>${formatCurrency(e.paidAmount)}</td><td>${statusBadge(e.paymentStatus)}</td><td>${e.paymentDate || '-'}</td></tr>`).join('')}</tbody>
            </table>
        </div>
    `;
    new bootstrap.Modal(document.getElementById('detailsModal')).show();
}

// ==================== EMI PAYMENTS ====================
async function loadEmis() {
    const filter = document.getElementById('emiFilterSelect').value;
    let url = '/api/emis';
    if (filter === 'upcoming' || filter === 'overdue') url += `?filter=${filter}`;
    else if (filter !== 'all') url += `?status=${filter}`;
    allEmisCache = await apiFetch(url);
    renderEmisTable();
}

function renderEmisTable() {
    const q = document.getElementById('emiSearchInput').value.toLowerCase();
    const filtered = allEmisCache.filter(e =>
        e.borrowerName.toLowerCase().includes(q) || String(e.loanId).includes(q)
    );
    document.getElementById('emisTableBody').innerHTML = filtered.map(e => `
        <tr>
            <td>#${e.id}</td>
            <td>#${e.loanId}</td>
            <td class="fw-semibold">${e.borrowerName}</td>
            <td>#${e.installmentNumber}</td>
            <td>${e.dueDate}</td>
            <td>${formatCurrency(e.emiAmount)}</td>
            <td class="text-success">${formatCurrency(e.paidAmount)}</td>
            <td>${statusBadge(e.paymentStatus)}</td>
            <td>${e.paymentDate || '-'}</td>
            <td>
                ${e.paymentStatus !== 'PAID' ? `<button class="btn btn-sm btn-teal" onclick='openPaymentModal(${JSON.stringify(e)})'>Pay</button>` : '<span class="text-muted small">Settled</span>'}
            </td>
        </tr>
    `).join('');
}

function openPaymentModal(emi) {
    document.getElementById('payEmiId').value = emi.id;
    document.getElementById('payEmiInfo').innerHTML = `<strong>${emi.borrowerName}</strong> | Loan #${emi.loanId} | Inst #${emi.installmentNumber}<br>Remaining Due: <strong>${formatCurrency(emi.remainingAmount)}</strong>`;
    document.getElementById('payAmount').value = emi.remainingAmount;
    document.getElementById('payAmount').max = emi.remainingAmount;
    document.getElementById('payDate').value = new Date().toISOString().split('T')[0];
    document.getElementById('payRef').value = '';
    new bootstrap.Modal(document.getElementById('paymentModal')).show();
}

async function submitEmiPayment(e) {
    e.preventDefault();
    const id = document.getElementById('payEmiId').value;
    const payload = {
        amount: Number(document.getElementById('payAmount').value),
        paymentDate: document.getElementById('payDate').value,
        transactionReference: document.getElementById('payRef').value
    };
    try {
        await apiFetch(`/api/emis/${id}/pay`, { method: 'POST', body: JSON.stringify(payload) });
        bootstrap.Modal.getInstance(document.getElementById('paymentModal')).hide();
        showToast('EMI payment recorded successfully!');
        loadEmis();
    } catch (err) {
        showToast(err.message, true);
    }
}

// ==================== REPORTS ====================
async function generateReport() {
    const type = document.getElementById('reportTypeSelect').value;
    const from = document.getElementById('reportFromDate').value;
    const to = document.getElementById('reportToDate').value;

    let rows = [];
    if (type === 'borrowers') {
        currentReportHeaders = ['ID', 'Full Name', 'Email', 'Phone', 'Registration Date'];
        const data = await apiFetch('/api/borrowers');
        rows = data.filter(d => (!from || d.registrationDate >= from) && (!to || d.registrationDate <= to))
            .map(d => [d.id, d.fullName, d.email, d.phoneNumber, d.registrationDate]);
    } else if (type === 'active_loans' || type === 'completed_loans') {
        currentReportHeaders = ['Loan ID', 'Borrower', 'Type', 'Principal', 'EMI', 'Outstanding', 'Status'];
        const status = type === 'active_loans' ? 'ACTIVE' : 'COMPLETED';
        const data = await apiFetch(`/api/loans?status=${status}`);
        rows = data.filter(d => (!from || d.loanStartDate >= from) && (!to || d.loanStartDate <= to))
            .map(d => [d.id, d.borrowerName, d.loanTypeDisplay, d.principalAmount, d.monthlyEmiAmount, d.outstandingPrincipal, d.loanStatus]);
    } else {
        currentReportHeaders = ['EMI ID', 'Loan ID', 'Borrower', 'Inst #', 'Due Date', 'EMI Amount', 'Paid Amount', 'Status'];
        const statusMap = { pending_emis: 'PENDING', overdue_emis: 'overdue', paid_emis: 'PAID' };
        const param = statusMap[type] === 'overdue' ? 'filter=overdue' : `status=${statusMap[type]}`;
        const data = await apiFetch(`/api/emis?${param}`);
        rows = data.filter(d => (!from || d.dueDate >= from) && (!to || d.dueDate <= to))
            .map(d => [d.id, d.loanId, d.borrowerName, d.installmentNumber, d.dueDate, d.emiAmount, d.paidAmount, d.paymentStatus]);
    }

    currentReportData = rows;
    document.getElementById('reportRowCount').textContent = `${rows.length} records`;
    document.getElementById('reportTableHead').innerHTML = `<tr>${currentReportHeaders.map(h => `<th>${h}</th>`).join('')}</tr>`;
    document.getElementById('reportTableBody').innerHTML = rows.map(r => `<tr>${r.map(c => `<td>${c}</td>`).join('')}</tr>`).join('')
        || `<tr><td colspan="${currentReportHeaders.length}" class="text-center text-muted py-3">No matching records</td></tr>`;
}

function exportReportCsv() {
    if (!currentReportData.length) {
        showToast('No data to export', true);
        return;
    }
    const csv = [currentReportHeaders.join(','), ...currentReportData.map(r => r.map(v => `"${v}"`).join(','))].join('\n');
    const blob = new Blob([csv], { type: 'text/csv' });
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = `loan_emi_report_${new Date().toISOString().slice(0,10)}.csv`;
    a.click();
}
