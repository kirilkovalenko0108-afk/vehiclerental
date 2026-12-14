const apiUrl = "/api/VehicleRental";
const form = document.querySelector("#session-form");
const rows = document.querySelector("#sessions-body");
const emptyState = document.querySelector("#empty-state");
const notice = document.querySelector("#notice");
const sessionIdInput = document.querySelector("#session-id");
const submitButton = document.querySelector("#submit-button");
const cancelButton = document.querySelector("#cancel-edit");
let editingId = null;

function showNotice(message, isError = false) {
    notice.textContent = message;
    notice.className = isError ? "notice error" : "notice success";
    notice.hidden = false;
}

async function responseMessage(response) {
    const body = await response.json();
    return body.message || "Сталася помилка під час обробки запиту.";
}

async function loadSessions() {
    try {
        const response = await fetch(apiUrl);
        if (!response.ok) {
            throw new Error("Не вдалося завантажити сеанси.");
        }
        const sessions = await response.json();
        rows.replaceChildren();
        emptyState.hidden = sessions.length !== 0;
        sessions.forEach(addSessionRow);
    } catch (error) {
        showNotice(error.message, true);
    }
}

function addSessionRow(session) {
    const row = document.createElement("tr");
    [session.sessionId, session.startLocation, session.endLocation, session.durationMinutes]
        .forEach((value) => {
            const cell = document.createElement("td");
            cell.textContent = value;
            row.append(cell);
        });

    const actions = document.createElement("td");
    const editButton = document.createElement("button");
    editButton.type = "button";
    editButton.textContent = "Виправити";
    editButton.addEventListener("click", () => beginEdit(session));
    const deleteButton = document.createElement("button");
    deleteButton.type = "button";
    deleteButton.className = "delete-button";
    deleteButton.textContent = "Видалити";
    deleteButton.addEventListener("click", () => deleteSession(session.sessionId));
    actions.append(editButton, deleteButton);
    row.append(actions);
    rows.append(row);
}

function beginEdit(session) {
    editingId = session.sessionId;
    sessionIdInput.value = session.sessionId;
    sessionIdInput.readOnly = true;
    form.elements.startLocation.value = session.startLocation;
    form.elements.endLocation.value = session.endLocation;
    form.elements.durationMinutes.value = session.durationMinutes;
    submitButton.textContent = "Зберегти виправлення";
    cancelButton.hidden = false;
    document.querySelector("#form-title").textContent = "Виправити сеанс";
    sessionIdInput.focus();
}

function cancelEdit() {
    editingId = null;
    sessionIdInput.readOnly = false;
    form.reset();
    submitButton.textContent = "Додати сеанс";
    cancelButton.hidden = true;
    document.querySelector("#form-title").textContent = "Додати сеанс";
}

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const session = {
        sessionId: sessionIdInput.value,
        startLocation: form.elements.startLocation.value,
        endLocation: form.elements.endLocation.value,
        durationMinutes: Number(form.elements.durationMinutes.value)
    };
    const method = editingId === null ? "POST" : "PUT";
    const url = editingId === null ? apiUrl : `${apiUrl}/${encodeURIComponent(editingId)}`;

    try {
        const response = await fetch(url, {
            method,
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify(session)
        });
        const message = await responseMessage(response);
        if (!response.ok) {
            showNotice(message, true);
            return;
        }
        showNotice(message);
        cancelEdit();
        await loadSessions();
    } catch (error) {
        showNotice(error.message, true);
    }
});

async function deleteSession(sessionId) {
    try {
        const response = await fetch(`${apiUrl}/${encodeURIComponent(sessionId)}`, {method: "DELETE"});
        const message = await responseMessage(response);
        showNotice(message, !response.ok);
        if (response.ok) {
            await loadSessions();
        }
    } catch (error) {
        showNotice(error.message, true);
    }
}

cancelButton.addEventListener("click", cancelEdit);
loadSessions();
