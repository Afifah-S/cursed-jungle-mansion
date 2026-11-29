# Cursed Jungle Mansion
A graphical Java and MySQL adventure game demonstrating Object-Oriented Programming (OOP), JDBC, DBMS concepts, Java Swing, database transactions, and layered architecture.

## About the Project
Cursed Jungle Mansion is a Java-based desktop adventure game where players explore a mysterious, multi-floor mansion, interact with objects, collect items, solve puzzles, and uncover hidden secrets.
Built using Java Swing and MySQL, the project combines interactive gameplay with database management. It demonstrates Object-Oriented Programming, JDBC connectivity, database transactions, and layered software architecture.

## Features
- Graphical user interface developed using Java Swing.
- Mansion exploration across multiple rooms and floors.
- Interactive objects and room-based challenges.
- Inventory and item management.
- Puzzles, weapons, consumables, and collectible relics.
- MySQL database connectivity using JDBC.
- Leaderboard and game-related data management.
- Structured code using Object-Oriented Programming principles.

## Technologies Used
- Java
- Java Swing
- MySQL
- JDBC
- IntelliJ IDEA
- Git and GitHub

## Project Structure
```text
CursedJungleMansion/
│
├── src/
│   ├── dao/
│   ├── engine/
│   ├── exception/
│   ├── interfaces/
│   ├── model/
│   ├── ui/
│   └── util/
│
├── assets/
│   └── Game images and resources
│
├── lib/
│   └── mysql-connector-j.jar
│
├── sql/
│   └── Database scripts
│
├── .env.example
├── .gitignore
└── README.md
```

## Requirements
- Java Development Kit (JDK)
- MySQL Server
- IntelliJ IDEA
- MySQL Connector/J

## Database Setup
The project uses MySQL to store and manage game-related information.
1. Install and start MySQL Server.
2. Open MySQL Workbench and connect to your MySQL server.
3. Open the SQL script(s) available in the project's `sql/` folder.
4. Execute the script(s) to create the required database and tables.
5. Ensure that the database name matches the one specified in your database configuration.

## Environment Configuration
The project uses environment variables to store database credentials.
1. Create a file named `.env` in the project's root directory.
2. Add the following configuration:
```env
DB_URL=jdbc:mysql://localhost:3306/cursed_jungle_mansion?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=your_actual_mysql_password
```
3. Replace `your_actual_mysql_password` with your MySQL password.
4. Ensure that the MySQL Connector/J library is included in the project dependencies.

**Note:** The actual `.env` file is excluded from the repository to protect database credentials. Use `.env.example` as a reference when configuring the project.

## Running the Project
1. Clone or download the repository.
2. Open the project in IntelliJ IDEA.
3. Ensure the required JDK is configured.
4. Set up the MySQL database using the instructions above.
5. Configure the `.env` file with your database credentials.
6. Ensure MySQL Connector/J is added to the project dependencies.
7. Locate and run `Main.java`.

## Learning Objectives
This project demonstrates the practical application of:
- Object-Oriented Programming concepts.
- Java GUI development using Swing.
- Database connectivity using JDBC.
- SQL queries and database management.
- Database transactions.
- Separation of responsibilities through layered architecture.
- Integration of Java applications with MySQL.

## Author
**Afifah Sheik**

Developed as an academic project.