# Clinic Management System

A console-based clinic management system built for **BMCS2063 Data Structures and Algorithms**. The system manages patients, doctors, rooms, appointments, consultations, treatments, prescriptions, payments, and a walk-in patient queue — all backed by a hand-built generic data structure (`CustomizeADT`) instead of `java.util` collections, as a demonstration of core DSA concepts (linked lists, stacks, queues, hash-map-style key/value storage, and merge sort).

## Features

- **Role-based console menus** for Admin, Doctor, Patient, and Pharmacy users
- **Patient management** — registration, profile editing, search, and sorting
- **Doctor management** — registration, profile editing, and weekly schedules with working-hour and overlap validation
- **Room management** — allocation, occupancy tracking, and availability
- **Appointment booking** — with doctor/room double-booking conflict detection
- **Walk-in queue** — ticket issuing, FIFO processing, and per-patient targeted dequeue
- **Consultations** — diagnosis, prescribed medicine, follow-up dates, and auto-linked treatment records
- **Treatments & prescriptions** — cost tracking, medicine stock deduction on dispense
- **Billing** — itemized, auto-aggregated patient bills covering consultation fees, treatment costs, and medicine costs
- **Sorting utilities** throughout (by name, date, ID, status, etc.) via a custom merge sort implementation
- **Flat-file persistence** — all data is saved to and loaded from plain text files under `src/data/`, no external database required

## Architecture

The codebase follows a layered design:

```
src/
├── customizeADT/         Custom generic ADT (list/stack/queue/map hybrid) + merge sort
├── entity_interface/      Interfaces for each domain entity
├── entity_implementation/ Concrete entity classes (Patient, Doctor, Room, Consultation, ...)
├── dao/                   File-based persistence (load/save) per entity
├── manager/                Business logic layer (validation, booking rules, billing, etc.)
├── manager_interface/      Interfaces for the manager layer
├── boundary/                Console UI classes, one per role/entity area
├── utility/                Shared validation, report formatting, and UI helpers
├── data/                    Flat-file "database" (patients, doctors, appointments, etc.)
└── dsa_asg_new/              Application entry point (DSA_ASG_NEW_NEW.java)
```

Data flows: **boundary (UI)** → **manager (business rules)** → **dao (persistence)** → flat files, with entities passed around via their interfaces.

## Getting Started

### Prerequisites

- JDK 17 or later
- (Optional) NetBeans IDE — this project was authored as a NetBeans Ant project (`build.xml` / `nbproject/`)

### Run from the command line

```bash
# Compile
javac -d build -encoding UTF-8 $(find src -name "*.java")

# Run (from the project root, so the relative src/data paths resolve correctly)
java -cp build dsa_asg_new.DSA_ASG_NEW_NEW
```

### Run from NetBeans

Open the project folder in NetBeans and press **Run** (`F6`). The build script (`build.xml`) handles compilation via Ant.

On launch you'll be prompted to choose a role — **Patient**, **Doctor**, **Pharmacy**, or **Admin** — each leading to a dedicated menu.

## Project Structure Notes

- All persisted data lives in `src/data/*.txt` as pipe- or semicolon-delimited flat files, loaded into `CustomizeADT` instances at startup and saved back on every mutation.
- `CustomizeADT<K, V, T>` is a single generic class that doubles as a linked list, stack, queue, and key/value map, depending on which methods a given manager calls — this mirrors how a real assignment brief for a "build your own ADT" exercise is typically structured.

## Authors

Leow Kai Zhen, Liew Wai Kit, Janice Teh Li Qian
