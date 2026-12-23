# SSUET Lost & Found System

A Java desktop app that records lost and found items on campus and returns them through a claim queue.
It is a semester project for Data Structures and Algorithms (DSA).

Try it in the browser: https://ssuet-lost-and-found.vercel.app (the first load can take up to a minute)

## Data structures

All four are written by hand in `src/lostfound`, without `java.util` collections.

| Structure | File | Used for | Cost |
| --- | --- | --- | --- |
| HashMap | `MyHashMap.java` | Search by item ID | O(1) on average |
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

## Rules

- Only a found item can be claimed.
- A student cannot wait twice for the same item.
- Claims are checked in the order they arrive. The first approved claim gets the item, and the item keeps that student's details.
- The description of a found item is hidden, so nobody can copy it into a false claim.
- The last report can be undone, unless the item has a pending claim or was returned.

## Limits

- Data is not saved. It resets when the app closes.
- There is no login, so anyone using the app can approve claims.
