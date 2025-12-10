/* ------------------- DISPLAY NOTIFICATION BOX ------------------- */
function showNotification(message) {
    const container = document.querySelector("#notification-container .notification-list");
    if (!container) return;

    const li = document.createElement("li");
    li.className = "notification-box";
    li.innerText = message;

    li.style.opacity = 0;
    li.style.transform = "translateY(-10px)";
    container.insertBefore(li, container.firstChild);

    requestAnimationFrame(() => {
        li.style.transition = "opacity 0.4s ease, transform 0.4s ease";
        li.style.opacity = 1;
        li.style.transform = "translateY(0)";
    });
}

/* ------------------- ADD NOTIFICATION (persist) ------------------- */
function addNotification(message) {
    let notifications = JSON.parse(sessionStorage.getItem('notifications') || '[]');
    notifications.push(message);
    sessionStorage.setItem('notifications', JSON.stringify(notifications));
    showNotification(message);
}

/* ------------------- SHOW ON PAGE LOAD ------------------- */
document.addEventListener('DOMContentLoaded', () => {
    const container = document.getElementById("notification-container");
    if (!container) return;

    const notifications = JSON.parse(sessionStorage.getItem('notifications') || '[]');
    notifications.forEach(msg => showNotification(msg));
});


