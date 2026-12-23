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

To run the tests after that:

```
java -cp out lostfound.SelfTest
```

## Accounts

- The first time the app opens, it asks for a staff password and creates the staff account. Staff log in with the word `staff`.
- Students create their own account with their name, roll number and a password.
- Students can report items, claim found items and follow their own claims.
- Staff can also mark items as found, approve or reject claims, and undo the last report.
- Accounts are saved in `ssuet-lost-found-accounts.txt` in your home folder. The file has a salted hash of each password, never the password itself.
- To start again, or if the staff password is lost, delete that file. This removes all the accounts.

## Rules

- A claim always uses the name and roll number of the student who is logged in.
- Only a found item can be claimed.
- A student cannot wait twice for the same item.
- Claims are checked in the order they arrive. The first approved claim gets the item, and the item keeps that student's details.
- Students cannot see the description of a found item, so nobody can copy it into a false claim.
- The last report can be undone, unless the item has a pending claim or was returned.

## Limits

- Items and claims are not saved. They reset when the app closes.
- There is no server, so every computer (and every browser on the website) has its own accounts.
- The app cannot check that a roll number really belongs to the student who signs up.
