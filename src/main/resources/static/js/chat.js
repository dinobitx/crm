let stompClient = null;
let roomId = null;

function loadHistory() {
    if (!roomId) {
        return;
    }
    fetch("/api/chat/rooms/" + roomId + "/messages")
        .then(function (r) {
            return r.json();
        })
        .then(function (data) {
            const container = document.getElementById("messages");
            container.innerHTML = "";
            data.forEach(function (m) {
                appendMessage(m);
            });
            container.scrollTop = container.scrollHeight;
        });
}

function appendMessage(msg) {
    const container = document.getElementById("messages");
    const div = document.createElement("div");
    div.className = "message";

    const header = document.createElement("div");
    header.className = "message-header";

    const user = msg.senderUsername || "user";
    const time = msg.createdAt ? msg.createdAt.replace("T", " ").substring(0, 16) : "";

    header.innerHTML = "<span>" + user + "</span> <span class=\"meta\">" + time + "</span>";

    const content = document.createElement("div");
    content.className = "message-content";
    content.textContent = msg.content || "";

    div.appendChild(header);
    div.appendChild(content);
    container.appendChild(div);
}

function connectWs() {
    const socket = new SockJS("/ws");
    stompClient = Stomp.over(socket);
    stompClient.debug = null;
    stompClient.connect({}, function () {
        stompClient.subscribe("/topic/chat/" + roomId, function (message) {
            const payload = JSON.parse(message.body);
            appendMessage(payload);
            const container = document.getElementById("messages");
            container.scrollTop = container.scrollHeight;
        });
    });
}

function sendMessage(event) {
    event.preventDefault();
    const input = document.getElementById("messageInput");
    const text = input.value.trim();
    if (!text || !stompClient) {
        return;
    }
    stompClient.send("/app/chat/" + roomId, {}, JSON.stringify({content: text}));
    input.value = "";
}

document.addEventListener("DOMContentLoaded", function () {
    const body = document.body;
    const roomIdAttr = body.getAttribute("data-room-id");
    if (roomIdAttr) {
        roomId = parseInt(roomIdAttr, 10);
    }
    loadHistory();
    connectWs();

    const form = document.querySelector(".input-row");
    if (form) {
        form.addEventListener("submit", sendMessage);
    }
});
