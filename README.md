# SixRocketRepository
# SpaceX Rockets Repository
A thread-safe and lightweight Java library for handling SpaceX Dragon missions and the assignation of the rockets.
This library is a demonstration of the repository pattern that is fully in-memory and thus achieves state management without the need for any external database.

## Tech stack & specifications
Language: Java 17 (Compatible with 11+)

Dependencies:
* Lombok: To reduce the amount of boilerplate code.
* JUnit 5 & Mockito: For comprehensive unit testing. 

Architecture: Layered Architecture (Service Layer + Repository Interface).

Storage: In-Memory `ConcurrentHashMap` for thread-safe operations.

## Assumptions and design decisions
### 1. Mission status logic - You can't mess with physics
The Rule of Physics changes the most important bullet point of the requirements about the status of the mission to one logically consistent.
The bullet point underlined the fact that if just one rocket is in repair, then the mission is in the `PENDING` state, but I came up with the following override for the case of an active mission:
* Assumption: The status of the mission is to be considered as `IN_PROGRESS`, if there is at least one rocket of the mission which is `IN_SPACE`, even if there are other rockets on the ground that are `IN_REPAIR`.
* Reason: It is not possible to "pause" (set to Pending) a mission that has a vehicle already in orbit.

### 2. Sorting strategy
For the purposes of data export and display:
* Missions are primarily ordered by number of rockets (Descending).
* The tie is broken by the mission name (Descending Alphabetical / Z-A).
* Note: This makes it possible for missions with the same resources to be presented in a fixed order.

### 3. Thread safety
Considering the library, which is the subject of this document, is a concurrent one in principle and thus should be designed accordingly:
The state is held in a `ConcurrentHashMap`.
The Service layer takes care of complex state transitions (such as the process of assignment of a rocket and the consequent update of the mission status).
Note: In the case of a distributed system, distributed locks would be necessary. Standard synchronization is omitted here for reasons of simplicity/performance as per the requirements for a single JVM library.

## Usage example
The library is constructed in a way that requires dependencies injection. This approach makes mocking or storage implementations swapping very convenient.

Implementation example is available in Main.class.
