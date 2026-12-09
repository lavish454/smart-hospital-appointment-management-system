# Smart Hospital Appointment Management System

A console based appointment management system written in Core Java. It supports doctor and patient lookup, appointment booking and cancellation, and hospital reports.

## Requirements

- Java 21 or later

## Run

From this directory, compile and run the application:

```text
javac -d out src/Main.java
java -cp out Main
```

Appointments are kept in memory and are cleared when the application exits.

## Sample patients

The assessment provides doctor records but does not list patient records. The program uses these sample patient IDs:

| Patient ID | Name |
| --- | --- |
| 201 | Rahul |
| 202 | Ananya |
| 203 | Vivek |
| 204 | Sneha |
| 205 | Arjun |

## Features

- List doctors and search by specialization
- Find patients by ID
- Filter and sort doctors by consultation fee
- Book appointments using patient and doctor IDs
- Prevent overlapping bookings for the same doctor
- Search, list, and cancel appointments
- View appointments scheduled for the current date
- Generate appointment and revenue reports, including an asynchronous report
