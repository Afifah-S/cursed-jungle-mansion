# Cursed Jungle Mansion
A graphical Java + MySQL adventure game demonstrating Object-Oriented Programming (OOP), JDBC, DBMS, Java Swing, database transactions, and layered architecture.

## About the Project
Cursed Jungle Mansion is a Java-based adventure game in which players explore a mysterious mansion, interact with objects, collect items, solve puzzles, and uncover secrets.
The project combines an interactive graphical interface with a MySQL database to manage game data and player progress.

## Technologies Used
- **Language:** Java 17
- **GUI:** Java Swing
- **Database:** MySQL 8
- **Database Connectivity:** JDBC
- **IDE:** IntelliJ IDEA
- **Architecture:** Layered Architecture
- **Version Control:** Git and GitHub

## Features
- Graphical user interface built using Java Swing.
- Multiple rooms to explore across different floors.
- Player inventory and item collection.
- Interactive objects and room puzzles.
- Weapons, consumables, and relics.
- Database integration using JDBC.
- Player data and leaderboard management.
- Game progress and state management.
- Object-Oriented Programming concepts.

## Project Structure
```text
CursedJungleMansion/
├── src/
│   ├── dao/
│   ├── engine/
│   ├── exception/
│   ├── interfaces/
│   ├── model/
│   ├── ui/
│   └── util/
├── assets/
├── lib/
│   └── mysql-connector-j.jar
├── sql/
├── .env.example
├── .gitignore
└── README.md
```

## Requirements
- Java Development Kit (JDK) 17
- MySQL Server 8
- IntelliJ IDEA
- MySQL Connector/J

## Database Configuration
1. Create a MySQL database named `cursed_jungle_mansion`.
2. Execute the SQL scripts provided in the `sql/` directory.
3. Create a `.env` file in the project root.
4. Configure your database credentials:

```env
DB_URL=jdbc:mysql://localhost:3306/cursed_jungle_mansion?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
DB_USERNAME=your_username
DB_PASSWORD=your_password
```

**Note:** The actual `.env` file is excluded from version control. Use `.env.example` as a reference.

## Running the Project
1. Clone or download this repository.
2. Open the project in IntelliJ IDEA.
3. Configure JDK 17.
4. Add `lib/mysql-connector-j.jar` as a project library if it is not already configured.
5. Set up the MySQL database using the provided SQL scripts.
6. Create and configure your `.env` file.
7. Run `Main.java`.

## Learning Objectives
This project demonstrates practical applications of:
- Object-Oriented Programming.
- Java Swing GUI development.
- JDBC database connectivity.
- Database Management Systems.
- SQL queries and transactions.
- Layered software architecture.
- Exception handling and game-state management.

## Author
Developed as an academic project.