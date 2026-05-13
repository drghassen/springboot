const state = {
    userId: Number(localStorage.getItem("myapps.userId") || 1),
    activeView: "dashboard",
    users: [],
    notes: [],
    tasks: [],
    transactions: [],
    dashboard: null,
    summary: null
};

const els = {
    status: document.querySelector("#status-panel"),
    currentUserId: document.querySelector("#current-user-id"),
    currentUserLabel: document.querySelector("#current-user-label"),
    userForm: document.querySelector("#user-form"),
    noteForm: document.querySelector("#note-form"),
    taskForm: document.querySelector("#task-form"),
    transactionForm: document.querySelector("#transaction-form"),
    monthlyBudgetForm: document.querySelector("#monthly-budget-form"),
    recurringTransactionForm: document.querySelector("#recurring-transaction-form"),
    noteFilterForm: document.querySelector("#note-filter-form"),
    taskFilterForm: document.querySelector("#task-filter-form"),
    budgetFilterForm: document.querySelector("#budget-filter-form"),
    dashboardSummary: document.querySelector("#dashboard-summary"),
    usersTable: document.querySelector("#users-table"),
    notesTable: document.querySelector("#notes-table"),
    tasksTable: document.querySelector("#tasks-table"),
    transactionsTable: document.querySelector("#transactions-table"),
    budgetSummary: document.querySelector("#budget-summary"),
    budgetComparison: document.querySelector("#budget-comparison")
};

const endpointByView = {
    dashboard: "/api/dashboard",
    users: "/api/users",
    notes: "/api/notes",
    tasks: "/api/tasks",
    transactions: "/api/budget/transactions",
    summary: "/api/budget/summary",
    monthlyBudgets: "/api/budget/monthly-budgets",
    recurringTransactions: "/api/budget/recurring-transactions"
};

document.addEventListener("DOMContentLoaded", init);

function init() {
    els.currentUserId.value = state.userId;
    bindNavigation();
    bindForms();
    bindActions();
    updateUserLabel();
    refreshActiveView();
}

function bindNavigation() {
    document.querySelectorAll(".tab").forEach((tab) => {
        tab.addEventListener("click", () => {
            state.activeView = tab.dataset.view;
            document.querySelectorAll(".tab").forEach((item) => item.classList.toggle("active", item === tab));
            document.querySelectorAll(".view").forEach((view) => view.classList.toggle("active", view.id === `${state.activeView}-view`));
            refreshActiveView();
        });
    });

    document.querySelector("#user-context-form").addEventListener("submit", (event) => {
        event.preventDefault();
        state.userId = Number(els.currentUserId.value);
        localStorage.setItem("myapps.userId", String(state.userId));
        updateUserLabel();
        showStatus(`Contexte utilisateur actif: ${state.userId}`, "success");
        refreshActiveView();
    });
}

function bindForms() {
    els.userForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const payload = formPayload(els.userForm);
        const id = payload.id;
        delete payload.id;
        await saveResource(endpointByView.users, id, payload);
        resetUserForm();
        await loadUsers();
    });

    els.noteForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const payload = notePayload();
        const id = payload.id;
        delete payload.id;
        await saveResource(endpointByView.notes, id, payload, true);
        resetNoteForm();
        await loadNotes();
    });

    els.taskForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const payload = formPayload(els.taskForm);
        const id = payload.id;
        delete payload.id;
        payload.dueDate = toInstant(payload.dueDate);
        payload.reminderAt = toInstant(payload.reminderAt);
        payload.recurrenceInterval = payload.recurrenceInterval ? Number(payload.recurrenceInterval) : null;
        payload.parentTaskId = payload.parentTaskId ? Number(payload.parentTaskId) : null;
        await saveResource(endpointByView.tasks, id, payload, true);
        resetTaskForm();
        await loadTasks();
    });

    els.transactionForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const payload = formPayload(els.transactionForm);
        const id = payload.id;
        delete payload.id;
        payload.amount = Number(payload.amount);
        payload.transactionDate = toInstant(payload.transactionDate);
        await saveResource(endpointByView.transactions, id, payload, true);
        resetTransactionForm();
        await loadBudget();
    });

    els.monthlyBudgetForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const payload = formPayload(els.monthlyBudgetForm);
        payload.plannedAmount = Number(payload.plannedAmount);
        await api(endpointByView.monthlyBudgets, {
            method: "POST",
            withUser: true,
            body: JSON.stringify(payload)
        });
        showStatus("Budget mensuel enregistre.", "success");
        await loadBudgetComparison();
    });

    els.recurringTransactionForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const payload = formPayload(els.recurringTransactionForm);
        payload.amount = Number(payload.amount);
        payload.nextRunDate = toInstant(payload.nextRunDate);
        payload.active = true;
        await api(endpointByView.recurringTransactions, {
            method: "POST",
            withUser: true,
            body: JSON.stringify(payload)
        });
        els.recurringTransactionForm.reset();
        showStatus("Transaction recurrente ajoutee.", "success");
    });

    els.noteFilterForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        await loadNotes();
    });

    els.taskFilterForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        await loadTasks();
    });

    els.budgetFilterForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        await loadBudget();
    });
}

function bindActions() {
    document.body.addEventListener("click", async (event) => {
        const action = event.target.dataset.action;
        if (!action) {
            return;
        }

        if (action === "refresh-dashboard") await refreshView(loadDashboard, "Dashboard rafraichi.");
        if (action === "refresh-users") await refreshView(loadUsers, "Utilisateurs rafraichis.");
        if (action === "refresh-notes") await refreshView(loadNotes, "Notes rafraichies.");
        if (action === "refresh-tasks") await refreshView(loadTasks, "Tasks rafraichies.");
        if (action === "refresh-budget") await refreshView(loadBudget, "Budget rafraichi.");
        if (action === "reset-note-filters") {
            els.noteFilterForm.reset();
            await loadNotes();
        }
        if (action === "reset-task-filters") {
            els.taskFilterForm.reset();
            await loadTasks();
        }
        if (action === "reset-budget-filters") {
            els.budgetFilterForm.reset();
            await loadBudget();
        }
        if (action === "load-budget-comparison") await loadBudgetComparison();
        if (action === "export-transactions") exportTransactions();
        if (action === "reset-user-form") resetUserForm();
        if (action === "reset-note-form") resetNoteForm();
        if (action === "reset-task-form") resetTaskForm();
        if (action === "reset-transaction-form") resetTransactionForm();

        if (action === "edit-user") editUser(Number(event.target.dataset.id));
        if (action === "edit-note") editNote(Number(event.target.dataset.id));
        if (action === "edit-task") editTask(Number(event.target.dataset.id));
        if (action === "edit-transaction") editTransaction(Number(event.target.dataset.id));

        if (action === "delete-user") await deactivateUser(Number(event.target.dataset.id));
        if (action === "activate-user") await activateUser(Number(event.target.dataset.id));
        if (action === "delete-note") await deleteResource(endpointByView.notes, Number(event.target.dataset.id), loadNotes, true);
        if (action === "delete-task") await deleteResource(endpointByView.tasks, Number(event.target.dataset.id), loadTasks, true);
        if (action === "delete-transaction") await deleteResource(endpointByView.transactions, Number(event.target.dataset.id), loadBudget, true);
    });
}

async function refreshView(loader, message) {
    await loader();
    showStatus(message, "success");
}

async function refreshActiveView() {
    if (state.activeView === "dashboard") await loadDashboard();
    if (state.activeView === "users") await loadUsers();
    if (state.activeView === "notes") await loadNotes();
    if (state.activeView === "tasks") await loadTasks();
    if (state.activeView === "budget") await loadBudget();
}

async function loadDashboard() {
    const response = await apiGet(endpointByView.dashboard, true);
    state.dashboard = response.data;
    updateUserLabel();
    renderDashboard();
}

async function loadUsers() {
    const response = await apiGet(`${endpointByView.users}?page=0&size=50&sort=id,asc`);
    state.users = pageContent(response);
    renderUsers();
}

async function loadNotes() {
    const query = new URLSearchParams({
        page: "0",
        size: "50",
        sort: "updatedAt,desc"
    });
    appendIfPresent(query, "q", els.noteFilterForm.elements.q.value);
    appendIfPresent(query, "tags", els.noteFilterForm.elements.tags.value);
    appendIfPresent(query, "favorite", els.noteFilterForm.elements.favorite.value);
    appendIfPresent(query, "archived", els.noteFilterForm.elements.archived.value);
    const response = await apiGet(`${endpointByView.notes}?${query}`, true);
    state.notes = pageContent(response);
    renderNotes();
}

async function loadTasks() {
    const query = new URLSearchParams({
        page: "0",
        size: "50",
        sort: "createdAt,desc"
    });
    appendIfPresent(query, "q", els.taskFilterForm.elements.q.value);
    appendIfPresent(query, "status", els.taskFilterForm.elements.status.value);
    appendIfPresent(query, "priority", els.taskFilterForm.elements.priority.value);
    appendIfPresent(query, "overdue", els.taskFilterForm.elements.overdue.value);
    const response = await apiGet(`${endpointByView.tasks}?${query}`, true);
    state.tasks = pageContent(response);
    renderTasks();
}

async function loadBudget() {
    const query = new URLSearchParams({
        page: "0",
        size: "50",
        sort: "transactionDate,desc"
    });
    const summaryQuery = new URLSearchParams();
    appendIfPresent(query, "q", els.budgetFilterForm.elements.q.value);
    appendIfPresent(query, "category", els.budgetFilterForm.elements.category.value);
    appendDateFilter(query, "dateFrom", els.budgetFilterForm.elements.dateFrom.value, false);
    appendDateFilter(query, "dateTo", els.budgetFilterForm.elements.dateTo.value, true);
    appendIfPresent(summaryQuery, "category", els.budgetFilterForm.elements.category.value);
    appendDateFilter(summaryQuery, "dateFrom", els.budgetFilterForm.elements.dateFrom.value, false);
    appendDateFilter(summaryQuery, "dateTo", els.budgetFilterForm.elements.dateTo.value, true);
    const summaryUrl = summaryQuery.toString()
        ? `${endpointByView.summary}?${summaryQuery}`
        : endpointByView.summary;
    const [transactionsResponse, summaryResponse] = await Promise.all([
        apiGet(`${endpointByView.transactions}?${query}`, true),
        apiGet(summaryUrl, true)
    ]);
    state.transactions = pageContent(transactionsResponse);
    state.summary = summaryResponse.data;
    renderBudgetSummary();
    renderTransactions();
}

async function loadBudgetComparison() {
    const month = els.monthlyBudgetForm.elements.month.value || new Date().toISOString().slice(0, 7);
    els.monthlyBudgetForm.elements.month.value = month;
    const response = await apiGet(`${endpointByView.monthlyBudgets}/comparison?month=${encodeURIComponent(month)}`, true);
    renderBudgetComparison(response.data || []);
}

async function apiGet(url, withUser = false) {
    return api(url, { method: "GET", withUser });
}

async function saveResource(url, id, payload, withUser = false) {
    const method = id ? "PUT" : "POST";
    const target = id ? `${url}/${id}` : url;
    await api(target, {
        method,
        withUser,
        body: JSON.stringify(payload)
    });
    showStatus(id ? "Ressource modifiee." : "Ressource creee ou retournee.", "success");
}

async function deleteResource(url, id, afterDelete, withUser = false) {
    if (!window.confirm(`Supprimer la ressource ${id} ?`)) {
        return;
    }
    await api(`${url}/${id}`, { method: "DELETE", withUser });
    showStatus("Ressource supprimee.", "success");
    await afterDelete();
}

async function deactivateUser(id) {
    if (!window.confirm(`Desactiver l'utilisateur ${id} ?`)) {
        return;
    }
    const response = await api(`${endpointByView.users}/${id}`, { method: "DELETE" });
    const deactivatedAt = response?.data?.deactivatedAt;
    showStatus(`Utilisateur ${id} desactive${deactivatedAt ? ` le ${formatDate(deactivatedAt)}` : ""}.`, "success");
    await loadUsers();
}

async function activateUser(id) {
    if (!window.confirm(`Reactiver l'utilisateur ${id} ?`)) {
        return;
    }
    await api(`${endpointByView.users}/${id}/activate`, { method: "PATCH" });
    showStatus(`Utilisateur ${id} reactive.`, "success");
    await loadUsers();
}

async function api(url, options = {}) {
    const headers = {
        Accept: "application/json",
        ...(options.body ? { "Content-Type": "application/json" } : {}),
        ...(options.withUser ? { "X-User-Id": String(state.userId) } : {})
    };

    const response = await fetch(url, {
        method: options.method || "GET",
        headers,
        body: options.body
    });

    if (response.status === 204) {
        return null;
    }

    const payload = await response.json().catch(() => null);
    if (!response.ok) {
        const message = payload?.message || `HTTP ${response.status}`;
        showStatus(message, "error");
        throw new Error(message);
    }

    return payload;
}

function renderUsers() {
    els.usersTable.innerHTML = state.users.map((user) => `
        <tr>
            <td>${escapeHtml(user.id)}</td>
            <td>${escapeHtml(user.email)}</td>
            <td>${escapeHtml(user.firstName)} ${escapeHtml(user.lastName)}</td>
            <td>
                <span class="badge ${user.active ? "done" : "high"}">${user.active ? "ACTIF" : "INACTIF"}</span>
                <div class="muted">${user.deactivatedAt ? formatDate(user.deactivatedAt) : ""}</div>
            </td>
            <td class="row-actions">
                <button type="button" class="table-action secondary" data-action="edit-user" data-id="${user.id}">Edit</button>
                ${user.active
                    ? `<button type="button" class="table-action danger" data-action="delete-user" data-id="${user.id}">Desactiver</button>`
                    : `<button type="button" class="table-action secondary" data-action="activate-user" data-id="${user.id}">Activer</button>`}
            </td>
        </tr>
    `).join("") || emptyRow(5);
}

function renderDashboard() {
    const dashboard = state.dashboard;
    if (!dashboard) {
        els.dashboardSummary.innerHTML = "";
        return;
    }
    const userName = `${dashboard.user.firstName} ${dashboard.user.lastName}`;
    els.dashboardSummary.innerHTML = `
        <div class="summary-item"><span>Utilisateur</span><strong>${escapeHtml(userName)}</strong></div>
        <div class="summary-item"><span>Notes</span><strong>${escapeHtml(dashboard.notesCount)}</strong></div>
        <div class="summary-item"><span>Tasks ouvertes</span><strong>${escapeHtml(dashboard.openTasksCount)}</strong></div>
        <div class="summary-item"><span>Tasks en retard</span><strong>${escapeHtml(dashboard.overdueTasksCount)}</strong></div>
        <div class="summary-item"><span>Balance</span><strong>${money(dashboard.budgetBalance)}</strong></div>
        <div class="summary-item"><span>Depenses mois</span><strong>${money(dashboard.monthExpenses)}</strong></div>
        <div class="summary-item"><span>Balance mois</span><strong>${money(dashboard.monthlyBalance)}</strong></div>
        <div class="summary-item"><span>Top depense</span><strong>${escapeHtml(dashboard.topExpenseCategory || "-")}</strong></div>
    `;
}

function renderNotes() {
    els.notesTable.innerHTML = state.notes.map((note) => `
        <tr>
            <td>${escapeHtml(note.id)}</td>
            <td>
                <strong>${escapeHtml(note.title)}</strong>
                <div class="muted">${escapeHtml(truncate(note.content, 90))}</div>
                <div>${(note.tags || []).map((tag) => `<span class="badge">${escapeHtml(tag)}</span>`).join(" ")}</div>
            </td>
            <td>${formatDate(note.updatedAt)}<div class="muted">${note.favorite ? "Favori" : ""} ${note.archived ? "Archive" : ""}</div></td>
            <td class="row-actions">
                <button type="button" class="table-action secondary" data-action="edit-note" data-id="${note.id}">Edit</button>
                <button type="button" class="table-action danger" data-action="delete-note" data-id="${note.id}">Delete</button>
            </td>
        </tr>
    `).join("") || emptyRow(4);
}

function renderTasks() {
    els.tasksTable.innerHTML = state.tasks.map((task) => `
        <tr>
            <td>${escapeHtml(task.id)}</td>
            <td>
                <strong>${escapeHtml(task.title)}</strong>
                <div class="muted">${escapeHtml(truncate(task.description || "", 80))}</div>
                <div class="muted">Due: ${formatDate(task.dueDate)} | Reminder: ${formatDate(task.reminderAt)}</div>
                <div class="muted">Parent: ${escapeHtml(task.parentTaskId || "-")} | Recurrence: ${escapeHtml(task.recurrenceType || "NONE")}</div>
            </td>
            <td><span class="badge ${task.status === "DONE" ? "done" : ""}">${escapeHtml(task.status)}</span></td>
            <td><span class="badge ${priorityClass(task.priority)}">${escapeHtml(task.priority)}</span></td>
            <td class="row-actions">
                <button type="button" class="table-action secondary" data-action="edit-task" data-id="${task.id}">Edit</button>
                <button type="button" class="table-action danger" data-action="delete-task" data-id="${task.id}">Delete</button>
            </td>
        </tr>
    `).join("") || emptyRow(5);
}

function renderBudgetComparison(comparisons) {
    els.budgetComparison.innerHTML = comparisons.map((item) => `
        <div class="summary-item">
            <span>${escapeHtml(item.category)} - ${escapeHtml(item.month)}</span>
            <strong>${money(item.actualAmount)} / ${money(item.plannedAmount)}</strong>
            <div class="muted">Reste: ${money(item.remainingAmount)}</div>
        </div>
    `).join("") || `<p class="muted">Aucun budget mensuel pour ce mois.</p>`;
}

function renderBudgetSummary() {
    const summary = state.summary || {
        totalIncome: 0,
        totalExpenses: 0,
        balance: 0,
        totalsByCategory: {}
    };

    els.budgetSummary.innerHTML = `
        <div class="summary-item"><span>Income</span><strong>${money(summary.totalIncome)}</strong></div>
        <div class="summary-item"><span>Expenses</span><strong>${money(summary.totalExpenses)}</strong></div>
        <div class="summary-item"><span>Balance</span><strong>${money(summary.balance)}</strong></div>
        <div class="summary-item"><span>User</span><strong>${escapeHtml(state.userId)}</strong></div>
    `;
}

function renderTransactions() {
    els.transactionsTable.innerHTML = state.transactions.map((transaction) => `
        <tr>
            <td>${escapeHtml(transaction.id)}</td>
            <td>
                <strong>${escapeHtml(transaction.label)}</strong>
                <div class="muted">${formatDate(transaction.transactionDate)}</div>
            </td>
            <td><span class="badge ${transaction.category === "INCOME" ? "income" : "expense"}">${escapeHtml(transaction.category)}</span></td>
            <td>${money(transaction.amount)}</td>
            <td class="row-actions">
                <button type="button" class="table-action secondary" data-action="edit-transaction" data-id="${transaction.id}">Edit</button>
                <button type="button" class="table-action danger" data-action="delete-transaction" data-id="${transaction.id}">Delete</button>
            </td>
        </tr>
    `).join("") || emptyRow(5);
}

function editUser(id) {
    const user = state.users.find((item) => item.id === id);
    if (!user) return;
    setFormValues(els.userForm, user);
    document.querySelector("#user-form-title").textContent = `Modifier user #${id}`;
}

function editNote(id) {
    const note = state.notes.find((item) => item.id === id);
    if (!note) return;
    setFormValues(els.noteForm, note);
    document.querySelector("#note-form-title").textContent = `Modifier note #${id}`;
}

function editTask(id) {
    const task = state.tasks.find((item) => item.id === id);
    if (!task) return;
    setFormValues(els.taskForm, {
        ...task,
        dueDate: toLocalInputValue(task.dueDate),
        reminderAt: toLocalInputValue(task.reminderAt),
        parentTaskId: task.parentTaskId || ""
    });
    document.querySelector("#task-form-title").textContent = `Modifier task #${id}`;
}

function editTransaction(id) {
    const transaction = state.transactions.find((item) => item.id === id);
    if (!transaction) return;
    setFormValues(els.transactionForm, {
        ...transaction,
        transactionDate: toLocalInputValue(transaction.transactionDate)
    });
    document.querySelector("#transaction-form-title").textContent = `Modifier transaction #${id}`;
}

function resetUserForm() {
    els.userForm.reset();
    els.userForm.elements.id.value = "";
    document.querySelector("#user-form-title").textContent = "Nouvel utilisateur";
}

function resetNoteForm() {
    els.noteForm.reset();
    els.noteForm.elements.id.value = "";
    els.noteForm.elements.favorite.value = "false";
    els.noteForm.elements.archived.value = "false";
    document.querySelector("#note-form-title").textContent = "Nouvelle note";
}

function resetTaskForm() {
    els.taskForm.reset();
    els.taskForm.elements.id.value = "";
    els.taskForm.elements.priority.value = "MEDIUM";
    els.taskForm.elements.status.value = "TODO";
    els.taskForm.elements.recurrenceType.value = "NONE";
    document.querySelector("#task-form-title").textContent = "Nouvelle task";
}

function resetTransactionForm() {
    els.transactionForm.reset();
    els.transactionForm.elements.id.value = "";
    document.querySelector("#transaction-form-title").textContent = "Nouvelle transaction";
}

function formPayload(form) {
    return Object.fromEntries(new FormData(form).entries());
}

function notePayload() {
    const formData = new FormData(els.noteForm);
    return {
        id: formData.get("id"),
        title: formData.get("title"),
        content: formData.get("content"),
        tags: formData.getAll("tags"),
        favorite: formData.get("favorite") === "true",
        archived: formData.get("archived") === "true"
    };
}

function setFormValues(form, values) {
    Object.entries(values).forEach(([key, value]) => {
        if (form.elements[key]) {
            form.elements[key].value = value ?? "";
        }
    });
}

function exportTransactions() {
    const query = new URLSearchParams();
    appendIfPresent(query, "category", els.budgetFilterForm.elements.category.value);
    appendDateFilter(query, "dateFrom", els.budgetFilterForm.elements.dateFrom.value, false);
    appendDateFilter(query, "dateTo", els.budgetFilterForm.elements.dateTo.value, true);
    window.open(`${endpointByView.transactions}/export.csv?${query}`, "_blank");
}

function pageContent(response) {
    return response?.data?.content || [];
}

function appendIfPresent(query, key, value) {
    if (value != null && String(value).trim() !== "") {
        query.set(key, String(value).trim());
    }
}

function appendDateFilter(query, key, value, endOfDay) {
    if (!value) {
        return;
    }
    const suffix = endOfDay ? "T23:59:59.999" : "T00:00:00.000";
    query.set(key, new Date(`${value}${suffix}`).toISOString());
}

function updateUserLabel() {
    const dashboardUser = state.dashboard?.user;
    const label = dashboardUser
        ? `${dashboardUser.firstName} ${dashboardUser.lastName}`
        : `Utilisateur #${state.userId}`;
    els.currentUserLabel.textContent = `Donnees de ${label}`;
}

function toInstant(value) {
    if (!value) {
        return null;
    }
    return new Date(value).toISOString();
}

function toLocalInputValue(value) {
    if (!value) {
        return "";
    }
    const date = new Date(value);
    const offset = date.getTimezoneOffset();
    const local = new Date(date.getTime() - offset * 60_000);
    return local.toISOString().slice(0, 16);
}

function showStatus(message, type = "") {
    els.status.textContent = message;
    els.status.className = `status-panel ${type}`.trim();
}

function emptyRow(columns) {
    return `<tr><td colspan="${columns}" class="muted">Aucune donnee.</td></tr>`;
}

function truncate(value, max) {
    return value.length > max ? `${value.slice(0, max - 3)}...` : value;
}

function formatDate(value) {
    if (!value) {
        return "-";
    }
    return new Intl.DateTimeFormat("fr-FR", {
        dateStyle: "short",
        timeStyle: "short"
    }).format(new Date(value));
}

function money(value) {
    return new Intl.NumberFormat("fr-FR", {
        style: "currency",
        currency: "EUR"
    }).format(Number(value || 0));
}

function priorityClass(priority) {
    if (priority === "HIGH") return "high";
    if (priority === "MEDIUM") return "medium";
    return "";
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}
