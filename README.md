# Customs Management System

## Overview
The Customs Management System is a Java-based desktop application designed for processing and managing customs declarations. The project implements a modular architecture using the Swing framework for the graphical user interface, focusing on data integrity through custom input validation and a structured service layer.

## Project Structure

### Entry Point
* **CustomsApp.java**: The main executable class that initializes the GUI and coordinates application flow.

### Data Models (`ua.customs.model`)
* **Person.java**: An abstract base class defining common attributes for individuals (name, contact details).
* **Client.java**: Represents the declarant, inheriting common traits from the Person class.
* **Inspector.java**: Represents the customs official responsible for processing declarations.
* **DeclaredItem.java**: Contains specifications, quantities, and financial values of items being declared.

### Service Layer (`ua.customs.service`)
* **CustomsManager.java**: Acts as the central logic controller. It manages the collection of declarations and handles the interaction between the UI and the underlying data models.

### Utilities and Validation (`ua.customs.util`)
The system utilizes specialized `DocumentFilter` implementations to ensure data consistency at the input level:
* **DigitFilter**: Restricts text input to integer values only.
* **DecimalFilter**: Validates floating-point numbers for currency and weight fields.
* **PhoneFilter**: Enforces specific formatting for telecommunication data entry.

---

## Technical Specifications
* **Language**: Java 11 or higher
* **GUI Framework**: Java Swing
* **Architecture**: Object-Oriented Programming (OOP) with a focus on inheritance and separation of concerns.
* **Environment**: Configured for Visual Studio Code with the Java Extension Pack.

---

## Installation and Setup

### Prerequisites
* Java Development Kit (JDK) 11+
* Visual Studio Code

### Execution
1. Clone the repository to your local machine.
2. Open the project root folder in VS Code.
3. Ensure the Java Language Server has activated.
4. Navigate to `src/ua/customs/CustomsApp.java`.
5. Press `F5` or click **Run** to launch the application.

## Build Configuration
* **Source**: Located in the `src/` directory.
* **Libraries**: External dependencies are managed in the `lib/` directory.
* **Output**: Compiled `.class` files are generated in the `bin/` directory by default.

---
