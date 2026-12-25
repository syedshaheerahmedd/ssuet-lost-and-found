# SSUET Lost & Found System

A Java desktop app and website that record lost and found items on campus, show the ones that look alike, and return them through a claim queue.
It is a semester project for Data Structures and Algorithms (DSA).

Try it in the browser: https://ssuet-lost-and-found.vercel.app

## Data structures

All five are written by hand in `src/lostfound`, without `java.util` collections.

| Structure | File | Used for | Cost |
| --- | --- | --- | --- |
| HashMap | `MyHashMap.java` | Search by item ID, find the claim queue of an item, and find an account by roll number | O(1) on average. The table grows when it is more than 75% full |
| Queue | `MyQueue.java` | Claim requests of one item, earliest first. Each item has its own queue | O(1) add and remove |
| LinkedList | `MyLinkedList.java` | List of all items | O(1) add, O(n) remove |
| Stack | `MyStack.java` | Recent items and undo | O(1) push and pop |
| Heap | `MyHeap.java` | Ranks the items that look like a lost or found one, best match on top | O(log n) add and remove |

`LostFoundSystem.java` uses all five and holds the rules. The screens are in `src/lostfound/ui`. The How it works screen draws each structure with the data that is in it now.

## How to run

You need JDK 17 or newer.

On Windows, double-click `run.bat`.

On a phone or an upright tablet, use the website.

To run the tests after that:

```
java -cp out lostfound.SelfTest
```

## The website

The website runs the same Java classes, so it uses the same five structures. TeaVM turns them into JavaScript, and nothing is loaded from other servers.

- `website/java` connects the page to the Java classes, and has the SHA-256 that TeaVM does not have.
- `website/public` is the website itself: `app.js` draws the screens, and `lostfound.js` is the Java code after TeaVM.
- After a change in the Java code, run `website/build.bat` (it needs JDK 17 or newer, and downloads TeaVM the first time), and then `node test.mjs` in `website` (it needs Node.js) to check the result.
- A change to a Swing screen in `src/lostfound/ui` does not reach the website. Make the same change in `website/public/app.js` too.
- To publish, run `vercel deploy --prod` from `website/public`. Vercel is not connected to GitHub, so a push does not update the website.

## Finding an item

- The search box on All items takes an item ID, or words from the name, category and place in any order. The words can be combined with a status and a category.
- A lost item is compared with all the found ones, and a found item with all the lost ones. Points: 35 for a shared word in the name (45 for two or more), 25 for the same category, 20 for a shared word in the place, and 10 if it was found within 14 days after it was lost.
- 50 points or more is a possible match, and 80 or more is a strong one. The matches show while you type a report, on the item, and on the dashboard.
- My activity shows your own reports, and the result of each of your claims.

## Accounts

- Every student creates an account with a name, roll number and password, then logs in with the roll number.
- There is one kind of account. Every student can report items, claim them, and decide the claims for items they found.
- In the desktop app, accounts are saved in `ssuet-lost-found-accounts.txt` in your home folder. The file has a salted hash of each password, never the password itself.
- The website saves the accounts, items and claims in the storage of the browser. Two open tabs show the same data.
- There is no password reset. Deleting that file removes all the accounts.

## Saved data

- In the desktop app, items and claims are saved in `ssuet-lost-found-items.txt` in your home folder after every change. They load again when the app starts.
- The website keeps items and claims in the browser storage instead, so each browser has its own.
- The file is plain text and has the phone numbers and proofs that students typed. Do not share it.
- The sample items appear only when this file does not exist. Delete the file to start again.
- `DataFile.java` reads and writes the file. The data then goes back into the structures.

## Rules

- A claim always uses the name and roll number of the student who is logged in.
- Only a found item can be claimed.
- A student cannot wait twice for the same item.
- Only the student who found an item can see and decide its claims. That is the student who reported it as found, or who marked a lost item as found.
- The finder cannot claim the item.
- A student who finds their own lost item marks it as found, and it is returned to them without a claim.
- The sample items were found by people without an account, so any student can decide those claims, but not their own.
- Claims for one item are checked in the order they arrive. They do not wait for the claims of other items. The first approved claim gets the item, and the item keeps that student's details.
- The description of a found item is hidden on the All items screen, so it is harder to copy into a false claim. Searching and matching do not use it either.
- A rejected claim stays in My activity, and the student can claim the item again.
- The last report can be undone by the student who made it, unless the item has a pending claim or was returned.

## Limits

- Open only one copy of the app at a time. If two are open, the last one to save replaces the other's changes.
- Matching compares words, so "AirPods" and "earbuds" do not count as a similar name.
- If the finder never logs in again, the claims for that item keep waiting.
- There is no server, so every computer (and every browser on the website) has its own accounts, items and claims.
- The app cannot check that a roll number really belongs to the student who signs up.
