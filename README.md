# Family Tree Application

A comprehensive family tree management web application built with Spring Boot 3.x, Thymeleaf, and D3.js for visualization.

## Features

- **Family Tree Visualization**: Interactive D3.js visualization of family relationships
- **User Management**: Role-based access control (ADMIN, VIEWER)
- **Data Management**: CRUD operations for persons, marriages, and family links
- **Multi-language Support**: French and English interfaces
- **Responsive Design**: Bootstrap-based UI that works on all devices
- **Enhanced Family Tree Navigation**: Clickable nodes to navigate between family members

## Architecture

### Core Components

1. **Models**:
   - `User`: Authentication and authorization data
   - `Person`: Individual family members with personal information
   - `Marriage`: Marriage relationships between two people
   - `FamilyLink`: Parent-child relationship links

2. **Repositories**: JPA repositories for data persistence using Spring Data JPA

3. **Services**:
   - `GraphService`: Family tree construction and data retrieval logic
   - `UserService`: User authentication and role management

4. **Controllers**:
   - `HomeController`: Main application pages
   - `GraphController`: Family tree visualization
   - `AdminController`: Admin panel for data management
   - `AdminUserController`: User management functionality

### Database Schema

The application uses a MySQL database with the following tables:
- `users` (User management)
- `persons` (Family members)
- `marriages` (Marriage relationships)
- `family_links` (Parent-child relationships)

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.6+
- Docker and docker-compose (for local development)

### Installation

1. Clone the repository:
