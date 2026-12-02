# Perfume Stock Manager

Perfume Stock Manager is an Android application for managing a perfume collection, tracking perfume decant sales, and loading fragrance products from a remote REST API.

The application is built with **Kotlin, Jetpack Compose, MVVM architecture, Room, StateFlow, Navigation Compose, Retrofit, Gson, and Kotlin Coroutines**.

---

## Main Features

- Add new perfumes
- View perfume details
- Edit perfume information
- Delete perfumes with confirmation
- Track bottle volume and remaining perfume stock
- Store perfume information such as concentration, fragrance family, notes, and status
- Support different statuses:
  - Owned
  - Wishlist
  - Want to test
- Persistent local storage using Room database
- Record perfume decant sales
- View decant transaction history
- Load fragrance products from a remote REST API
- Handle loading, success, and error states for API requests
- Display remote products using LazyColumn

---

# Additional Feature — Decant Sales Tracking

The application includes an additional feature for recording perfume decant sales.

For every decant transaction, the user enters:

- Amount sold in milliliters
- Sale price in KZT

When the transaction is recorded:

- The entered values are validated.
- The perfume's remaining stock is automatically decreased.
- A new transaction is saved in the local Room database.
- The transaction appears in the Decant History screen.
- Total sold volume and total revenue are recalculated automatically.

The stock update and transaction creation are executed inside a Room transaction to keep the operation consistent.

---

# REST API Integration

The application also connects to a remote REST API using Retrofit.

A new **Market** screen was added to display fragrance products received from the internet.

The application uses the DummyJSON fragrances endpoint:

`https://dummyjson.com/products/category/fragrances`

When the Market screen is opened:

1. The UI requests data through the ViewModel.
2. The ViewModel calls the Repository.
3. The Repository calls the Retrofit API service.
4. Retrofit sends an HTTP GET request to the REST API.
5. The server returns data in JSON format.
6. Gson converts the JSON response into Kotlin data classes.
7. The ViewModel updates the application StateFlow.
8. The Market screen automatically recomposes and displays the received products.

Remote products are displayed using a `LazyColumn`.

---

## API States

The Market screen handles three main states:

### Loading

While data is being downloaded, the application displays a loading indicator.

### Success

When the API request succeeds, the received fragrance products are displayed in the list.

Each product can contain information such as:

- Brand
- Product name
- Price
- Rating
- Stock

### Error

If the request fails, the application displays an error message and provides a **Retry** button.

---

# Architecture

The application follows the **MVVM architecture**.

For local Room data:

```text
Compose UI
    ↓
ViewModel
    ↓
Repository
    ↓
DAO
    ↓
Room
    ↓
SQLite
```

For remote REST API data:

```text
Compose UI
    ↓
ViewModel
    ↓
Repository
    ↓
Retrofit
    ↓
REST API
```

The Repository acts as the central data-access layer.

It works with two different data sources:

```text
Repository
├── Room / SQLite
└── Retrofit / REST API
```

This allows the UI and ViewModel to remain independent from the specific data source.

---

# Reactive UI State

Local Room data is exposed using `Flow`.

The ViewModel collects database changes and stores the current application state in `StateFlow`.

The UI observes this state using:

```kotlin
collectAsStateWithLifecycle()
```

Because of this, changes in the database are automatically reflected on the screens without manual refresh.

Remote API state is also stored in the same UI state.

The application stores:

```text
marketPerfumes
isMarketLoading
marketError
```

When these values change, Compose automatically recomposes the affected screen.

---

# REST API Components

## RetrofitClient

`RetrofitClient` configures Retrofit.

It defines:

- Base URL
- Gson converter
- Retrofit instance
- Implementation of `MarketApiService`

The base URL is:

```text
https://dummyjson.com/
```

Retrofit combines it with the endpoint defined in the API service.

---

## MarketApiService

The API service describes the HTTP request:

```kotlin
@GET("products/category/fragrances")
suspend fun getFragrances(): MarketResponse
```

Retrofit generates the implementation of this interface automatically.

The complete request becomes:

```text
GET https://dummyjson.com/products/category/fragrances
```

---

## MarketResponse

`MarketResponse` represents the complete response received from the API.

It contains:

```text
products
total
skip
limit
```

The `products` field contains a list of `MarketProductDto` objects.

---

## MarketProductDto

`MarketProductDto` represents one product received from the remote API.

It contains fields such as:

- id
- title
- description
- category
- price
- rating
- stock
- brand
- thumbnail

---

# Technologies

- Kotlin
- Jetpack Compose
- Material 3
- Navigation Compose
- ViewModel
- StateFlow
- Kotlin Coroutines
- Room
- SQLite
- Retrofit
- Gson
- REST API
- LazyColumn

---

# Application Screens

The application contains five main screens:

1. Perfume List
2. Add / Edit Perfume
3. Perfume Details
4. Decant History
5. Market

---

# Screenshots

## Perfume Details

The perfume details screen shows information about a selected perfume, its current stock, and available actions.

## Record Decant

The Record Decant dialog allows the user to enter the amount of perfume sold and its price.

## Decant History

The history screen stores all recorded decant transactions and automatically calculates total sold volume and total revenue.

## Market

The Market screen loads fragrance products from the remote DummyJSON REST API and displays them in a scrollable list.

---

# Data Persistence

The application uses Room for local persistent storage.

The following data is stored locally:

- Perfume collection
- Remaining perfume stock
- Decant transaction history

The information remains available after closing and reopening the application.

Remote Market data is loaded from the REST API and is not stored permanently in the Room database.

---

# Validation

The application validates user input before saving data.

Examples:

- Brand and perfume name cannot be empty
- Bottle volume must be greater than zero
- Remaining volume cannot be negative
- Remaining volume cannot exceed bottle volume
- Decant amount must be greater than zero
- Decant amount cannot exceed remaining stock
- Price cannot be negative

Validation is performed before database operations are executed.

---

# Project Structure

```text
com.example.perfumestockmanager
│
├── MainActivity.kt
├── PerfumeApplication.kt
│
├── data
│   │
│   ├── PerfumeRepository.kt
│   │
│   ├── local
│   │   ├── PerfumeEntity.kt
│   │   ├── DecantTransactionEntity.kt
│   │   ├── PerfumeDao.kt
│   │   ├── TransactionDao.kt
│   │   └── PerfumeDatabase.kt
│   │
│   └── remote
│       ├── MarketApiService.kt
│       ├── MarketProductDto.kt
│       ├── MarketResponse.kt
│       └── RetrofitClient.kt
│
└── ui
    ├── PerfumeUiState.kt
    ├── PerfumeViewModel.kt
    ├── PerfumeViewModelFactory.kt
    │
    ├── screens
    │   ├── PerfumeListScreen.kt
    │   ├── AddEditPerfumeScreen.kt
    │   ├── PerfumeDetailScreen.kt
    │   ├── HistoryScreen.kt
    │   └── MarketScreen.kt
    │
    └── theme
```

---

# Running the Application

1. Clone the repository.
2. Open the project in Android Studio.
3. Wait for Gradle synchronization to finish.
4. Start an Android emulator or connect an Android device.
5. Run the application.

An internet connection is required to load data on the Market screen.

**Minimum SDK: 24**

---

# Decant Feature Demonstration

Example workflow:

```text
Open perfume details
        ↓
Select Record Decant
        ↓
Enter amount and price
        ↓
Record transaction
        ↓
Remaining stock decreases
        ↓
Transaction is stored in Room
        ↓
History and totals update automatically
```

---

# REST API Demonstration

Example workflow:

```text
Open Perfume List
        ↓
Select Market
        ↓
Market screen opens
        ↓
ViewModel starts API loading
        ↓
Repository requests remote data
        ↓
Retrofit sends GET request
        ↓
DummyJSON returns JSON
        ↓
Gson converts JSON to Kotlin objects
        ↓
StateFlow is updated
        ↓
MarketScreen displays products in LazyColumn
```
