# Voyara – Tour Booking System

Voyara is a Java Swing desktop application that connects tourists with travel companies. Tourists can browse and book tour packages, submit custom trip requests and rate companies. Travel companies can publish and manage their packages. An administrator oversees the whole platform.

The project is built as a Data Structures and Algorithms exercise: all records are stored in hand-written linked lists, queues and stacks, without using `java.util` collections.

## Features

**Tourist**
- Browse and filter available tour packages
- Book a package and view personal booking history
- Submit a custom trip request to a travel company
- Rate and review travel companies

**Travel Company**
- Register an account (subject to admin approval)
- Add new trips with destination, duration, hotel, facilities, pickup point and price
- Update hotel and price details of existing packages
- Review incoming custom requests from tourists

**Administrator**
- Approve, flag or remove travel companies (removing a company also removes its packages)
- View platform statistics and company activity reports
- Monitor tourist activity

**General**
- Role-based login (Admin, Tourist, Company)
- Company ratings calculated from tourist reviews
- Automatic removal of expired requests
- Modern navy and teal interface built with Swing

## Data Structures Used

| Structure | Used for |
|---|---|
| Singly linked list | Accounts, packages, bookings |
| Queue (FIFO) | Custom trip requests |
| Stack (LIFO) | Reviews |

## Technologies

- Java (JDK 8 or later)
- Swing and AWT (`javax.swing`, `java.awt`)

## Getting Started

1. Install the Java Development Kit (JDK 8 or later).
2. Clone the repository:
   ```bash
   git clone https://github.com/<your-username>/Voyara-Tour-Booking-System.git
   cd Voyara-Tour-Booking-System
   ```
3. Compile and run:
   ```bash
   javac Voyara.java
   java Voyara
   ```

## Demo Login

| Role | Username | Password |
|---|---|---|
| Admin | admin | admin*** |

Tourist and company accounts can be created from the login screen. These credentials are for demonstration only.

## Project Structure

```
Voyara-Tour-Booking-System/
├── Voyara.java      # Application source code
└── README.md
```

## Possible Improvements

- Store data in a database or file so records persist between sessions
- Hash passwords instead of storing plain text
- Split the single source file into separate classes and packages

## Author

**Minahil Fatima**
Data Science student
GitHub: [@minahilfatima-ds](https://github.com/minahilfatima-ds)
