// Draws the screens of the website. All the data and rules are in the Java classes of the project,
// which TeaVM turned into lostfound.js. This file only shows them and calls their methods.

let java;

const app = document.getElementById("app");
const dialog = document.getElementById("dialog");
const messageBox = document.getElementById("message");
const phone = matchMedia("(max-width: 999px)");   // the same limit as in style.css

const STATUS = { LOST: "Lost", FOUND: "Found", RETURNED: "Returned" };
const MONTHS = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];


// ---------- Small helpers ----------

class Html {
  constructor(text) { this.text = text; }
}

// Use it as html`<b>${name}</b>`. It makes the values safe, so an item named "<b>" is shown as text.
function html(parts, ...values) {
  let text = parts[0];
  values.forEach((value, i) => text += toHtml(value) + parts[i + 1]);
  return new Html(text);
}

function toHtml(value) {
  if (value instanceof Html) return value.text;
  if (Array.isArray(value)) return value.map(toHtml).join("");
  return String(value).replace(/[&<>"']/g, letter => "&#" + letter.charCodeAt(0) + ";");
}

function find(selector) {
  return app.querySelector(selector);
}

const ICONS = {
  home: "M0 9l9-8 9 8M3 7v10h12V7",
  list: "M0 3h1M6 3h12M0 9h1M6 9h12M0 15h1M6 15h12",
  plus: "M9 2v14M2 9h14",
  person: "M5 4a4 4 0 1 0 8 0a4 4 0 1 0-8 0M1 18a8 7 0 0 1 16 0",
  undo: "M6 2L2 6l4 4M2 6h9a5 5 0 0 1 0 10H7",
  logout: "M7 2H2v14h5M7 9h9M12 5l4 4-4 4",
  check: "M3 10l4 4 8-9",
  search: "M1 6.5a5.5 5.5 0 1 0 11 0a5.5 5.5 0 1 0-11 0M11 11l5 5",
  clock: "M1 9a8 8 0 1 0 16 0a8 8 0 1 0-16 0M9 5v4l3 2",
  tree: "M6 2.5a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0-5 0M0 14.5a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0-5 0"
    + "M12 14.5a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0-5 0M7 6l-3 5M10 6l3 5",
  arrow: "M2 9h13M10 4l5 5-5 5",
  back: "M3 9h13M8 4L3 9l5 5",
  cross: "M4 4l10 10M14 4L4 14"
};

function icon(name) {
  return html`<svg class="icon" viewBox="-1 -1 20 20" aria-hidden="true"><path d="${ICONS[name]}"/></svg>`;
}

// The luggage tag with an item ID on it. The size is "", "small" or "big".
function tag(id, size = "") {
  return html`<svg class="tag ${size}" viewBox="0 0 70 29">${tagShape(id)}</svg>`;
}

function tagShape(id) {
  return html`<path class="tag-shape" d="M9.5 .5h60v28h-60l-9-9v-10z"/>
    <circle class="tag-hole" cx="9" cy="14.5" r="3"/><text class="tag-id" x="42" y="19.5">${id}</text>`;
}

function statusLabel(status) {
  return html`<span class="status ${status}">${STATUS[status]}</span>`;
}

// From 2026-12-24 to 24 Dec 2026
function showDate(date) {
  const [year, month, day] = date.split("-");
  return Number(day) + " " + MONTHS[month - 1] + " " + year;
}

function pageTitle(title, text) {
  return html`<div class="page-title"><h1 tabindex="-1">${title}</h1><p>${text}</p></div>`;
}

// Title of a card, with the name of the data structure next to it
function cardTitle(title, structure, button = "") {
  return html`<div class="card-title"><h2>${title}</h2><span class="structure">${structure}</span>${button}</div>`;
}

function itemRow(item) {
  return html`<a class="row" href="#items/${item.id}" data-id="${item.id}">${tag(item.id)}
    <span class="grow"><strong>${item.name}</strong><small>${item.category}, ${item.location}</small></span>
    <small class="date">${showDate(item.date)}</small>${statusLabel(item.status)}</a>`;
}

// The three best matches. They come out of the heap best first.
function matchRows(matches, emptyText) {
  const shown = [];
  for (const match of matches) {
    // One item can match two reports of the same student
    if (shown.length < 3 && !shown.some(other => other.item.id === match.item.id)) shown.push(match);
  }
  if (shown.length === 0) return html`<p class="grey">${emptyText}</p>`;
  return shown.map(match => {
    const strong = match.score >= 80;
    return html`<a class="row match" href="#items/${match.item.id}">${tag(match.item.id, "small")}
      <span class="grow"><strong>${match.item.name}</strong><small>${match.item.location}</small>
      <small class="${strong ? "good" : ""}">${strong ? "Strong" : "Possible"}: ${match.reason}</small></span></a>`;
  });
}

// Pairs like ["Category", "Bags"]. The ones without a value are left out.
function details(...pairs) {
  return html`<dl>${pairs.filter(pair => pair[1]).map(pair => html`<dt>${pair[0]}</dt><dd>${pair[1]}</dd>`)}</dl>`;
}

function showMessage(text, isError = false) {
  if (!java.isSaved()) {
    text = "This change could not be saved in this browser. It will be lost when the page is closed.";
    isError = true;
  }
  messageBox.textContent = text;
  messageBox.className = isError ? "open error" : "open";
  clearTimeout(showMessage.timer);
  showMessage.timer = setTimeout(() => messageBox.className = "", 4000);
}

// Opens a small window with a question. The answer is true or false.
function ask(title, text, yes, color = "") {
  dialog.innerHTML = html`<form method="dialog"><h3>${title}</h3><p>${text}</p>
    <div class="buttons"><button class="button" value="no">Cancel</button>
    <button class="button main ${color}" value="yes">${yes}</button></div></form>`.text;
  dialog.returnValue = "no";   // also the answer if it is closed with Escape
  dialog.showModal();
  return new Promise(answer => dialog.onclose = () => answer(dialog.returnValue === "yes"));
}


// ---------- Forms ----------

// A label, a text box and a hint. An error takes the place of the hint.
function field(name, label, hint, box) {
  return html`<div class="field"><label for="${name}">${label}</label>${box}
    <p class="hint" id="${name}-hint" data-hint="${hint}">${hint}</p></div>`;
}

function textField(name, label, hint, autocomplete = "off", value = "") {
  return field(name, label, hint, html`<input id="${name}" name="${name}" value="${value}"
    autocomplete="${autocomplete}" aria-describedby="${name}-hint">`);
}

function passwordField(name, label, hint, autocomplete) {
  return html`<div class="password">${field(name, label, hint, html`<input id="${name}" name="${name}" type="password"
    autocomplete="${autocomplete}" aria-describedby="${name}-hint">`)}
    <button type="button" class="show" data-for="${name}">Show</button></div>`;
}

function showError(name, text) {
  const box = document.getElementById(name);
  box.setAttribute("aria-invalid", "true");
  box.closest(".field").classList.add("wrong");
  document.getElementById(name + "-hint").textContent = text;
}

function clearError(box) {
  if (!box.hasAttribute("aria-invalid")) return;
  box.removeAttribute("aria-invalid");
  box.closest(".field").classList.remove("wrong");
  const hint = document.getElementById(box.id + "-hint");
  hint.textContent = hint.dataset.hint;
}

// Calls "send" with the values when the form is sent. "needed" has the error text for each empty box.
function onSend(form, needed, send) {
  form.addEventListener("input", event => clearError(event.target));
  form.addEventListener("click", event => {
    const name = event.target.dataset.for;   // the "Show" button of a password
    if (!name) return;
    const box = document.getElementById(name);
    const hidden = box.type === "password";
    box.type = hidden ? "text" : "password";
    event.target.textContent = hidden ? "Hide" : "Show";
  });
  form.addEventListener("submit", event => {
    event.preventDefault();
    const values = Object.fromEntries(new FormData(form));
    for (const name in needed) {
      if (!values[name].trim()) showError(name, needed[name]);
    }
    if (!form.querySelector("[aria-invalid]")) send(values);
    form.querySelector("[aria-invalid]")?.focus();
  });
}


// ---------- Login ----------

function showLogin(newAccount = false) {
  app.innerHTML = html`<div class="login">
    <div class="welcome"><img src="logo.png" alt=""><h1>Lost &amp; Found</h1><p>Report it, find it, claim it.</p>
      <ul><li>${icon("search")}See items that look like yours at once</li>
        <li>${icon("person")}Claim an item by proving it is yours</li>
        <li>${icon("check")}The student who found it decides</li></ul></div>
    <div class="login-side"><div class="card login-card">
      <div class="switch"><button id="old" aria-pressed="${!newAccount}">Log in</button>
        <button id="new" aria-pressed="${newAccount}">New account</button></div>
      ${newAccount ? signUpForm() : loginForm()}</div></div></div>`.text;
  find("#old").onclick = () => showLogin(false);
  find("#new").onclick = () => showLogin(true);
  onSend(find("form"), newAccount
    ? { name: "Enter your name.", rollNo: "Enter your roll number.", password: "Enter a password." }
    : { rollNo: "Enter your roll number.", password: "Enter your password." }, newAccount ? signUp : login);
  if (!phone.matches) find("form input").focus();   // on a phone the keyboard would cover the form
}

function loginForm() {
  return html`<h1>Welcome back</h1><p class="grey">Log in with your roll number and password.</p>
    <form novalidate>${textField("rollNo", "Roll number", "For example: 2024-SE-041", "username")}
    ${passwordField("password", "Password", "", "current-password")}
    <button class="button main">Log in</button></form>`;
}

function signUpForm() {
  return html`<h1>Create your account</h1><p class="grey">You only need to do this once.</p>
    <form novalidate>${textField("name", "Your name", "", "name")}
    ${textField("rollNo", "Roll number", "For example: 2024-SE-041", "username")}
    ${passwordField("password", "Password", "At least 8 characters.", "new-password")}
    ${passwordField("repeat", "Repeat password", "", "new-password")}
    <button class="button main">Create account</button></form>`;
}

function login(values) {
  if (java.login(values.rollNo, values.password)) {
    openApp();
  } else {
    // Does not say which one is wrong, so nobody can find out who has an account
    find("#password").value = "";
    showError("password", "Wrong roll number or password.");
  }
}

function signUp(values) {
  if (values.password.length < 8) {
    showError("password", "Use at least 8 characters.");
  } else if (values.password !== values.repeat) {
    showError("repeat", "The passwords are not the same.");
  } else {
    const problem = java.signUp(values.rollNo, values.name, values.password);
    if (problem) {
      showError("rollNo", problem);
    } else {
      openApp();
    }
  }
}


// ---------- Menu and pages ----------

// Address, name, short name for phones, icon, and the method that shows the page
const PAGES = [
  ["home", "Dashboard", "Home", "home", showHome],
  ["items", "All items", "Items", "list", showItems],
  ["report", "Report an item", "Report", "plus", showReport],
  ["claims", "Claims", "Claims", "person", showClaims],
  ["activity", "My activity", "Activity", "clock", showActivity],
  ["structures", "How it works", "How it works", "tree", showStructures]
];

function openApp() {
  filter = { text: "", status: "", category: "" };
  app.innerHTML = html`<div class="shell"><div class="menu">
    <a class="brand" href="#home"><img src="logo.png" alt=""><span>Lost &amp; Found</span></a>
    <nav aria-label="Pages">${PAGES.map(([address, name, short, image]) =>
      html`<a href="#${address}">${icon(image)}<span><span class="long">${name}</span><span class="short">${short}</span>
        <span class="count"></span></span></a>`)}</nav>
    <div class="student"><strong>${java.getUserName()}</strong><small>${java.getRollNo()}</small></div>
    <button class="log-out">${icon("logout")}Log out</button></div><main></main></div>`.text;
  find(".log-out").onclick = () => {
    java.logOut();
    showLogin();
  };
  history.replaceState(null, "", "#home");
  showPage();
}

// Shows the page that is in the address, like #items/1003. So the back button of the browser works.
function showPage() {
  const main = find("main");
  if (!main) return;   // not logged in
  const [address, part] = location.hash.slice(1).split("/");
  const page = PAGES.find(page => page[0] === address) ?? PAGES[0];
  const samePage = main.dataset.page === page[0];
  if (!samePage) {
    main.dataset.page = page[0];
    main.className = page[0];
  }
  for (const link of app.querySelectorAll("nav a")) {
    if (link.hash === "#" + page[0]) {
      link.setAttribute("aria-current", "page");
    } else {
      link.removeAttribute("aria-current");
    }
  }
  const waiting = java.getClaimsToDecide().length;
  find("nav a[href='#claims'] .count").textContent = waiting ? "(" + waiting + ")" : "";
  page[4](main, part, samePage);
  if (!samePage) {
    scrollTo(0, 0);
    if (!main.contains(document.activeElement)) main.querySelector("h1").focus();   // for screen readers
  }
}

function goTo(address) {
  if (location.hash === "#" + address) {
    showPage();
  } else {
    location.hash = address;
  }
}


// ---------- Dashboard ----------

function showHome(main) {
  const name = java.getUserName().split(" ")[0];
  const claim = java.getClaimsToDecide()[0];
  const undoButton = html`<button class="button" id="undo">${icon("undo")}<span>Undo<span class="long"> last report</span></span></button>`;
  main.innerHTML = html`
    ${pageTitle("Hello, " + name[0].toUpperCase() + name.slice(1), "Lost or found something on campus? Start here.")}
    <div class="actions">
      <a class="action" href="#report/LOST">${icon("search")}<span class="grow"><strong>I lost something</strong>
        <small>See likely matches at once</small></span>${icon("arrow")}</a>
      <a class="action dark" href="#report/FOUND">${icon("check")}<span class="grow"><strong>I found something</strong>
        <small>Help it get back to its owner</small></span>${icon("arrow")}</a>
      <div class="card counts">${Object.keys(STATUS).map(status => html`<a href="#items/${status}">
        <strong class="${status}">${java.countItems(status)}</strong><small>${STATUS[status]}</small></a>`)}</div>
    </div>
    <div class="columns">
      <div class="card recent">${cardTitle("Recent reports", "Stack", undoButton)}
        ${[...java.getRecent(5)].map(itemRow)}
        ${java.getRecent(1).length ? "" : html`<p class="grey">No items yet. Reported items will show here.</p>`}</div>
      <div class="side">
        <div class="card">${cardTitle("Next claim", "Queue",
          claim ? html`<a class="button main" href="#claims">Review</a>` : "")}
          ${claim ? html`<div class="next-claim">${tag(claim.itemId, "small")}<div><strong>${claim.itemName}</strong><br>
            <small>Claimed by ${claim.name}, ${claim.rollNo}</small></div></div>`
          : html`<strong>No claims for you</strong><br><small>Claims for items you found wait here.</small>`}</div>
        <div class="card">${cardTitle("Matches for you", "Heap")}
          ${matchRows(java.getMyMatches(), "When an item looks like one of your reports, it shows here.")}</div>
      </div>
    </div>
    <a class="button only-phone" href="#structures">${icon("tree")}How it works</a>`.text;
  find("#undo").onclick = undo;
}

async function undo() {
  const problem = java.getUndoProblem();
  if (problem) {
    showMessage(problem, true);
    return;
  }
  const last = java.getRecent(1)[0];
  const text = last.name + " (" + last.id + ") will be removed for good.";
  if (await ask("Undo last report?", text, "Remove item", "red")) {
    java.undoLastReport();
    showPage();
    showMessage("Removed item " + last.id + ".");
  }
}


// ---------- All items ----------

let filter = { text: "", status: "", category: "" };
let openId = 0;      // the item that is shown next to the list
let listPlace = 0;   // how far the list was scrolled before an item was opened on a phone

// "part" is the ID of an item, a status, or nothing
function showItems(main, part, samePage) {
  if (STATUS[part]) {
    filter = { text: "", status: part, category: "" };
  }
  if (!samePage || !Number(part)) {
    main.innerHTML = html`${pageTitle("All items", "Find your item, then open it to claim it.")}
      <div class="filters">
        <div class="search">${icon("search")}<input type="search" value="${filter.text}"
          placeholder="Search by name, place or item ID" aria-label="Search by name, place or item ID"></div>
        <div class="options">${["", ...Object.keys(STATUS)].map(status => html`<button data-status="${status}"
          aria-pressed="${status === filter.status}">${STATUS[status] ?? "All"}</button>`)}</div>
        <select aria-label="Category"><option value="">All categories</option>
          ${[...java.getCategories()].map(name => html`<option>${name}</option>`)}</select>
      </div>
      <div class="columns"><div class="card list"></div><div class="card details"></div></div>`.text;
    find("select").value = filter.category;
    find("select").onchange = event => changeFilter("category", event.target.value);
    find(".search input").oninput = event => changeFilter("text", event.target.value);
    for (const button of app.querySelectorAll(".options button")) {
      button.onclick = () => changeFilter("status", button.dataset.status);
    }
    showList();
  }
  showItem(Number(part));
}

function changeFilter(name, value) {
  filter[name] = value;
  for (const button of app.querySelectorAll(".options button")) {
    button.setAttribute("aria-pressed", button.dataset.status === filter.status);
  }
  showList();
}

function showList() {
  const text = filter.text.trim();
  // A whole ID is found by the hash map in one step. Everything else has to check the whole linked list.
  const exact = /^\d{1,9}$/.test(text) ? java.findItem(Number(text)) : null;
  const items = exact ? [exact] : [...java.search(text, filter.status, filter.category)];
  const count = html`<small>${items.length === 1 ? "1 item" : items.length + " items"}</small>`;
  find(".list").innerHTML = html`${cardTitle("Newest first", exact ? "HashMap" : "LinkedList", count)}
    ${items.map(itemRow)}
    ${items.length ? "" : html`<p class="grey">Nothing fits. Try fewer words or another filter.</p>`}`.text;
  if (exact && !phone.matches) showItem(exact.id);
  markOpenRow();
}

function markOpenRow() {
  for (const row of app.querySelectorAll(".list .row")) {
    row.toggleAttribute("aria-current", Number(row.dataset.id) === openId);
  }
}

function showItem(id) {
  const main = find("main");
  const item = id ? java.findItem(id) : null;
  if (item && !main.classList.contains("open")) listPlace = scrollY;
  const wasOpen = main.classList.contains("open");
  main.classList.toggle("open", item !== null);
  openId = id;
  markOpenRow();
  find(".details").innerHTML = (item ? itemDetails(item)
    : details(["No item selected", "Pick one from the list to see more."])).text;
  if (phone.matches && item) scrollTo(0, 0);
  if (phone.matches && !item && wasOpen) scrollTo(0, listPlace);
  if (!item) return;

  const button = find(".details .main");
  if (button) button.onclick = () => item.status === "LOST" ? markFound(item) : openClaim(item);
}

function itemDetails(item) {
  const found = item.status === "FOUND";
  const matches = java.findMatches(item.id);
  let button = "";
  if (item.status === "LOST") {
    button = html`<button class="button main">${icon("check")}${item.myReport ? "I got it back" : "I found this item"}</button>`;
  } else if (found && !item.mine && item.place === 0) {
    button = html`<button class="button main">${icon("person")}Claim this item</button>`;
  }
  return html`<a class="button back" href="#items">${icon("back")}Back to the list</a>
    <div class="details-top">${tag(item.id, "big")}${statusLabel(item.status)}</div>
    <h3>${item.name}</h3>
    ${details(
      ["You have this item", item.mine ? (item.waiting ? item.waiting + " waiting on the Claims page." : "Nobody has claimed it yet.") : ""],
      ["Your claim", item.place ? "Number " + item.place + " in the queue." : ""],
      ["Returned to", item.returnedTo],
      ["Place and date", item.location + ", " + showDate(item.date)],
      ["Category", item.category],
      // Otherwise anyone could copy it into a false claim
      ["Description", item.secret ? "Hidden. The owner must describe the item in the claim." : item.description],
      ["Reported by", item.reporter],
      ["Found by", item.finder])}
    ${matches.length ? html`${cardTitle("Possible matches", "Heap")}${matchRows(matches)}` : ""}${button}`;
}

async function markFound(item) {
  const title = item.myReport ? "Is it back with you?" : "Did you find it?";
  const text = item.myReport ? "It will be marked as returned to you. This cannot be undone."
    : "Claims for it will come to you, and you decide who gets it. This cannot be undone.";
  if (await ask(title, text, "Yes")) {
    java.markFound(item.id);
    showList();
    showPage();
    showMessage(item.myReport ? item.name + " is back with you." : "Thank you. " + item.name + " is marked as found.");
  }
}

function openClaim(item) {
  dialog.innerHTML = html`<form novalidate><h3>Claim ${item.name}</h3><p>As ${java.getUserName()}, ${java.getRollNo()}</p>
    ${textField("contact", "Phone or email", "", "off", java.getMyContact())}
    ${field("proof", "Proof of ownership", "For example: a mark on it, or what is inside.",
      html`<textarea id="proof" name="proof" rows="3" aria-describedby="proof-hint"></textarea>`)}
    <div class="buttons"><button type="button" class="button">Cancel</button>
    <button class="button main">Submit claim</button></div></form>`.text;
  dialog.onclose = null;
  dialog.querySelector("[type=button]").onclick = () => dialog.close();
  onSend(dialog.querySelector("form"), {
    contact: "Enter a phone number or email.", proof: "Describe something that proves it is yours."
  }, values => {
    const problem = java.submitClaim(item.id, values.contact, values.proof);
    if (problem) {
      showError("proof", problem);
      return;
    }
    dialog.close();
    showPage();
    showMessage("Claim submitted. It is number " + java.findItem(item.id).waiting + " in the queue.");
  });
  dialog.showModal();
}


// ---------- Report an item ----------

function showReport(main, part) {
  const status = part === "FOUND" ? "FOUND" : "LOST";
  const today = java.getToday();
  main.innerHTML = html`${pageTitle("Report an item", "Tell us what was lost or found, and where.")}
    <div class="columns"><form class="card" novalidate><div class="form-grid">
      <div class="options wide"><button type="button" data-status="LOST">I lost something</button>
        <button type="button" data-status="FOUND">I found something</button></div>
      ${textField("name", "Item name", "For example: Black backpack")}
      ${field("category", "Category", "", html`<select id="category" name="category">
        ${[...java.getCategories()].map(name => html`<option>${name}</option>`)}</select>`)}
      ${textField("location", "Location", "")}
      ${field("date", "Date", "", html`<input id="date" name="date" type="date" value="${today}" max="${today}"
        aria-describedby="date-hint">`)}
      <div class="wide">${field("description", "Description (optional)", "",
        html`<textarea id="description" name="description" rows="3" aria-describedby="description-hint"></textarea>`)}</div>
      ${textField("contact", "Phone or email", "", "off", java.getMyContact())}
      </div><button class="button main">${icon("plus")}Add report</button></form>
    <div class="side"><div class="card"><h2>Item tag</h2><svg class="preview" viewBox="0 0 290 134"></svg>
        <small>Keep this ID to search for the item later.</small></div>
      <div class="card">${cardTitle("Is it already here?", "Heap")}<div id="matches"></div></div></div></div>`.text;

  const form = find("form");
  for (const button of form.querySelectorAll(".options button")) {
    button.onclick = () => setStatus(form, button.dataset.status);
  }
  onSend(form, { name: "Enter the item name.", location: "Enter where it was lost or found.",
    date: "Choose the date.", contact: "Enter a phone number or email." }, addReport);
  form.addEventListener("input", () => showPreview(form));
  setStatus(form, status);
  if (!phone.matches) form.elements.name.focus();
}

function setStatus(form, status) {
  const lost = status === "LOST";
  form.dataset.status = status;
  for (const button of form.querySelectorAll(".options button")) {
    button.setAttribute("aria-pressed", button.dataset.status === status);
  }
  setHint("location", (lost ? "Where you last had it." : "Where you found it.") + " For example: Library");
  setHint("description", lost ? "Colour, brand or anything that identifies it."
    : "Kept secret. The owner must describe it to claim it.");
  showPreview(form);
}

function setHint(name, text) {
  const hint = document.getElementById(name + "-hint");
  hint.dataset.hint = text;
  if (!document.getElementById(name).hasAttribute("aria-invalid")) hint.textContent = text;
}

// The tag shows what the student is typing, and the matches show items like it
function showPreview(form) {
  const values = Object.fromEntries(new FormData(form));
  const shorten = (text, length) => text.length > length ? text.slice(0, length - 3).trim() + "..." : text;
  find(".preview").innerHTML = html`<path class="tag-shape" d="M34.5 .5h254v132h-254l-34-34v-64z"/>
    <circle class="tag-hole" cx="33" cy="66" r="11"/><text x="64" y="28">SSUET Lost &amp; Found</text>
    <text class="tag-id" x="62" y="64">${java.getNextItemId()}</text>
    <text x="64" y="92" style="font-size: 16px; font-weight: 600">${shorten(values.name || "Item name", 24)}</text>
    <text x="64" y="114">${shorten(values.location || "Location", 32)}</text>`.text;
  find("#matches").innerHTML = toHtml(matchRows(
    java.findMatchesFor(form.dataset.status, values.name, values.category, values.location, values.date),
    "Type a name and place to see items like it."));
}

function addReport(values) {
  if (values.date > java.getToday()) {
    showError("date", "The date cannot be in the future.");
    return;
  }
  const id = java.reportItem(find("form").dataset.status, values.name, values.category,
    values.description, values.location, values.date, values.contact);
  filter = { text: "", status: "", category: "" };
  goTo("items/" + id);
  showMessage("Report added with ID " + id + (java.findMatches(id).length ? ". Look at the possible matches." : "."));
}


// ---------- Claims ----------

// "part" is the ID of the item whose first claim is shown
function showClaims(main, part) {
  const claims = [...java.getClaimsToDecide()];
  // Only the first claim of an item can be decided. The later ones have to wait.
  const claim = claims.find(claim => claim.itemId === Number(part)) ?? claims[0];
  main.innerHTML = html`${pageTitle("Claims", "You decide claims for items you found, earliest first.")}
    <div class="columns"><div class="card">${claim ? claimDetails(claim) : html`<h3>No claims for you</h3><br>
      ${details(["Your items", "Claims for items you found will wait here."],
        ["Something is yours?", "Open it in All items and submit a claim."])}`}</div>
    <div class="card">${cardTitle("Waiting for you", "Queue")}${claims.map(other =>
      html`<a class="row" href="#claims/${other.itemId}" ${other.id === claim.id ? html`aria-current="true"` : ""}>
        <span class="place">${other.place}</span>
        <span class="grow"><strong>${other.name}</strong><small>${other.rollNo}</small></span>
        ${tag(other.itemId, "small")}</a>`)}</div></div>`.text;
  if (!claim) return;
  find("#reject").onclick = () => decide(claim, false);
  if (find("#approve")) find("#approve").onclick = () => decide(claim, true);
}

function claimDetails(claim) {
  const item = java.findItem(claim.itemId);
  const returned = item.status === "RETURNED";
  return html`<div class="claim-title"><h3>Claim ${claim.id} for item</h3>${tag(item.id, "big")}${statusLabel(item.status)}</div>
    <div class="claim"><div><h2>The item</h2>${details(["Name", item.name],
        ["Description", claim.itemDescription || "None given"], ["Location", item.location],
        ["Date", showDate(item.date)], ["Reported lost by", claim.owner])}</div>
      <div><h2>The student</h2>${details(["Name", claim.name], ["Roll number", claim.rollNo],
        ["Contact", claim.contact], ["Proof of ownership", claim.proof])}</div></div>
    <p class="advice">${returned ? "This item is already returned, so reject this."
      : "Does the proof fit the description of the item?"}</p>
    <div class="buttons"><button class="button" id="reject">${icon("cross")}Reject claim</button>
      ${returned ? "" : html`<button class="button main" id="approve">${icon("check")}Approve and return item</button>`}</div>`;
}

async function decide(claim, approve) {
  if (approve && !await ask("Give it to " + claim.name + "?",
      claim.itemName + " will be marked as returned. This cannot be undone.", "Approve")) {
    return;
  }
  const returned = java.processNextClaim(claim.itemId, approve);
  showPage();
  showMessage(returned ? "Item " + claim.itemId + " is returned to " + claim.name + "."
    : "Claim " + claim.id + " is rejected.");
}


// ---------- My activity ----------

function showActivity(main) {
  const reports = [...java.getMyReports()];
  const claims = [...java.getMyClaims()];
  main.innerHTML = html`${pageTitle("My activity", "What you reported, and what happened to your claims.")}
    <div class="columns"><div class="card recent"><div class="card-title"><h2>Your reports</h2></div>${reports.map(itemRow)}
      ${reports.length ? "" : html`<p class="grey">You have not reported anything yet.</p>`}</div>
    <div class="card"><div class="card-title"><h2>Your claims</h2></div>${claims.map(claimRow)}
      ${claims.length ? "" : html`<p class="grey">You have not claimed anything yet.</p>`}</div></div>`.text;
}

// One claim of this student, with its result and what to do next
function claimRow(claim) {
  let result = "Not approved";
  let next = claim.itemStatus === "FOUND" ? "You can claim again with better proof." : "The item is not available any more.";
  let color = "--red";
  if (claim.status === "WAITING") {
    result = "Number " + claim.place + " in the queue";
    next = "The finder checks your proof.";
    color = "--tag-text";
  } else if (claim.status === "APPROVED") {
    result = "Approved";
    next = "Collect it from " + claim.holder + ".";
    color = "--green";
  }
  return html`<a class="row" href="#items/${claim.itemId}">${tag(claim.itemId, "small")}
    <span class="grow"><strong>${claim.itemName}</strong><strong style="color: var(${color}); font-size: 13px">${result}</strong>
    <small>${next}</small></span></a>`;
}


// ---------- How it works ----------

// Address, name, what the app uses it for, how fast it is, and the method that draws it
const STRUCTURES = [
  ["map", "Hash map", "Finds an item by its ID without looking at the others.",
    "Find, add and remove are O(1) on average. IDs in the same place are linked in a chain, "
    + "and the table grows when it is more than 75% full.", drawHashMap],
  ["list", "Linked list", "Keeps all the items in the order they were reported.",
    "Adding at the end is O(1). Searching by name is O(n), because every item is checked.", drawLinkedList],
  ["stack", "Stack", "Shows the newest reports and undoes the last one.",
    "Last in, first out. Adding (push) and taking off (pop) are O(1).", drawStack],
  ["queue", "Queue", "Each item has its own queue of claims, so the earliest claim is decided first.",
    "First in, first out. Joining and leaving are O(1).", drawQueues],
  ["heap", "Heap", "Ranks the items that look like a lost or found one, best match on top.",
    "The top is always the highest score. Adding and taking out the best are O(log n).", drawHeap]
];

function showStructures(main, part) {
  const [address, , title, text, draw] = STRUCTURES.find(structure => structure[0] === part) ?? STRUCTURES[0];
  main.innerHTML = html`${pageTitle("How it works", "The data structures behind the app, live.")}
    <div class="options structures">${STRUCTURES.map(other =>
      html`<button data-part="${other[0]}" aria-pressed="${other[0] === address}">${other[1]}</button>`)}</div>
    <div class="card"><h2>${title}</h2><p class="grey">${text}</p><div class="drawing">${draw()}</div></div>`.text;
  for (const button of app.querySelectorAll(".structures button")) {
    button.onclick = () => {
      goTo("structures/" + button.dataset.part);
    };
  }
}

function drawHashMap() {
  const places = [...Array(java.getTableLength()).keys()];
  return html`<small>${java.getAllItems().length} items in ${places.length} places. Place = ID % ${places.length}.</small>
    <div class="table">${places.map(place => html`<div class="chain"><span class="index">${place}</span>
      ${[...java.getChain(place)].map(id => html`${icon("arrow")}${tag(id, "small")}`)}</div>`)}</div>`;
}

function drawLinkedList() {
  const items = [...java.getAllItems()];
  if (items.length === 0) return html`<small>There are no items now, so the list is empty.</small>`;
  const last = items.length - 1;
  return html`<div class="linked">${items.map((item, i) => html`<span><span>
    <small>${i === 0 ? "head" : i === last ? "tail" : ""}</small>${tag(item.id, "small")}</span>
    ${i < last ? icon("arrow") : ""}</span>`)}</div>`;
}

function drawStack() {
  const items = [...java.getRecent(10)];
  const hidden = java.getAllItems().length - items.length;
  return html`<div class="stack">${items.map((item, i) => html`<div><small>${i === 0 ? html`top ${icon("arrow")}` : ""}</small>
    ${tag(item.id, "small")}${item.name}</div>`)}
    <div><small></small><small>${hidden > 0 ? "and " + hidden + " more below" : "bottom of the stack"}</small></div></div>`;
}

// One queue for each item. Shows no names, because only the finder may see who claimed the item.
function drawQueues() {
  const items = [...java.getAllItems()].filter(item => item.waiting > 0);
  if (items.length === 0) return html`<small>No claims are waiting now, so all the queues are empty.</small>`;
  return items.map(item => html`<div class="queue">${tag(item.id, "small")}<small>front</small>
    ${[...java.getClaimIds(item.id)].map((id, i) => html`${i > 0 ? icon("arrow") : ""}
      <span class="chip ${item.status}">Claim ${id}</span>`)}</div>`);
}

function drawHeap() {
  // The newest item with two matches or more, because one match alone does not look like a heap
  let item = null;
  let heap = [];
  for (const other of [...java.getAllItems()].reverse()) {
    const matches = [...java.getHeap(other.id)];
    if (heap.length < 2 && matches.length > heap.length) {
      heap = matches;
      item = other;
    }
  }
  if (!item) return html`<small>No lost item looks like a found one now, so the heap is empty.</small>`;

  heap = heap.slice(0, phone.matches ? 7 : 15);   // more do not fit on the screen
  const width = phone.matches ? 300 : 620;
  const height = Math.ceil(Math.log2(heap.length + 1)) * 78 - 20;
  return html`<small>Matches for item ${item.id}, ${item.name}</small>
    <svg class="heap" width="${width}" height="${height}">${drawNode(heap, 0, 0, width, 6)}</svg>
    <small>The same heap as an array:</small>
    <div class="array">${heap.map((match, i) => html`<div><b>${match.score}</b><small>${i}</small></div>`)}</div>`;
}

// Draws the match in the middle between left and right, and then its children below it.
// The children of index i are at 2i + 1 and 2i + 2.
function drawNode(heap, i, left, right, y) {
  if (i >= heap.length) return "";
  const x = (left + right) / 2;
  const line = (child, childX) => child < heap.length
    ? html`<line x1="${x}" y1="${y + 46}" x2="${childX}" y2="${y + 78}"/>` : "";
  return html`${line(2 * i + 1, (left + x) / 2)}${line(2 * i + 2, (x + right) / 2)}
    <g transform="translate(${x - 32} ${y}) scale(.91)">${tagShape(heap[i].item.id)}</g>
    <text class="score" x="${x}" y="${y + 42}">score ${heap[i].score}</text>
    ${drawNode(heap, 2 * i + 1, left, x, y + 78)}${drawNode(heap, 2 * i + 2, x, right, y + 78)}`;
}


// ---------- Start ----------

const loading = document.getElementById("loading");
try {
  const shown = new Promise(done => setTimeout(done, 1100));   // the time the gold ring needs to fill
  java = await import("./lostfound.js");
  java.start();
  await shown;
  showLogin();
  loading.className = "done";
  addEventListener("hashchange", showPage);
  // Another tab has changed something, so this one reads it again. A form that is being filled in stays.
  addEventListener("storage", () => {
    java.start();
    if (!dialog.open && !location.hash.startsWith("#report")) showPage();
  });
} catch (error) {
  console.error(error);
  loading.className = "stopped";
  document.getElementById("text").textContent = java ? "The saved items in this browser could not be read."
    : "The app could not start. Check your internet connection and reload the page.";
}
