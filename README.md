# SSUET Lost & Found System

A Java desktop app that records lost and found items on campus and returns them through a claim queue.
It is a semester project for Data Structures and Algorithms (DSA).

Try it in the browser: https://ssuet-lost-and-found.vercel.app (the first load can take up to a minute)

## Data structures

All four are written by hand in `src/lostfound`, without `java.util` collections.

| Structure | File | Used for | Cost |
| --- | --- | --- | --- |
| HashMap | `MyHashMap.java` | Search by item ID, and find an account by roll number | O(1) on average |
| Queue | `MyQueue.java` | Claim requests, earliest first | O(1) add and remove |
| LinkedList | `MyLinkedList.java` | List of all items | O(1) add, O(n) remove |
| Stack | `MyStack.java` | Recent items and undo | O(1) push and pop |

`LostFoundSystem.java` uses all four and holds the rules. The screens are in `src/lostfound/ui`.

## How to run

You need JDK 17 or newer.

On Windows, double-click `run.bat`.

On a phone or an upright tablet, use the website. The parts of each page are then under each other and the menu is at the bottom. `Theme.phone` switches this on for screens narrower than 1000 pixels.

To run the tests after that:

```
java -cp out lostfound.SelfTest
```

## Accounts

- Every student creates an account with a name, roll number and password, then logs in with the roll number.
- There is one kind of account. Every student can report items, claim them, check claims and undo the last report.
- Accounts are saved in `ssuet-lost-found-accounts.txt` in your home folder. The file has a salted hash of each password, never the password itself.
- There is no password reset. Deleting that file removes all the accounts.

## Saved data

- Items and claims are saved in `ssuet-lost-found-items.txt` in your home folder after every change. They load again when the app starts.
- The file is plain text and has the phone numbers and proofs that students typed. Do not share it.
- The sample items appear only when this file does not exist. Delete the file to start again.
- `DataFile.java` reads and writes the file. The data then goes back into the four structures.

## Rules

- A claim always uses the name and roll number of the student who is logged in.
- Only a found item can be claimed.
- A student cannot wait twice for the same item.
- A student cannot approve their own claim. Another student must do it.
- Claims are checked in the order they arrive. The first approved claim gets the item, and the item keeps that student's details.
- The description of a found item is hidden on the All items screen, so it is harder to copy into a false claim.
- The last report can be undone, unless the item has a pending claim or was returned.

## Limits

- Open only one copy of the app at a time. If two are open, the last one to save replaces the other's changes.
- There is no server, so every computer (and every browser on the website) has its own accounts, items and claims.
- On a phone, the claim window only fits when the phone is upright.
- The app cannot check that a roll number really belongs to the student who signs up.
