# 🍳 ChefOnline 2.0

### AI-Powered Cooking and Reward Platform

**Cook smarter. Eat better. Earn rewards.**

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-green)
![React](https://img.shields.io/badge/React-Frontend-blue)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-blue)
![Gemini](https://img.shields.io/badge/Gemini-AI-purple)
![JWT](https://img.shields.io/badge/Security-JWT-red)

## 📖 About the Project

ChefOnline is a full-stack cooking platform that uses
artificial intelligence to generate personalized recipes
based on available ingredients.

Users can manage their virtual kitchen, discover recipes,
track nutritional values, prepare meals, submit food photos
for verification and earn virtual rewards.

## ✨ Features

- User registration and authentication
- JWT-based security
- AI-powered recipe generation
- Smart ingredient inventory management
- Missing ingredient detection
- Custom serving sizes from 1 to 20 people
- Calorie and nutritional analysis
- Recipe and cooking history
- AI-powered food image verification
- Administrator approval system
- Virtual wallet and reward system
- Simulated withdrawal system
- Profile management
- Secure password management
- Light and dark themes
- Responsive user interface
- Azerbaijani, English, Turkish and Russian support

## 🛠️ Technology Stack

| Backend | Frontend |
| --- | --- |
| Java 21 | React |
| Spring Boot | Vite |
| Spring Security | JavaScript |
| Spring Data JPA | HTML5 |
| PostgreSQL | CSS3 |
| Flyway | REST API |
| JWT | Responsive Design |
| Gradle | |
| Lombok | |
| Gemini AI | |
| Swagger | |
| JUnit and Mockito | |

## 🏗️ System Architecture

    React Frontend
           |
        REST API
           |
    Spring Boot Backend
           |
      Service Layer
       /         \
    Gemini AI    Repository Layer
                       |
                   PostgreSQL

## 📊 Project Statistics

| Component | Quantity |
| --- | --- |
| REST Controllers | 9 |
| API Endpoints | 31 |
| Database Tables | 8 |
| Flyway Migrations | 9 |
| Existing Unit Tests | 11 |
| Supported Languages | 4 |

## 🗄️ Database Structure

- Users
- Inventory Items
- Recipes
- Cooking Sessions
- Verifications
- Wallets
- Wallet Transactions
- Withdrawals

## 📁 Project Structure

    ChefOnline/
    ├── backend/
    │   ├── src/
    │   ├── gradle/
    │   ├── build.gradle
    │   └── README.md
    ├── frontend/
    │   ├── src/
    │   ├── public/
    │   ├── package.json
    │   └── README.md
    ├── .gitignore
    └── README.md

## 🚀 Getting Started

### Prerequisites

- Java 21
- PostgreSQL 17
- Node.js and npm
- Gemini API key

### Backend

Create a PostgreSQL database named chefonline_db
and configure the database connection.

Configure the following environment variables:

- DB_PASSWORD
- JWT_SECRET
- GEMINI_API_KEY

The default database connection uses port 5433.

Run the backend:

    cd backend
    ./gradlew bootRun

Backend URL: http://localhost:8080

### Frontend

    cd frontend
    npm install
    npm run dev

Frontend URL: http://localhost:5173

## 📡 API Documentation

Swagger UI:

http://localhost:8080/swagger-ui/index.html

## 🔐 Security

- JWT authentication
- BCrypt password hashing
- Role-based authorization
- Environment-based secret management
- Request validation
- Protected administrator endpoints

## 🧪 Testing

The project includes unit tests for inventory utilities,
wallet operations and withdrawal services.

## ⚠️ Important Notes

Rewards and withdrawals are simulated.
No real financial transactions are performed.

AI-generated nutritional values are approximate.
Food image verification does not prove authorship.

## 👩‍💻 Development

ChefOnline was developed as a full-stack educational
software project combining artificial intelligence,
backend engineering and modern frontend development.

---

**ChefOnline — Your intelligent kitchen assistant. 💚**
