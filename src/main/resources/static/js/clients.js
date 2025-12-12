let selectedClientId = null;
let selectedContactId = null;
let selectedTaskId = null;
let notificationsClient = null;

let subscriptionsCache = [];
let clientsCache = [];
let contactsCache = [];
let tasksCache = [];

let clientFormMode = "create";
let contactFormMode = "create";
let taskFormMode = "create";

let notificationsLog = [];
let notificationsPanelOpen = false;

function initCrmUi() {
    const saveClientBtn = document.getElementById("saveClientBtn");
    const clearClientBtn = document.getElementById("clearClientBtn");
    const clientSearchBtn = document.getElementById("clientSearchBtn");

    const addContactBtn = document.getElementById("addContactBtn");
    const clearContactBtn = document.getElementById("clearContactBtn");
    const deleteContactBtn = document.getElementById("deleteContactBtn");

    const addTaskBtn = document.getElementById("addTaskBtn");
    const clearTaskBtn = document.getElementById("clearTaskBtn");
    const deleteTaskBtn = document.getElementById("deleteTaskBtn");

    const contactSearchBtn = document.getElementById("contactSearchBtn");
    const notificationBadge = document.getElementById("notificationCount");
    const notificationsCloseBtn = document.getElementById("notificationsCloseBtn");
    const markAllReadBtn = document.getElementById("markAllReadBtn");

    if (saveClientBtn) saveClientBtn.onclick = saveClient;
    if (clearClientBtn) clearClientBtn.onclick = resetClientForm;

    if (clientSearchBtn) {
        clientSearchBtn.onclick = function () {
            const q = document.getElementById("clientSearchInput").value;
            loadClients(q);
        };
    }

    if (addContactBtn) addContactBtn.onclick = saveContact;
    if (clearContactBtn) clearContactBtn.onclick = resetContactForm;
    if (deleteContactBtn) deleteContactBtn.onclick = deleteContact;

    if (addTaskBtn) addTaskBtn.onclick = saveTask;
    if (clearTaskBtn) clearTaskBtn.onclick = resetTaskForm;
    if (deleteTaskBtn) deleteTaskBtn.onclick = deleteTask;

    if (contactSearchBtn) {
        contactSearchBtn.onclick = function () {
            const q = document.getElementById("contactSearchInput").value;
            loadContacts(q);
        };
    }

    if (notificationBadge) {
        notificationBadge.addEventListener("click", function () {
            toggleNotificationsPanel();
        });
    }

    if (notificationsCloseBtn) {
        notificationsCloseBtn.addEventListener("click", function () {
            notificationsPanelOpen = false;
            const panel = document.getElementById("notificationsPanel");
            if (panel) {
                panel.classList.add("d-none");
            }
        });
    }

    if (markAllReadBtn) {
        markAllReadBtn.addEventListener("click", function () {
            markNotificationsRead();
            const badge = document.getElementById("notificationCount");
            if (badge) {
                badge.textContent = "0";
            }
        });
    }

    setClientFormMode("create");
    setContactFormMode("create");
    setTaskFormMode("create");

    loadSubscriptions()
        .then(function () {
            loadClients();
        })
        .catch(function (err) {
            console.error("initCrmUi loadSubscriptions error:", err);
            loadClients();
        });
    loadUnreadNotificationsCount();
}

function connectNotifications() {
    const body = document.body;
    const username = body.dataset.username;
    if (!username) {
        return;
    }
    const socket = new SockJS("/ws");
    notificationsClient = Stomp.over(socket);
    notificationsClient.debug = null;
    notificationsClient.connect({}, function () {
        notificationsClient.subscribe("/topic/notifications/" + username, function (message) {
            const payload = JSON.parse(message.body);
            handleNotification(payload);
        });
    });
}

function handleNotification(payload) {
    const badge = document.getElementById("notificationCount");
    if (badge) {
        const current = parseInt(badge.textContent || "0", 10);
        badge.textContent = current + 1;
    }

    notificationsLog.unshift(payload);
    if (notificationsLog.length > 50) {
        notificationsLog.pop();
    }

    if (notificationsPanelOpen) {
        renderNotificationsPanel();
    }

    const text = (payload.message) || (payload.event ? ("Event: " + payload.event) : "New notification");

    showNotificationToast(text);
    console.log("Notification:", payload);
}

function showNotificationToast(text) {
    const container = document.getElementById("notificationsToastContainer");
    if (!container) return;

    const toast = document.createElement("div");
    toast.className = "notification-toast";

    const title = document.createElement("div");
    title.className = "notification-toast-title";
    title.textContent = "Notification";

    const body = document.createElement("p");
    body.className = "notification-toast-body";
    body.textContent = text;

    toast.appendChild(title);
    toast.appendChild(body);
    container.appendChild(toast);

    setTimeout(function () {
        if (toast.parentNode === container) {
            container.removeChild(toast);
        }
    }, 5000);
}

function loadUnreadNotificationsCount() {
    fetch("/api/notifications/unread-count")
        .then(function (r) {
            if (!r.ok) {
                throw new Error("Failed to load unread count: " + r.status);
            }
            return r.json();
        })
        .then(function (count) {
            const badge = document.getElementById("notificationCount");
            if (badge) {
                badge.textContent = String(count || 0);
            }
        })
        .catch(function (err) {
            console.error("loadUnreadNotificationsCount error:", err);
        });
}

function toggleNotificationsPanel() {
    const panel = document.getElementById("notificationsPanel");
    if (!panel) return;

    notificationsPanelOpen = !notificationsPanelOpen;
    if (notificationsPanelOpen) {
        panel.classList.remove("d-none");
        loadNotificationsFromServer();
        markNotificationsRead();
    } else {
        panel.classList.add("d-none");
    }
}

function loadNotificationsFromServer() {
    fetch("/api/notifications")
        .then(function (r) {
            if (!r.ok) {
                throw new Error("Failed to load notifications: " + r.status);
            }
            return r.json();
        })
        .then(function (data) {
            notificationsLog = Array.isArray(data) ? data : [];
            renderNotificationsPanel();
            const badge = document.getElementById("notificationCount");
            if (badge) {
                badge.textContent = "0";
            }
        })
        .catch(function (err) {
            console.error("loadNotificationsFromServer error:", err);
        });
}

function renderNotificationsPanel() {
    const listEl = document.getElementById("notificationsList");
    if (!listEl) return;

    listEl.innerHTML = "";

    if (!notificationsLog || notificationsLog.length === 0) {
        const empty = document.createElement("div");
        empty.className = "text-muted small";
        empty.textContent = "No notifications yet";
        listEl.appendChild(empty);
        return;
    }

    notificationsLog.forEach(function (n) {
        const item = document.createElement("div");
        item.className = "notification-item";

        const title = document.createElement("div");
        title.className = "notification-item-title";
        title.textContent = n.message || (n.event ? ("Event: " + n.event) : "Notification");
        item.appendChild(title);

        const meta = document.createElement("div");
        meta.className = "notification-item-meta";
        const dateStr = n.createdAt ? n.createdAt.replace("T", " ").substring(0, 16) : "";
        const typeStr = n.type || "";
        meta.textContent = [dateStr, typeStr, n.targetId != null ? ("#" + n.targetId) : ""]
            .filter(Boolean)
            .join(" • ");
        item.appendChild(meta);

        listEl.appendChild(item);
    });
}

function markNotificationsRead() {
    fetch("/api/notifications/mark-read", {
        method: "POST"
    }).catch(function (err) {
        console.error("markNotificationsRead error:", err);
    });
}

function loadSubscriptions() {
    return fetch("/api/subscriptions")
        .then(function (r) {
            if (!r.ok) {
                throw new Error("Failed to load subscriptions: " + r.status);
            }
            return r.json();
        })
        .then(function (data) {
            subscriptionsCache = Array.isArray(data) ? data : [];
            return subscriptionsCache;
        })
        .catch(function (err) {
            console.error("loadSubscriptions error:", err);
            subscriptionsCache = [];
            throw err;
        });
}

function findSubscriptionId(type, targetId) {
    const sub = subscriptionsCache.find(function (s) {
        const sType =
            s.type !== undefined
                ? s.type
                : s.subscriptionType;

        const sTargetId =
            s.targetId !== undefined && s.targetId !== null
                ? s.targetId
                : (s.target && s.target.id);

        return sType === type && Number(sTargetId) === Number(targetId);
    });

    return sub ? sub.id : null;
}

function normalizeClientsResponse(data) {
    if (Array.isArray(data)) {
        return data;
    }
    if (Array.isArray(data.content)) {
        return data.content;
    }
    if (data._embedded && Array.isArray(data._embedded.clients)) {
        return data._embedded.clients;
    }
    return [];
}

function setClientFormMode(mode) {
    clientFormMode = mode;
    const title = document.getElementById("clientFormTitle");
    const btn = document.getElementById("saveClientBtn");
    if (mode === "edit") {
        if (title) title.textContent = "Update client";
        if (btn) btn.textContent = "Update client";
    } else {
        if (title) title.textContent = "Create client";
        if (btn) btn.textContent = "Create client";
    }
}

function setContactFormMode(mode) {
    contactFormMode = mode;
    const title = document.getElementById("contactFormTitle");
    const btn = document.getElementById("addContactBtn");
    if (mode === "edit") {
        if (title) title.textContent = "Update contact";
        if (btn) btn.textContent = "Update contact";
    } else {
        if (title) title.textContent = "Add contact";
        if (btn) btn.textContent = "Add contact";
    }
}

function setTaskFormMode(mode) {
    taskFormMode = mode;
    const title = document.getElementById("taskFormTitle");
    const btn = document.getElementById("addTaskBtn");
    if (mode === "edit") {
        if (title) title.textContent = "Update task";
        if (btn) btn.textContent = "Update task";
    } else {
        if (title) title.textContent = "Add task";
        if (btn) btn.textContent = "Add task";
    }
}

function loadClients(query) {
    let url = "/api/clients";
    if (query && query.trim() !== "") {
        url = "/api/clients/search?query=" + encodeURIComponent(query.trim());
    }

    fetch(url)
        .then(function (r) {
            if (!r.ok) {
                throw new Error("Failed: " + r.status);
            }
            return r.json();
        })
        .then(function (data) {
            const clients = normalizeClientsResponse(data);
            clientsCache = clients;

            const list = document.getElementById("clientsList");
            list.innerHTML = "";

            if (clients.length === 0) {
                const contactsList = document.getElementById("contactsList");
                const tasksList = document.getElementById("tasksList");
                const contactsCount = document.getElementById("contactsCount");
                const tasksCount = document.getElementById("tasksCount");
                const taskContactSelect = document.getElementById("taskContactSelect");

                if (contactsList) contactsList.textContent = "No clients, create one";
                if (tasksList) tasksList.textContent = "No clients, create one";
                if (contactsCount) contactsCount.textContent = "0";
                if (tasksCount) tasksCount.textContent = "0";
                if (taskContactSelect) {
                    taskContactSelect.innerHTML = "<option value=\"\">Select contact</option>";
                }

                selectedClientId = null;
                selectedContactId = null;
                selectedTaskId = null;
                resetClientForm();
                resetContactForm();
                resetTaskForm();
                return;
            }

            clients.forEach(function (client) {
                const row = document.createElement("div");
                row.className =
                    "d-flex justify-content-between align-items-center mb-1 client-item" +
                    (Number(client.id) === Number(selectedClientId) ? " active" : "");
                row.dataset.id = client.id;

                const label = document.createElement("div");
                label.textContent = client.companyName;
                label.className = "flex-grow-1";
                label.addEventListener("click", function () {
                    selectClient(client.id);
                });

                const actions = document.createElement("div");
                actions.className = "d-flex gap-1";

                const editBtn = document.createElement("button");
                editBtn.type = "button";
                editBtn.className = "btn btn-outline-secondary btn-sm";
                editBtn.textContent = "Edit";
                editBtn.addEventListener("click", function (e) {
                    e.stopPropagation();
                    selectClient(client.id);
                });
                actions.appendChild(editBtn);

                const subBtn = document.createElement("button");
                subBtn.type = "button";
                subBtn.className = "btn btn-outline-secondary btn-sm";
                const existingSubId = findSubscriptionId("CLIENT", client.id);
                if (existingSubId) {
                    subBtn.textContent = "Unsubscribe";
                    subBtn.dataset.subscriptionId = existingSubId;
                } else {
                    subBtn.textContent = "Subscribe";
                }

                subBtn.addEventListener("click", function (e) {
                    e.stopPropagation();
                    const currentSubId = subBtn.dataset.subscriptionId;

                    if (currentSubId) {
                        fetch("/api/subscriptions/" + currentSubId, {
                            method: "DELETE"
                        })
                            .then(function (r) {
                                if (!r.ok && r.status !== 204) {
                                    throw new Error("Failed: " + r.status);
                                }
                                subscriptionsCache = subscriptionsCache.filter(function (s) {
                                    return Number(s.id) !== Number(currentSubId);
                                });
                                delete subBtn.dataset.subscriptionId;
                                subBtn.textContent = "Subscribe";
                            })
                            .catch(function (err) {
                                console.error("unsubscribe client error:", err);
                                alert("Failed to unsubscribe from client");
                            });
                    } else {
                        fetch("/api/subscriptions/clients/" + client.id, {
                            method: "POST"
                        })
                            .then(function (r) {
                                if (!r.ok) {
                                    throw new Error("Failed: " + r.status);
                                }
                                return r.json();
                            })
                            .then(function (sub) {
                                subscriptionsCache.push(sub);
                                subBtn.dataset.subscriptionId = sub.id;
                                subBtn.textContent = "Unsubscribe";
                            })
                            .catch(function (err) {
                                console.error("subscribe client error:", err);
                                alert("Failed to subscribe to client");
                            });
                    }
                });
                actions.appendChild(subBtn);

                const delBtn = document.createElement("button");
                delBtn.type = "button";
                delBtn.className = "btn btn-outline-danger btn-sm";
                delBtn.textContent = "Del";
                delBtn.addEventListener("click", function (e) {
                    e.stopPropagation();
                    selectedClientId = client.id;
                    deleteClient();
                });
                actions.appendChild(delBtn);

                row.appendChild(label);
                row.appendChild(actions);
                list.appendChild(row);
            });

            if (!selectedClientId && clients.length > 0) {
                selectClient(clients[0].id);
            } else if (selectedClientId) {
                selectClient(selectedClientId);
            }
        })
        .catch(function (err) {
            console.error("loadClients error:", err);
        });
}

function selectClient(clientId) {
    selectedClientId = clientId;
    selectedContactId = null;
    selectedTaskId = null;

    document.querySelectorAll(".client-item")
        .forEach(function (el) {
            el.classList.toggle("active", Number(el.dataset.id) === Number(clientId));
        });

    const client = clientsCache.find(function (c) {
        return Number(c.id) === Number(clientId);
    });
    if (client) {
        const companyInput = document.getElementById("clientCompanyInput");
        const industryInput = document.getElementById("clientIndustryInput");
        const addressInput = document.getElementById("clientAddressInput");

        if (companyInput) companyInput.value = client.companyName || "";
        if (industryInput) industryInput.value = client.industry || "";
        if (addressInput) addressInput.value = client.address || "";
    }

    setClientFormMode("edit");
    resetContactForm();
    resetTaskForm();
    loadContacts();
    loadTasks();
}

function resetClientForm() {
    const companyInput = document.getElementById("clientCompanyInput");
    const industryInput = document.getElementById("clientIndustryInput");
    const addressInput = document.getElementById("clientAddressInput");

    if (companyInput) companyInput.value = "";
    if (industryInput) industryInput.value = "";
    if (addressInput) addressInput.value = "";

    setClientFormMode("create");
}

function saveClient() {
    const companyInput = document.getElementById("clientCompanyInput");
    const industryInput = document.getElementById("clientIndustryInput");
    const addressInput = document.getElementById("clientAddressInput");

    const company = companyInput ? companyInput.value.trim() : "";
    const industry = industryInput ? industryInput.value.trim() : "";
    const address = addressInput ? addressInput.value.trim() : "";

    if (!company) {
        alert("Company name is required");
        return;
    }

    const payload = {
        companyName: company,
        industry: industry,
        address: address
    };

    const isUpdate = (clientFormMode === "edit" && selectedClientId);
    const url = isUpdate ? ("/api/clients/" + selectedClientId) : "/api/clients";
    const method = isUpdate ? "PUT" : "POST";

    fetch(url, {
        method: method,
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(payload)
    })
        .then(function (r) {
            if (!r.ok) {
                throw new Error("Failed: " + r.status);
            }
            return r.json();
        })
        .then(function (saved) {
            selectedClientId = saved.id;
            setClientFormMode("edit");
            loadClients();
        })
        .catch(function (err) {
            console.error("saveClient error:", err);
            alert("Failed to save client");
        });
}

function deleteClient() {
    if (!selectedClientId) {
        alert("Select client first");
        return;
    }
    if (!confirm("Delete selected client and all related contacts/tasks?")) {
        return;
    }

    fetch("/api/clients/" + selectedClientId, {
        method: "DELETE"
    })
        .then(function (r) {
            if (!r.ok && r.status !== 204) {
                throw new Error("Failed: " + r.status);
            }
            selectedClientId = null;
            selectedContactId = null;
            selectedTaskId = null;
            resetClientForm();
            resetContactForm();
            resetTaskForm();
            loadClients();
        })
        .catch(function (err) {
            console.error("deleteClient error:", err);
            alert("Failed to delete client");
        });
}

function resetContactForm() {
    const fn = document.getElementById("contactFirstNameInput");
    const ln = document.getElementById("contactLastNameInput");
    const em = document.getElementById("contactEmailInput");
    const ph = document.getElementById("contactPhoneInput");

    if (fn) fn.value = "";
    if (ln) ln.value = "";
    if (em) em.value = "";
    if (ph) ph.value = "";

    selectedContactId = null;
    setContactFormMode("create");

    document.querySelectorAll(".contact-item")
        .forEach(function (el) {
            el.classList.remove("active");
        });
}

function selectContact(contactId) {
    selectedContactId = contactId;

    document.querySelectorAll(".contact-item")
        .forEach(function (el) {
            el.classList.toggle("active", Number(el.dataset.id) === Number(contactId));
        });

    const c = contactsCache.find(function (x) {
        return Number(x.id) === Number(contactId);
    });
    if (!c) {
        return;
    }

    const fn = document.getElementById("contactFirstNameInput");
    const ln = document.getElementById("contactLastNameInput");
    const em = document.getElementById("contactEmailInput");
    const ph = document.getElementById("contactPhoneInput");

    if (fn) fn.value = c.firstName || "";
    if (ln) ln.value = c.lastName || "";
    if (em) em.value = c.email || "";
    if (ph) ph.value = c.phone || "";

    setContactFormMode("edit");
}

function loadContacts(query) {
    if (!selectedClientId) {
        return;
    }

    let url = "/api/contacts?clientId=" + selectedClientId;
    if (query && query.trim() !== "") {
        url = "/api/contacts/search?clientId=" + selectedClientId +
            "&query=" + encodeURIComponent(query.trim());
    }

    fetch(url)
        .then(function (r) {
            if (!r.ok) {
                console.error("loadContacts HTTP error:", r.status);
                return [];
            }
            return r.json();
        })
        .then(function (data) {
            contactsCache = data || [];

            const list = document.getElementById("contactsList");
            const select = document.getElementById("taskContactSelect");
            if (list) list.innerHTML = "";
            if (select) select.innerHTML = "<option value=\"\">Select contact</option>";

            contactsCache.forEach(function (c) {
                if (list) {
                    const row = document.createElement("div");
                    row.className =
                        "d-flex justify-content-between align-items-center mb-1 contact-item";
                    row.dataset.id = c.id;

                    const label = document.createElement("div");
                    label.className = "flex-grow-1";
                    label.textContent = c.firstName + " " + c.lastName + " (" + (c.email || "") + ")";
                    label.addEventListener("click", function () {
                        selectContact(c.id);
                    });

                    const actions = document.createElement("div");
                    actions.className = "d-flex gap-1";

                    const editBtn = document.createElement("button");
                    editBtn.type = "button";
                    editBtn.className = "btn btn-outline-secondary btn-sm";
                    editBtn.textContent = "Edit";
                    editBtn.addEventListener("click", function (e) {
                        e.stopPropagation();
                        selectContact(c.id);
                    });
                    actions.appendChild(editBtn);

                    const delBtn = document.createElement("button");
                    delBtn.type = "button";
                    delBtn.className = "btn btn-outline-danger btn-sm";
                    delBtn.textContent = "Del";
                    delBtn.addEventListener("click", function (e) {
                        e.stopPropagation();
                        selectedContactId = c.id;
                        deleteContact();
                    });
                    actions.appendChild(delBtn);

                    row.appendChild(label);
                    row.appendChild(actions);
                    list.appendChild(row);
                }

                if (select) {
                    const opt = document.createElement("option");
                    opt.value = c.id;
                    opt.textContent = c.firstName + " " + c.lastName;
                    select.appendChild(opt);
                }
            });

            const contactsCount = document.getElementById("contactsCount");
            if (contactsCount) contactsCount.textContent = contactsCache.length.toString();
            if (contactsCache.length === 0 && list) {
                list.textContent = "No contacts yet";
            }
        })
        .catch(function (err) {
            console.error("loadContacts error:", err);
        });
}

function saveContact() {
    const firstNameEl = document.getElementById("contactFirstNameInput");
    const lastNameEl = document.getElementById("contactLastNameInput");
    const emailEl = document.getElementById("contactEmailInput");
    const phoneEl = document.getElementById("contactPhoneInput");

    const firstName = firstNameEl ? firstNameEl.value.trim() : "";
    const lastName = lastNameEl ? lastNameEl.value.trim() : "";
    const email = emailEl ? emailEl.value.trim() : "";
    const phone = phoneEl ? phoneEl.value.trim() : "";

    if (!firstName || !lastName) {
        alert("First and last name are required");
        return;
    }
    if (!selectedClientId) {
        alert("Select client first");
        return;
    }

    const payload = {firstName: firstName, lastName: lastName, email: email, phone: phone};
    const isUpdate = (contactFormMode === "edit" && selectedContactId);

    const url = isUpdate
        ? ("/api/contacts/" + selectedContactId)
        : ("/api/contacts/client/" + selectedClientId);

    const method = isUpdate ? "PUT" : "POST";

    fetch(url, {
        method: method,
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(payload)
    })
        .then(function (r) {
            if (!r.ok) {
                throw new Error("Failed: " + r.status);
            }
            return r.json();
        })
        .then(function (saved) {
            selectedContactId = saved.id;
            setContactFormMode("edit");
            loadContacts();
        })
        .catch(function (err) {
            console.error("saveContact error:", err);
            alert("Failed to save contact");
        });
}

function deleteContact() {
    if (!selectedContactId) {
        alert("Select contact first");
        return;
    }

    if (!confirm("Delete selected contact and related tasks?")) {
        return;
    }

    fetch("/api/contacts/" + selectedContactId, {
        method: "DELETE"
    })
        .then(function (r) {
            if (!r.ok && r.status !== 204) {
                throw new Error("Failed: " + r.status);
            }
            selectedContactId = null;
            resetContactForm();
            loadContacts();
            loadTasks();
        })
        .catch(function (err) {
            console.error("deleteContact error:", err);
            alert("Failed to delete contact");
        });
}

function resetTaskForm() {
    const desc = document.getElementById("taskDescriptionInput");
    const due = document.getElementById("taskDueDateInput");
    const statusSel = document.getElementById("taskStatusSelect");

    if (desc) desc.value = "";
    if (due) due.value = "";
    if (statusSel && statusSel.options.length > 0) {
        statusSel.value = statusSel.options[0].value;
    }

    selectedTaskId = null;
    setTaskFormMode("create");

    const rows = document.querySelectorAll(".task-item-row");
    rows.forEach(function (row) {
        row.classList.remove("active");
    });
}

function selectTask(taskId) {
    selectedTaskId = taskId;

    const rows = document.querySelectorAll(".task-item-row");
    rows.forEach(function (row) {
        row.classList.toggle("active", Number(row.dataset.id) === Number(taskId));
    });

    const t = tasksCache.find(function (x) {
        return Number(x.id) === Number(taskId);
    });
    if (!t) return;

    const desc = document.getElementById("taskDescriptionInput");
    const due = document.getElementById("taskDueDateInput");
    const statusSel = document.getElementById("taskStatusSelect");
    const contactSelect = document.getElementById("taskContactSelect");

    if (desc) desc.value = t.description || "";
    if (due && t.dueDate) {
        due.value = t.dueDate.substring(0, 16);
    }
    if (statusSel && t.status) {
        statusSel.value = t.status;
    }
    if (contactSelect && t.contactId) {
        contactSelect.value = t.contactId;
    }

    setTaskFormMode("edit");
}

function loadTasks() {
    if (!selectedClientId) {
        return;
    }

    fetch("/api/tasks?clientId=" + selectedClientId)
        .then(function (r) {
            if (!r.ok) {
                console.error("loadTasks HTTP error:", r.status);
                return [];
            }
            return r.json();
        })
        .then(function (data) {
            tasksCache = data || [];

            const list = document.getElementById("tasksList");
            if (!list) return;

            list.innerHTML = "";

            if (!tasksCache || tasksCache.length === 0) {
                list.classList.add("small-muted");
                list.textContent = "No tasks yet";
                const tasksCount = document.getElementById("tasksCount");
                if (tasksCount) tasksCount.textContent = "0";
                return;
            }

            list.classList.remove("small-muted");

            tasksCache.forEach(function (t) {
                const row = document.createElement("div");
                row.className = "d-flex justify-content-between align-items-center mb-1 task-item-row";
                row.dataset.id = t.id;

                const textDiv = document.createElement("div");
                textDiv.textContent = "[" + t.status + "] " + (t.description || "");
                textDiv.addEventListener("click", function () {
                    selectTask(t.id);
                });

                const actionsDiv = document.createElement("div");
                actionsDiv.className = "d-flex gap-1";

                const chatBtn = document.createElement("button");
                chatBtn.type = "button";
                chatBtn.className = "btn btn-outline-primary btn-sm";
                chatBtn.textContent = "Chat";
                chatBtn.addEventListener("click", function (e) {
                    e.stopPropagation();
                    window.open("/chat?taskId=" + t.id, "_blank");
                });
                actionsDiv.appendChild(chatBtn);

                const subBtn = document.createElement("button");
                subBtn.type = "button";
                subBtn.className = "btn btn-outline-secondary btn-sm";
                const existingSubId = findSubscriptionId("TASK", t.id);
                if (existingSubId) {
                    subBtn.textContent = "Unsubscribe";
                    subBtn.dataset.subscriptionId = existingSubId;
                } else {
                    subBtn.textContent = "Subscribe";
                }

                subBtn.addEventListener("click", function (e) {
                    e.stopPropagation();
                    const currentSubId = subBtn.dataset.subscriptionId;

                    if (currentSubId) {
                        fetch("/api/subscriptions/" + currentSubId, {
                            method: "DELETE"
                        })
                            .then(function (r) {
                                if (!r.ok && r.status !== 204) {
                                    throw new Error("Failed: " + r.status);
                                }
                                subscriptionsCache = subscriptionsCache.filter(function (s) {
                                    return Number(s.id) !== Number(currentSubId);
                                });
                                delete subBtn.dataset.subscriptionId;
                                subBtn.textContent = "Subscribe";
                            })
                            .catch(function (err) {
                                console.error("unsubscribe error:", err);
                                alert("Failed to unsubscribe");
                            });
                    } else {
                        fetch("/api/subscriptions/tasks/" + t.id, {
                            method: "POST"
                        })
                            .then(function (r) {
                                if (!r.ok) {
                                    throw new Error("Failed: " + r.status);
                                }
                                return r.json();
                            })
                            .then(function (sub) {
                                subscriptionsCache.push(sub);
                                subBtn.dataset.subscriptionId = sub.id;
                                subBtn.textContent = "Unsubscribe";
                            })
                            .catch(function (err) {
                                console.error("subscribe error:", err);
                                alert("Failed to subscribe");
                            });
                    }
                });
                actionsDiv.appendChild(subBtn);

                const delBtn = document.createElement("button");
                delBtn.type = "button";
                delBtn.className = "btn btn-outline-danger btn-sm";
                delBtn.textContent = "Del";
                delBtn.addEventListener("click", function (e) {
                    e.stopPropagation();
                    selectedTaskId = t.id;
                    deleteTask();
                });
                actionsDiv.appendChild(delBtn);

                row.appendChild(textDiv);
                row.appendChild(actionsDiv);

                row.addEventListener("click", function () {
                    selectTask(t.id);
                });

                list.appendChild(row);
            });

            const tasksCount = document.getElementById("tasksCount");
            if (tasksCount) tasksCount.textContent = tasksCache.length.toString();
        })
        .catch(function (err) {
            console.error("loadTasks error:", err);
        });
}

function saveTask() {
    const contactSelect = document.getElementById("taskContactSelect");
    const descEl = document.getElementById("taskDescriptionInput");
    const dueEl = document.getElementById("taskDueDateInput");
    const statusSel = document.getElementById("taskStatusSelect");

    if (!contactSelect) {
        alert("No contact select element");
        return;
    }

    const contactId = contactSelect.value;
    if (!contactId) {
        alert("Select contact for task");
        return;
    }

    const description = descEl ? descEl.value.trim() : "";
    const dueDate = dueEl ? dueEl.value : "";
    const status = statusSel ? statusSel.value : "";

    if (!description) {
        alert("Description is required");
        return;
    }

    const payload = {
        description: description,
        dueDate: dueDate || null,
        status: status
    };

    const isUpdate = (taskFormMode === "edit" && selectedTaskId);
    const url = isUpdate
        ? ("/api/tasks/" + selectedTaskId)
        : ("/api/tasks/contact/" + contactId);
    const method = isUpdate ? "PUT" : "POST";

    fetch(url, {
        method: method,
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(payload)
    })
        .then(function (r) {
            if (!r.ok) {
                throw new Error("Failed: " + r.status);
            }
            return r.json();
        })
        .then(function (saved) {
            selectedTaskId = saved.id;
            if (isUpdate) {
                setTaskFormMode("edit");
            } else {
                resetTaskForm();
            }
            loadTasks();
        })
        .catch(function (err) {
            console.error("saveTask error:", err);
            alert("Failed to save task");
        });
}

function deleteTask() {
    if (!selectedTaskId) {
        alert("Select task first");
        return;
    }
    if (!confirm("Delete selected task?")) {
        return;
    }

    fetch("/api/tasks/" + selectedTaskId, {
        method: "DELETE"
    })
        .then(function (r) {
            if (!r.ok && r.status !== 204) {
                throw new Error("Failed: " + r.status);
            }
            selectedTaskId = null;
            resetTaskForm();
            loadTasks();
        })
        .catch(function (err) {
            console.error("deleteTask error:", err);
            alert("Failed to delete task");
        });
}

window.addEventListener("DOMContentLoaded", function () {
    connectNotifications();
    initCrmUi();
});
