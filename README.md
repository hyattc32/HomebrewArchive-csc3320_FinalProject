# The Homebrew Archive

## Project Overview

The Homebrew Archive is an application that provides a centralized database for creating, browsing, editing, and managing custom Dungeons & Dragons (D&D) content. Users can create homebrew entries across several categories, including backgrounds, feats, magic items, species, spells, and subclasses.

Each homebrew entry can include a name, description, and multiple abilities. Users can also choose whether an entry is published or unpublished. Published entries are available for other users to view, while unpublished entries remain restricted to their creator.

The application uses a MySQL relational database to store user accounts, homebrew entries, categories, and abilities. Java Database Connectivity (JDBC) connects the database to the Java Swing desktop interface.

## Features

- **User Selection:** Select an existing user when launching the application or create a new user.
- **Browse Homebrew:** View homebrew entries stored in the database.
- **Search and Filter:** Search entries and filter them by category.
- **View Details:** Select an entry to view its description and associated abilities.
- **Create Homebrew:** Add new entries with a name, category, description, and optional abilities.
- **Edit Homebrew:** Modify existing entries created by the currently selected user.
- **Publish Entries:** Choose whether an entry is publicly visible or restricted to its creator.
- **Delete Homebrew:** Delete entries, with deletion restricted to their original creator.
- **Print Entries:** Print the currently selected homebrew entry.

## Technologies Used

- **Java:** Application logic and object-oriented programming.
- **Java Swing:** Desktop graphical user interface.
- **MySQL:** Relational database management system.
- **JDBC:** Database connectivity between Java and MySQL.
- **MySQL Connector/J 8.4.0:** JDBC driver used to connect Java to MySQL.
- **Visual Studio Code:** Development environment.

## Prerequisites

Before installing the application, ensure the following software is installed:

1. **Java Development Kit (JDK) 11 or later**
   - Required to compile and run the Java application.
   - Verify the installation by running:
     ```bash
     java -version
     javac -version
     ```

2. **MySQL Server 8.0 or later**
   - Required to create and host the application's database.

3. **MySQL Workbench**
   - Recommended for executing the provided SQL scripts and managing the database.

4. **Git (optional)**
   - Required only if cloning the project directly from its repository.

The MySQL Connector/J 8.4.0 library is included in the project's `lib` directory, so it does not need to be downloaded separately.

## Installation and Setup

### 1. Obtain the Project

Clone the repository:

```bash
git clone https://github.com/hyattc32/FlashcardFiles-csc2210_FinalProject
```

Alternatively, download the project as a ZIP file and extract it to your desired location.

Open the extracted `HomebrewArchive-csc3320_FinalProject` folder in Visual Studio Code or another Java development environment.

### 2. Create the MySQL Database

Open MySQL Workbench and connect to your local MySQL Server instance.

Navigate to the following SQL file in the project:

```text
database/database_setup.sql
```

Open the file in MySQL Workbench and execute the entire script.

This script creates the `finalproj_db` database and the following tables:

| Table | Purpose |
|---|---|
| Users | Stores application users. |
| Categories | Stores the available homebrew categories. |
| Homebrews | Stores homebrew entries and their associated creators and categories. |
| Abilities | Stores abilities associated with individual homebrew entries. |
| SavedHomebrews | Provides a database structure for saved homebrew entries. |

The script also inserts the six default homebrew categories:

- Background
- Feat
- Magic Item
- Species
- Spell
- Subclass

### 3. Insert Starter Data

To populate the database with sample users and homebrew entries, execute:

```text
database/insert_starter_values.sql
```

Run this script after executing `database/database_setup.sql`.

The starter data includes:
- Three sample users.
- Twelve sample homebrew entries.
- Twelve associated abilities.

The sample users are Chloe, User1, and User2. Their email and password fields are left NULL because full account authentication is not implemented.

The `SavedHomebrews` table is intentionally left empty.

**Note:** Execute the starter data script only once when initially setting up the database. Running it repeatedly will attempt to insert duplicate usernames and may result in errors.

If you prefer to start with an empty database, you can skip this step. The application allows users to create new users and homebrew entries through its interface.

### 4. Create the Application Database User

The application connects to MySQL using a dedicated database account rather than requiring the MySQL root account.

Open:

```text
database/create_app_user.sql
```

Before executing the script, replace the password placeholder:

```sql
IDENTIFIED BY 'CHANGE_THIS_TO_A_SECURE_PASSWORD';
```

with a password of your choice.

Execute the updated script in MySQL Workbench using an account with permission to create users and grant privileges.

This creates the following MySQL account:

```text
Username: homebrew_app
Host: localhost
```

The account receives the following permissions on `finalproj_db`:

- SELECT
- INSERT
- UPDATE
- DELETE

These permissions allow the application to perform its normal database operations without granting it permission to modify the database structure.

**Important:** Remember the password you selected. It will be needed when configuring the application's environment variables.

### 5. Configure Environment Variables

The application retrieves its MySQL credentials through environment variables rather than storing the password directly in the source code.

The following variables must be configured:

| Variable | Value |
|---|---|
| DB_USER | homebrew_app |
| DB_PASSWORD | The password selected in Step 4 |

#### Windows PowerShell

Open a new PowerShell terminal in Visual Studio Code.

Enter the following commands, replacing the password placeholder with the password you selected:

```powershell
$env:DB_USER = "homebrew_app"
$env:DB_PASSWORD = "YOUR_PASSWORD_HERE"
```

These commands configure the variables for the current terminal session.

**Important:** Keep the same terminal session open when compiling and running the application. If you close the terminal, you will need to configure the variables again.

#### macOS / Linux

Open a terminal and enter:

```bash
export DB_USER="homebrew_app"
export DB_PASSWORD="YOUR_PASSWORD_HERE"
```

These variables will remain available in that terminal session.

### 6. Compile the Java Application

Open a terminal in the project's root directory:

```text
HomebrewArchive-csc3320_FinalProject/
```

The project includes the MySQL JDBC driver at:

```text
lib/mysql-connector-j-8.4.0.jar
```

Create the compiled output directory if it does not already exist.

#### Windows PowerShell

```powershell
New-Item -ItemType Directory -Force -Path bin

javac -cp "lib\mysql-connector-j-8.4.0.jar" -d bin src\*.java
```

#### macOS / Linux

```bash
mkdir -p bin

javac -cp "lib/mysql-connector-j-8.4.0.jar" -d bin src/*.java
```

If compilation succeeds, the compiled `.class` files will be placed in the `bin` directory.

### 7. Run the Application

After successfully compiling the project, launch the application from the same terminal session.

#### Windows PowerShell

```powershell
java -cp "bin;lib\mysql-connector-j-8.4.0.jar" Main
```

#### macOS / Linux

```bash
java -cp "bin:lib/mysql-connector-j-8.4.0.jar" Main
```

The application should open with a user selection window.

Select an existing user or choose **Create New User** to add a new user to the database.

After selecting a user, the main application window will open.

### Source Code Overview

- **Main.java:** Application entry point. Opens the user selection window and launches the main interface.
- **MainWindow.java:** Builds the main application interface and handles user interactions, including browsing, searching, creating, editing, deleting, and printing homebrew entries.
- **ChooseUserDialog.java:** Allows users to select an existing user or create a new one.
- **AddHomebrewDialog.java:** Provides the form used to create and edit homebrew entries and their abilities.
- **DatabaseConnection.java:** Establishes connections to the MySQL database using JDBC.
- **Homebrew.java:** Represents a homebrew entry.
- **Ability.java:** Represents an ability associated with a homebrew entry.
- **User.java:** Represents an application user.
- **HomebrewDAO.java:** Handles database operations involving homebrew entries.
- **AbilityDAO.java:** Handles database operations involving abilities.
- **CategoryDAO.java:** Handles database operations involving homebrew categories.
- **UserDAO.java:** Handles database operations involving users.

## Database Configuration

The application connects to the following local MySQL database:

```text
Database: finalproj_db
Host: localhost
Port: 3306
```

The JDBC connection URL is defined in `DatabaseConnection.java`:

```java
jdbc:mysql://localhost:3306/finalproj_db
```

If your MySQL Server uses a different port or host, update the connection URL accordingly.

Database credentials should be configured through the `DB_USER` and `DB_PASSWORD` environment variables, as described in the installation instructions.

## Project Limitations

- Full user authentication and password management are not yet implemented.
- Users are selected through the application's user selection interface rather than a traditional login system.
- Email and password fields in the database are currently unused and may remain NULL.
- The SavedHomebrews database table is included in the schema, but the saved-homebrew functionality is not fully implemented.

---

**Course:** CSC3320 – Database Systems  
**Project:** The Homebrew Archive  
**Institution:** Milwaukee School of Engineering
