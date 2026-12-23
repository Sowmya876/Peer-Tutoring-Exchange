const app = document.querySelector("#app");
const nav = document.querySelector("#navigation");
const notice = document.querySelector("#notice");
let currentUser = null;
let csrfToken = null;

const escapeHtml = (value = "") => String(value).replace(/[&<>"']/g, character => ({
  "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
})[character]);
const localDate = value => new Date(value).toLocaleString([], {
  dateStyle: "medium", timeStyle: "short"
});
const tags = subjects => String(subjects || "").split(",").filter(Boolean)
  .map(subject => `<span class="subject-tag">${escapeHtml(subject.trim())}</span>`).join("");
const showNotice = (message, type = "success") => {
  notice.textContent = message;
  notice.className = `notice show ${type}`;
  window.scrollTo({ top: 0, behavior: "smooth" });
  window.setTimeout(() => notice.classList.remove("show"), 5000);
};

async function getCsrfToken() {
  if (!csrfToken) {
    const response = await fetch("/api/csrf", { credentials: "same-origin" });
    const payload = await response.json();
    csrfToken = payload.token;
  }
  return csrfToken;
}

async function api(path, options = {}) {
  const headers = new Headers(options.headers || {});
  const method = (options.method || "GET").toUpperCase();
  if (["POST", "PUT", "PATCH", "DELETE"].includes(method)) {
    headers.set("X-XSRF-TOKEN", await getCsrfToken());
  }
  if (options.body && !(options.body instanceof FormData)) {
    headers.set("Content-Type", "application/json");
  }
  const response = await fetch(path, { ...options, method, headers, credentials: "same-origin" });
  const contentType = response.headers.get("content-type") || "";
  const payload = contentType.includes("application/json") ? await response.json() : null;
  if (!response.ok) {
    throw new Error(payload?.error || payload?.detail || `Request failed (${response.status}).`);
  }
  if (path === "/api/me" && !payload) return null;
  return payload;
}

async function refreshUser() {
  try {
    currentUser = await api("/api/me");
  } catch {
    currentUser = null;
  }
  drawNavigation();
}

function drawNavigation() {
  const links = currentUser
    ? [
        ["Browse tutors", "#/tutors"],
        ["My bookings", "#/bookings"],
        ["Notifications", "#/notifications"],
        ...(currentUser.role === "TUTOR" ? [["Tutor tools", "#/dashboard"]] : []),
        ["Sign out", "#/logout"]
      ]
    : [["Browse tutors", "#/tutors"], ["Sign in", "#/login"], ["Join free", "#/register"]];
  nav.innerHTML = links.map(([label, href], index) =>
    `<a class="nav-link ${index === links.length - 1 && !currentUser ? "btn btn-primary text-white px-3" : ""}" href="${href}">${label}</a>`
  ).join("");
}

function empty(message) {
  return `<div class="empty-state">${escapeHtml(message)}</div>`;
}

function renderHome() {
  if (currentUser) return renderDashboard();
  app.innerHTML = `
    <section class="hero mb-4">
      <div class="hero-mark"></div>
      <div class="eyebrow mb-3">A little help goes a long way</div>
      <h1>Learn from a peer. Share what you know.</h1>
      <p class="mt-4 mb-4">Find friendly student tutors, book a time that works, or offer your own skills to help someone succeed.</p>
      <div class="d-flex flex-wrap gap-2">
        <a class="btn btn-primary btn-lg" href="#/tutors">Find a tutor</a>
        <a class="btn btn-outline-primary btn-lg" href="#/register">Become a tutor</a>
      </div>
    </section>
    <div class="row g-3">
      <div class="col-md-4"><div class="card-clean"><div class="eyebrow">01 · Discover</div><h2 class="h5 mt-3">Explore subjects</h2><p class="muted mb-0">Search student profiles by the topics you want to understand.</p></div></div>
      <div class="col-md-4"><div class="card-clean"><div class="eyebrow">02 · Schedule</div><h2 class="h5 mt-3">Pick a time</h2><p class="muted mb-0">Choose an available slot and tell the tutor what you would like to learn.</p></div></div>
      <div class="col-md-4"><div class="card-clean"><div class="eyebrow">03 · Grow</div><h2 class="h5 mt-3">Learn together</h2><p class="muted mb-0">Track your request, get updates, and keep a record of each session.</p></div></div>
    </div>`;
}

async function renderDashboard() {
  if (!currentUser) return renderHome();
  if (currentUser.role === "TUTOR") {
    const [profile, slots, bookings] = await Promise.all([
      api("/api/profile"), api("/api/slots"), api("/api/bookings")
    ]);
    const pendingSlotIds = new Set(bookings.filter(item => item.status === "PENDING").map(item => item.timeSlotId));
    app.innerHTML = `
      <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
        <div><div class="eyebrow">Tutor workspace</div><h1 class="h2 mt-2">Welcome, ${escapeHtml(currentUser.name)}</h1><p class="muted mb-0">Manage your profile, teaching times and learner requests.</p></div>
        <a href="#/bookings" class="btn btn-primary">Review requests (${bookings.filter(item => item.status === "PENDING").length})</a>
      </div>
      ${profile ? tutorProfileForm(profile) : `<div class="panel mb-4"><h2 class="h5">Set up your tutor profile</h2><p class="muted">Add subjects and a short introduction so learners can find you.</p>${profileForm()}</div>`}
      <div class="panel"><div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3"><div><div class="eyebrow">Your calendar</div><h2 class="h4 mt-2 mb-0">Available time slots</h2></div><a href="#/slots" class="btn btn-outline-primary">Manage slots</a></div>
        ${slots.length ? slots.map(slot => { const pending = pendingSlotIds.has(slot.id); const label = pending ? "Request pending" : slot.available ? "Available" : "Booked"; return `<div class="slot-row d-flex flex-wrap justify-content-between gap-2"><div><strong>${localDate(slot.startTime)}</strong><div class="muted small">Until ${localDate(slot.endTime)}</div></div><span class="status ${pending ? "status-PENDING" : "status-CONFIRMED"}">${label}</span></div>`; }).join("") : empty("No time slots yet. Add one when you are ready to teach.")}</div>`;
    attachProfileForm();
    return;
  }
  const bookings = await api("/api/bookings");
  app.innerHTML = `
    <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
      <div><div class="eyebrow">Learner workspace</div><h1 class="h2 mt-2">Welcome, ${escapeHtml(currentUser.name)}</h1><p class="muted mb-0">Pick a subject, meet a peer tutor and keep learning.</p></div>
      <a href="#/tutors" class="btn btn-primary">Find a tutor</a>
    </div>
    <div class="row g-3 mb-4">
      <div class="col-sm-4"><div class="card-clean"><div class="muted small">All requests</div><div class="display-6 fw-bold">${bookings.length}</div></div></div>
      <div class="col-sm-4"><div class="card-clean"><div class="muted small">Waiting for tutor</div><div class="display-6 fw-bold">${bookings.filter(item => item.status === "PENDING").length}</div></div></div>
      <div class="col-sm-4"><div class="card-clean"><div class="muted small">Confirmed sessions</div><div class="display-6 fw-bold">${bookings.filter(item => item.status === "CONFIRMED").length}</div></div></div>
    </div>
    <div class="panel"><div class="d-flex justify-content-between align-items-center mb-3"><h2 class="h4 mb-0">Recent requests</h2><a href="#/bookings">View all</a></div>${bookings.length ? renderBookingRows(bookings.slice(0, 3)) : empty("You have no bookings yet. Browse tutors to get started.")}</div>`;
  attachBookingActions();
}

function tutorProfileForm(profile = {}) {
  return `<div class="panel mb-4"><div class="eyebrow">Tutor profile</div><h2 class="h4 mt-2">Your introduction</h2>${profileForm(profile)}</div>`;
}

function profileForm(profile = {}) {
  return `<form id="profile-form" class="row g-3">
    <div class="col-12"><label class="form-label" for="subjects">Subjects (separate with commas)</label><input id="subjects" name="subjects" class="form-control" required maxlength="500" placeholder="Mathematics, Biology" value="${escapeHtml(profile.subjects || "")}"></div>
    <div class="col-12"><label class="form-label" for="bio">Short biography</label><textarea id="bio" name="bio" class="form-control" rows="3" required maxlength="1000" placeholder="Tell learners how you can help">${escapeHtml(profile.bio || "")}</textarea></div>
    <div class="col-12"><button class="btn btn-primary" type="submit">Save profile</button></div>
  </form>`;
}

function attachProfileForm() {
  document.querySelector("#profile-form")?.addEventListener("submit", async event => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
      await api("/api/profile", { method: "PUT", body: JSON.stringify({ subjects: form.get("subjects"), bio: form.get("bio") }) });
      showNotice("Your tutor profile has been saved.");
      render();
    } catch (error) { showNotice(error.message, "error"); }
  });
}

async function renderDirectory() {
  app.innerHTML = `<div class="eyebrow">Peer tutor directory</div><h1 class="h2 mt-2">Find your next study partner</h1><p class="muted">Search by subject or browse every tutor.</p>
    <form id="search-form" class="row g-2 mb-4"><div class="col-sm-8 col-md-6"><input class="form-control" name="subject" placeholder="Try Mathematics or Physics"></div><div class="col-auto"><button class="btn btn-primary">Search subjects</button></div><div class="col-auto"><button type="button" id="clear-search" class="btn btn-outline-secondary">Show all</button></div></form><div id="tutor-results">${empty("Loading tutors…")}</div>`;
  async function loadTutors(subject = "") {
    const query = subject ? `?subject=${encodeURIComponent(subject)}` : "";
    const tutors = await api(`/api/tutors${query}`);
    document.querySelector("#tutor-results").innerHTML = tutors.length ? `<div class="row g-3">${tutors.map(tutor => `
      <div class="col-md-6 col-lg-4"><article class="card-clean"><div class="d-flex gap-3 align-items-center mb-3"><div class="avatar">${escapeHtml(tutor.name[0] || "T")}</div><div><h2 class="h5 mb-1">${escapeHtml(tutor.name)}</h2><div class="muted small">Peer tutor</div></div></div><div class="mb-3">${tags(tutor.subjects)}</div><p class="muted">${escapeHtml(tutor.bio)}</p><a class="btn btn-outline-primary w-100" href="#/tutors/${tutor.userId}">View profile &amp; times</a></article></div>`).join("")}</div>` : empty("No tutors match that subject. Try a different keyword.");
  }
  document.querySelector("#search-form").addEventListener("submit", event => {
    event.preventDefault();
    loadTutors(new FormData(event.currentTarget).get("subject"));
  });
  document.querySelector("#clear-search").addEventListener("click", () => loadTutors());
  await loadTutors();
}

async function renderTutor(userId) {
  const [tutor, slots] = await Promise.all([api(`/api/tutors/${userId}`), api(`/api/tutors/${userId}/slots`)]);
  app.innerHTML = `<a href="#/tutors" class="text-decoration-none">&larr; Back to tutors</a><div class="panel mt-3"><div class="d-flex gap-3 align-items-center"><div class="avatar">${escapeHtml(tutor.name[0] || "T")}</div><div><div class="eyebrow">Peer tutor</div><h1 class="h2 mb-0">${escapeHtml(tutor.name)}</h1></div></div><div class="mt-3">${tags(tutor.subjects)}</div><p class="muted mt-3 mb-0">${escapeHtml(tutor.bio)}</p></div>
    <div class="panel mt-4"><div class="eyebrow">Available times</div><h2 class="h4 mt-2">Choose a session</h2>
    ${slots.length ? slots.map(slot => `<div class="slot-row d-flex flex-wrap justify-content-between align-items-center gap-2"><div><strong>${localDate(slot.startTime)}</strong><div class="muted small">Until ${localDate(slot.endTime)}</div></div>${currentUser?.role === "LEARNER" ? `<button class="btn btn-sm btn-primary" data-book-slot="${slot.id}">Request this time</button>` : ""}</div>`).join("") : empty("No upcoming time slots are open right now.")}</div>`;
  app.querySelectorAll("[data-book-slot]").forEach(button => button.addEventListener("click", async () => {
    if (!currentUser) return navigate("#/login");
    const topic = window.prompt("What would you like help with?");
    if (!topic?.trim()) return;
    try {
      await api("/api/bookings", { method: "POST", body: JSON.stringify({ timeSlotId: Number(button.dataset.bookSlot), topic: topic.trim() }) });
      showNotice("Your tutoring request was sent.");
      navigate("#/bookings");
    } catch (error) { showNotice(error.message, "error"); }
  }));
}

function renderBookingRows(items) {
  return items.map(booking => {
    const isTutor = currentUser.role === "TUTOR";
    const canCancel = ["PENDING", "CONFIRMED"].includes(booking.status)
      && new Date(booking.startTime).getTime() > Date.now()
      && (booking.status !== "PENDING" || !isTutor);
    return `<article class="booking-row"><div class="d-flex flex-wrap justify-content-between gap-2"><div><div class="d-flex flex-wrap align-items-center gap-2"><strong>${isTutor ? `Learner: ${escapeHtml(booking.learnerName)}` : `Tutor: ${escapeHtml(booking.tutorName)}`}</strong><span class="status status-${booking.status}">${booking.status}</span></div><div class="muted mt-2">${localDate(booking.startTime)} · ${escapeHtml(booking.topic)}</div></div><div class="d-flex flex-wrap gap-2">${isTutor && booking.status === "PENDING" ? `<button class="btn btn-sm btn-success" data-action="accept" data-id="${booking.id}">Accept</button><button class="btn btn-sm btn-outline-danger" data-action="decline" data-id="${booking.id}">Decline</button>` : ""}${canCancel ? `<button class="btn btn-sm btn-outline-secondary" data-action="cancel" data-id="${booking.id}">Cancel</button>` : ""}${isTutor && booking.status === "CONFIRMED" && new Date(booking.endTime).getTime() <= Date.now() ? `<button class="btn btn-sm btn-primary" data-action="complete" data-id="${booking.id}">Mark completed</button>` : ""}</div></div></article>`;
  }).join("");
}

async function renderBookings(historyOnly = false) {
  if (!currentUser) return navigate("#/login");
  const bookings = await api("/api/bookings");
  const items = historyOnly
    ? bookings.filter(item => ["COMPLETED", "CANCELLED", "DECLINED"].includes(item.status))
    : bookings;
  app.innerHTML = `<div class="eyebrow">${historyOnly ? "Past sessions" : "Your schedule"}</div><h1 class="h2 mt-2">${historyOnly ? "Session history" : "My booking requests"}</h1><p class="muted">${historyOnly ? "A record of completed, cancelled and declined sessions." : "Follow each request and manage your upcoming sessions."}</p><div class="panel">${items.length ? renderBookingRows(items) : empty(historyOnly ? "Your session history will appear here." : "You have no bookings yet.")}</div>`;
  attachBookingActions();
}

function attachBookingActions() {
  app.querySelectorAll("[data-action]").forEach(button => button.addEventListener("click", async () => {
    const action = button.dataset.action;
    try {
      await api(`/api/bookings/${button.dataset.id}/${action}`, { method: "POST" });
      showNotice(action === "accept" ? "Request accepted. The learner has been notified."
        : action === "decline" ? "Request declined. The learner has been notified."
        : action === "complete" ? "Session marked completed."
        : "Session cancelled.");
      render();
    } catch (error) { showNotice(error.message, "error"); }
  }));
}

async function renderSlots() {
  if (!currentUser || currentUser.role !== "TUTOR") return navigate("#/login");
  const [slots, bookings] = await Promise.all([api("/api/slots"), api("/api/bookings")]);
  const pendingSlotIds = new Set(bookings.filter(item => item.status === "PENDING").map(item => item.timeSlotId));
  app.innerHTML = `<div class="eyebrow">Tutor tools</div><h1 class="h2 mt-2">Manage available times</h1><p class="muted">Published times must be in the future and may not overlap.</p>
    <div class="panel mb-4"><h2 class="h5">Add a time slot</h2><form id="slot-form" class="row g-3"><div class="col-md-5"><label class="form-label" for="startTime">Start</label><input id="startTime" name="startTime" type="datetime-local" class="form-control" required></div><div class="col-md-5"><label class="form-label" for="endTime">End</label><input id="endTime" name="endTime" type="datetime-local" class="form-control" required></div><div class="col-md-2 d-flex align-items-end"><button class="btn btn-primary w-100">Publish</button></div></form></div>
    <div class="panel"><h2 class="h5">Your published slots</h2>${slots.length ? slots.map(slot => { const pending = pendingSlotIds.has(slot.id); const label = pending ? "Request pending" : slot.available ? "Available" : "Booked"; return `<div class="slot-row d-flex flex-wrap justify-content-between align-items-center gap-2"><div><strong>${localDate(slot.startTime)}</strong><div class="muted small">Until ${localDate(slot.endTime)}</div></div><div class="d-flex align-items-center gap-2"><span class="status ${pending ? "status-PENDING" : "status-CONFIRMED"}">${label}</span>${slot.available ? `<button class="btn btn-sm btn-outline-danger" data-delete-slot="${slot.id}">Delete</button>` : ""}</div></div>`; }).join("") : empty("You have not published any time slots.")}</div>`;
  document.querySelector("#slot-form").addEventListener("submit", async event => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
      await api("/api/slots", { method: "POST", body: JSON.stringify({ startTime: form.get("startTime"), endTime: form.get("endTime") }) });
      showNotice("Your new time slot is published.");
      render();
    } catch (error) { showNotice(error.message, "error"); }
  });
  app.querySelectorAll("[data-delete-slot]").forEach(button => button.addEventListener("click", async () => {
    if (!window.confirm("Delete this available time slot?")) return;
    try {
      await api(`/api/slots/${button.dataset.deleteSlot}`, { method: "DELETE" });
      showNotice("Time slot deleted.");
      render();
    } catch (error) { showNotice(error.message, "error"); }
  }));
}

async function renderNotifications() {
  if (!currentUser) return navigate("#/login");
  const items = await api("/api/notifications");
  app.innerHTML = `<div class="eyebrow">Updates</div><h1 class="h2 mt-2">Notifications</h1><p class="muted">Updates about your tutoring requests and sessions.</p><div class="panel">${items.length ? items.map(item => `<div class="notification-row d-flex flex-wrap justify-content-between align-items-center gap-2"><div><strong>${escapeHtml(item.message)}</strong><div class="muted small mt-1">${localDate(item.createdAt)}${item.read ? " · Read" : " · New"}</div></div>${item.read ? "" : `<button class="btn btn-sm btn-outline-primary" data-read="${item.id}">Mark read</button>`}</div>`).join("") : empty("You have no notifications yet.")}</div>`;
  app.querySelectorAll("[data-read]").forEach(button => button.addEventListener("click", async () => {
    try { await api(`/api/notifications/${button.dataset.read}/read`, { method: "PATCH" }); render(); }
    catch (error) { showNotice(error.message, "error"); }
  }));
}

function renderAuth(register = false) {
  app.innerHTML = `<div class="row justify-content-center"><div class="col-md-7 col-lg-5"><div class="panel"><div class="eyebrow">${register ? "Join PeerLink" : "Welcome back"}</div><h1 class="h2 mt-2">${register ? "Create your account" : "Sign in"}</h1><p class="muted">${register ? "Choose how you would like to take part." : "Continue to your tutoring workspace."}</p>
    <form id="auth-form" class="d-grid gap-3">${register ? `<div><label class="form-label" for="name">Name</label><input class="form-control" id="name" name="name" required maxlength="100"></div>` : ""}
    <div><label class="form-label" for="email">Email</label><input class="form-control" id="email" name="email" type="email" required autocomplete="email"></div>
    <div><label class="form-label" for="password">Password${register ? " (at least 8 characters)" : ""}</label><input class="form-control" id="password" name="password" type="password" required minlength="${register ? "8" : "1"}" autocomplete="${register ? "new-password" : "current-password"}"></div>
    ${register ? `<div><label class="form-label" for="role">I want to</label><select class="form-select" id="role" name="role"><option value="LEARNER">Find a tutor as a learner</option><option value="TUTOR">Teach as a tutor</option></select></div>` : ""}
    <button class="btn btn-primary btn-lg">${register ? "Create account" : "Sign in"}</button></form>
    <p class="muted mt-3 mb-0">${register ? `Already registered? <a href="#/login">Sign in</a>` : `New to PeerLink? <a href="#/register">Create an account</a>`}</p></div></div></div>`;
  document.querySelector("#auth-form").addEventListener("submit", async event => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
      const email = String(form.get("email"));
      const password = String(form.get("password"));
      if (register) {
        await api("/api/auth/register", { method: "POST", body: JSON.stringify({
          name: form.get("name"), email, password, role: form.get("role")
        }) });
      }
      const token = await getCsrfToken();
      const response = await fetch("/login", {
        method: "POST",
        credentials: "same-origin",
        headers: { "Content-Type": "application/x-www-form-urlencoded", "X-XSRF-TOKEN": token },
        body: new URLSearchParams({ username: email, password })
      });
      if (!response.ok) throw new Error("Unable to sign in. Check your email and password.");
      csrfToken = null;
      await refreshUser();
      if (!currentUser) throw new Error("Unable to sign in. Check your email and password.");
      showNotice(register ? "Account created. Welcome to PeerLink!" : "You are signed in.");
      navigate("#/dashboard");
    } catch (error) { showNotice(error.message, "error"); }
  });
}

function navigate(path) {
  window.location.hash = path;
}

async function render() {
  const route = window.location.hash.replace(/^#\/?/, "");
  const [page, id] = route.split("/");
  try {
    if (page === "logout" && currentUser) {
      await api("/logout", { method: "POST" });
      currentUser = null;
      csrfToken = null;
      drawNavigation();
      showNotice("You have signed out.");
      navigate("#/");
      return;
    }
    if (page === "login") return renderAuth(false);
    if (page === "register") return renderAuth(true);
    if (page === "tutors" && id) return renderTutor(id);
    if (page === "tutors") return renderDirectory();
    if (page === "dashboard") return renderDashboard();
    if (page === "bookings") return renderBookings(false);
    if (page === "history") return renderBookings(true);
    if (page === "notifications") return renderNotifications();
    if (page === "slots") return renderSlots();
    if (page === "profile") return navigate("#/dashboard");
    return renderHome();
  } catch (error) {
    app.innerHTML = `<div class="panel">${empty(escapeHtml(error.message))}</div>`;
  }
}

window.addEventListener("hashchange", render);
refreshUser().then(render);
