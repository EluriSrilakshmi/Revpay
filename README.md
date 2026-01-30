# RevPay – Console-Based Digital Payment Application

## Application Overview

RevPay is a **console-based financial application** that enables secure digital payments and money management for both **personal** and **business** users.

* Personal users can send/request money, manage wallets and payment methods, and track transactions.
* Business users gain advanced features like invoice management, payment acceptance, and loan applications.

The application is built with a **modular, layered architecture** focusing on **security, transaction integrity, and scalability**, making it ready for future expansion into a **microservices-based web/mobile platform**.

---

## Core Functional Requirements

### Personal Account User Features

A personal user can:

* Register with **full name, email, phone number, password, and security questions**
* Login using **email or phone + password**
* Send money to other users using:

  * Username
  * Email
  * Phone number
  * Account ID
* Request money and manage requests (**accept / decline / cancel**)
* Add and manage **credit/debit cards** (encrypted storage)
* Set a **default payment method**
* View complete **transaction history** with:

  * Filters (type, date range, amount, status)
  * Search and export support
* Manage wallet balance:

  * Add money from cards
  * Withdraw to bank (simulated)
* Receive **in-app notifications** for:

  * Transactions
  * Money requests
  * Card changes
  * Low balance alerts

---

### Business Account User Features

> Business users have **all personal features**, plus:

* Register business account with:

  * Business name
  * Business type
  * Tax ID
  * Address
  * Verification documents (simulated)
* Add **business payment methods** (cards & bank accounts)
* Accept payments by:

  * Generating payment requests
  * Creating invoices
* Create and manage invoices with:

  * Itemized details
  * Customer information
  * Payment terms
  * Paid / Unpaid tracking
* Apply for business loans:

  * Loan amount
  * Purpose
  * Financial information
  * Supporting documents
* Track loan status and manage repayments
* View business analytics:

  * Revenue reports
  * Transaction summaries
  * Outstanding invoices
  * Payment trends
  * Top customers
* Send invoice notifications to customers (in-app)

---

## Standard Functional Scope

### Authentication & Security

* Secure login system
* Password change using **current password + PIN**
* Forgotten password recovery via **security questions**
* Account lockout after failed login attempts
* Session timeout handling
* Password hashing using **BCrypt**
* Card data encryption using **AES-256**
* Separate **Transaction PIN**
* Simulated **Two-Factor Authentication (2FA)**

---

### Notification System

* In-app notification engine
* Notifications for all transaction activities
* Notification preferences
* Read / Unread status tracking
* Categorized notifications:

  * Transactions
  * Requests
  * Alerts

---

## Technology Stack

| Technology   | Usage                  |
| ------------ | ---------------------- |
| Java         | Core application logic |
| JDBC         | Database interaction   |
| Oracle 26 AI | Database               |
| Git / GitHub | Version control        |
| Log4J        | Logging                |
| JUnit 5      | Unit testing           |
| Mockito      | Mock-based testing     |

---

## Project Architecture

```
com.revpay
 ├── main          # Application entry point
 ├── controller    # User interaction & flow control
 ├── service       # Business logic
 ├── dao            # Data access layer
 ├── model         # Domain models
 ├── enums         # Enums for status & types
 ├── util          # Utilities (DB, security, logging)
 └── exception     # Custom exceptions
 |__ resource
```

---

## Database

* Oracle 26 AI
* JDBC-based implementation
* Proper relational design
* ERD included in repository

---

## Testing & Quality

* Unit testing using **JUnit 5**
* Mocking with **Mockito**
* Service and DAO layer coverage
* Log4J integrated for:

  * Debug logs
  * Error tracking
  * Transaction tracing

---

## Definition of Done

* Fully working **console-based application**
* All core features implemented and demonstrated
* Security mechanisms active and validated
* Complete Git repository with:

  * Source code
  * ERD diagram
  * Test cases
  * Logs configuration

---

## Future Enhancements

* REST API layer
* Spring Boot migration
* Microservices architecture
* Web & Mobile UI
* Real payment gateway integration

---

## Author & Team

**Project Name:** RevPay
**Type:** Academic / Learning Project
**Focus:** Secure payments, clean architecture, real-world financial workflows

---

> RevPay demonstrates real-world payment system concepts with strong emphasis on **security, modularity, and scalability**.
