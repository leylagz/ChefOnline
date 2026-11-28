# ChefOnline

## AI-Powered Cooking and Reward System

ChefOnline is a Java backend application that generates
personalized recipes using artificial intelligence,
manages ingredients, verifies cooked meals and provides
a virtual reward system.

## Technologies

- Java 21
- Spring Boot
- PostgreSQL
- Gradle
- Spring Data JPA
- Hibernate
- Spring Security
- JWT
- BCrypt
- Flyway
- Google Gemini AI
- Lombok
- Swagger
- JUnit 5
- Mockito

## Main Features

- User registration and authentication
- Role-based authorization
- Ingredient management
- AI-powered recipe generation
- Missing ingredient detection
- Automatic ingredient deduction
- Cooking session management
- AI-powered food image verification
- Administrator approval
- Virtual wallet and transaction history
- Simulated withdrawal system

## Business Controllers

1. InventoryController
2. RecipeController
3. CookingController
4. VerificationController
5. WalletController
6. WithdrawalController

## Reward System

| Difficulty | Virtual Reward |
|------------|----------------|
| EASY       | $0.20          |
| MEDIUM     | $0.50          |
| HARD       | $1.00          |
| VERY_HARD  | $1.50          |

Withdrawal is available when the balance
is greater than 30 USD.

## Database

- users
- inventory_items
- recipes
- cooking_sessions
- verifications
- wallets
- wallet_transactions
- withdrawals

## Architecture

Controller -> Service -> Repository -> Database

## Environment Variables

- DB_PASSWORD
- JWT_SECRET
- GEMINI_API_KEY

## Running the Project

Configure PostgreSQL on port 5433 and set
the required environment variables.

Run ChefOnlineApplication in IntelliJ IDEA.

## API Documentation

http://localhost:8080/swagger-ui/index.html

## Testing

- InventoryUtilsTest
- WalletServiceTest
- WithdrawalServiceTest

Total: 11 unit tests.

## Project Purpose

Reduce food waste and encourage cooking
through artificial intelligence.

## Disclaimer

This is an educational backend project.
All rewards and payments are virtual.
No real financial transactions are performed.
AI image verification cannot prove who cooked a meal.
Additional security and integration testing are
required before production deployment.

## Virtual Card Withdrawal

Users with an available balance greater than
30 USD can request a virtual card transfer.

Required information:
- Withdrawal amount
- Cardholder full name
- Demo account number
- Unique request key

Withdrawal statuses:
- PENDING
- PAID
- REJECTED

Administrators can approve or reject requests.
Rejected requests return the reserved amount
to the user's wallet.

Payment method: MOCK_PAYMENT.

Integration test performed manually:
- Initial demo balance: 35 USD
- Approved withdrawal: 32 USD
- Remaining balance: 3 USD
- Reserved balance: 0 USD
- Result: SUCCESS

All transfers are simulated.
No real bank transactions are performed.

## AI Nutrition System

ChefOnline generates estimated nutritional values
for every new AI-generated recipe.

- Number of servings
- Calories per serving (kcal)
- Protein per serving (grams)
- Carbohydrates per serving (grams)
- Fat per serving (grams)

Nutrition data is generated using Google Gemini AI
and stored in PostgreSQL using JSONB.

Backward compatibility with older recipes
is preserved.

All nutritional values are approximate.

## ChefOnline 2.0 - New Features

### Recipe and Cooking History
- Automatic recipe history
- Cooking session history
- Verification results by cooking session
- User-specific data access
- Pagination support

### Profile Management
- View personal profile
- Update full name
- Change password
- Current password verification
- Secure BCrypt password hashing

### Multi-Language Support
- Azerbaijani (AZ)
- English (EN)
- Turkish (TR)
- Russian (RU)

AI-generated recipes and image verification
responses support the selected language.

### Custom Serving Sizes
- Select between 1 and 20 servings
- AI-generated ingredient quantities
- Nutritional values per serving
- Automatic missing ingredient detection

## New API Endpoints

- GET /api/recipes
- GET /api/cooking
- GET /api/verification/session/{sessionId}
- GET /api/profile
- PUT /api/profile
- PUT /api/profile/password

## Updated API Endpoints

- POST /api/recipes/generate?language=AZ&servings=5
- POST /api/verification/submit/{sessionId}?language=AZ

## Project Statistics

- 9 REST Controllers
- 31 API Endpoints
- 8 Database Tables
- 9 Flyway Migrations
- 11 Existing Unit Tests
- 4 Supported Languages