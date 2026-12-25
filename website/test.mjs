// Checks the Java code after it was turned into JavaScript. Run it with: node test.mjs
import assert from "node:assert";
import { readFileSync } from "node:fs";

// A small copy of the browser storage
const store = {};
globalThis.localStorage = {
  getItem: key => store[key] ?? null,
  setItem: (key, text) => { store[key] = text; }
};
globalThis.window = globalThis;

// Each load is like opening the page again
let loads = 0;
async function open() {
  const app = await import("./public/lostfound.js?" + loads++);
  app.start();
  return app;
}

let app = await open();
assert.equal(app.getToday(), new Date().toLocaleDateString("sv"));   // the date of this computer
assert.equal(app.login("2024-SE-001", "not a user"), false);
assert.match(app.signUp("x", "Test", "test-only-1"), /2024-SE-041/);
assert.equal(app.signUp("2024-se-001", "Test One", "test-only-1"), "");
assert.equal(app.signUp("2024-SE-002", "Test Two", "test-only-2"), "");
assert.match(app.signUp("2024-SE-001", "Again", "test-only-3"), /already/);
app.logOut();
assert.equal(app.login("2024-SE-001", "test-only-2"), false);
assert.equal(app.login(" 2024-se-001 ", "test-only-1"), true);
assert.equal(app.getUserName(), "Test One");

// Searching
assert.equal(app.search("", "", "").length, 8);
assert.deepEqual([...app.search("CALC", "FOUND", "")].map(item => item.id), [1008, 1007]);
assert.equal(app.findItem(1003).name, "Black backpack");
assert.equal(app.findItem(9999), null);
assert.equal(app.findItem(1003).description, "", "the description of a found item is secret");
assert.ok(app.findItem(1003).secret);
assert.equal(app.findItem(1001).description, "fx-991, scratched cover");
assert.equal(app.findMatches(1001)[0].item.id, 1008 - (app.findMatches(1001)[0].score === app.findMatches(1001)[1].score ? 1 : 0));

// Report an item, claim it as another student, and decide the claim
const id = app.reportItem("FOUND", "Umbrella \"<b>\" اردو", "Other", "Red\tstripes\nand a tag", "Gate 2", app.getToday(), "0300-1");
assert.equal(id, 1009);
assert.match(app.submitClaim(id, "0300-1", "mine"), /finder/);
assert.throws(() => app.reportItem("LOST", "Pen", "Other", "", "Gate", "2099-01-01", "0300-1"));
assert.ok(app.isSaved());
app = await open();   // everything is still there after a reload
assert.equal(app.login("2024-SE-002", "test-only-2"), true);
assert.equal(app.findItem(id).name, "Umbrella \"<b>\" اردو");
assert.equal(app.submitClaim(id, "0300-2", "It has a tag"), "");
assert.match(app.submitClaim(id, "0300-2", "It has a tag"), /already/);
assert.equal(app.findItem(id).place, 1);
assert.equal(app.getMyClaims()[0].status, "WAITING");
assert.equal(app.getMyClaims()[0].itemDescription, "", "only the finder sees the description");
app.login("2024-SE-001", "test-only-1");
const claim = [...app.getClaimsToDecide()].find(claim => claim.itemId === id);
assert.equal(claim.itemDescription, "Red\tstripes\nand a tag");
assert.equal(claim.name, "Test Two");
assert.match(app.getUndoProblem(), /pending claim/);
assert.equal(app.processNextClaim(id, true), true);
assert.equal(app.findItem(id).returnedTo, "Test Two, 2024-SE-002");

// Undo
app.reportItem("LOST", "Ring", "Other", "", "Gate", app.getToday(), "0300-1");
assert.equal(app.getUndoProblem(), "");
app.undoLastReport();
assert.equal(app.findItem(1010), null);

// A full storage does not stop the app
const old = localStorage.setItem;
localStorage.setItem = () => { throw new Error("full"); };
app.reportItem("LOST", "Ring", "Other", "", "Gate", app.getToday(), "0300-1");
assert.equal(app.isSaved(), false);
localStorage.setItem = old;

assert.ok(readFileSync("public/lostfound.js").length < 700000);
if (process.argv[2]) {   // keeps the saved files, to open them with the Java app
  const { writeFileSync } = await import("node:fs");
  for (const name in store) writeFileSync(process.argv[2] + "/" + name, store[name]);
}
console.log("All checks passed.");
