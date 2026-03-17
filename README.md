# Real-Time Leaderboard System - Lead Android Assignment

## 🚀 Architecture Overview
This project follows **Clean Architecture** principles with a modular approach to ensure scalability, testability, and separation of concerns.

### Project Structure
- **`:core-engine`**: The "Game Engine". It's UI-agnostic and responsible for simulating gameplay and emitting score updates via Kotlin Flows.
- **`:feature-leaderboard`**: The "Consumer". It depends on `:core-engine`, processes raw score updates into a ranked leaderboard, and provides the UI.
- **`:app`**: The main entry point that performs dependency injection (manual DI for this assignment) and connects the modules.

## 🧱 Module Responsibilities

### Module 1: Core Engine (Score Generator)
- **Domain**: Defines `Player` and `ScoreUpdate` models and the `GameEngine` interface.
- **Data**: `GameEngineImpl` uses a Coroutine-driven loop to emit random score increments at random intervals (500ms–2000ms).
- **Reactive**: Uses `SharedFlow` to broadcast updates to multiple consumers if needed.

### Module 2: Leaderboard Module
- **Domain/UseCase**: `GetLeaderboardUseCase` contains the core business logic. It transforms the raw stream of score updates into a sorted, ranked list of `LeaderboardEntry`.
- **Ranking Logic**: Implements "Standard Competition Ranking" (1, 1, 3). It lives in the UseCase to keep the ViewModel lean and the logic testable in isolation.
- **Presentation**: `LeaderboardViewModel` maintains the state using `StateFlow`. `LeaderboardScreen` (Jetpack Compose) renders the list with smooth animations.

## 🛠 Leadership & Decisions

### Why this split?
Splitting the engine from the consumer simulates a real-world scenario where the "Game Engine" might be a library used across different game modes or even different apps. It ensures the leaderboard logic doesn't leak into the core gameplay mechanics.

### Performance & Lifecycle
- **Efficiency**: Used `scan` operator in Flow to maintain state incrementally rather than re-fetching everything.
- **UI Thread**: All ranking calculations and simulations happen on `Dispatchers.Default` or `Dispatchers.IO`.
- **Memory**: The simulation is tied to the `ViewModel` lifecycle via `viewModelScope`. It stops when the user leaves the screen or the app is closed.
- **Recompositions**: Used `key` in `LazyColumn` and `animateColorAsState` to ensure only updated items are re-rendered/animated.

### Scaling to 100K Users
For 100K users, we cannot send the entire list over a Flow.
1. **Server-side Ranking**: Ranking should move to the backend.
2. **Windowing/Pagination**: The UI should only observe a "Window" (e.g., Top 50 + User's surrounding rank).
3. **Throttling**: UI updates should be throttled (e.g., every 500ms) to avoid overwhelming the main thread with too many frames.

---

## 🧠 Code Review Simulation (Mid-level Dev)

1. **[Must Fix]** Avoid using `GlobalScope` for the simulation. Use a scoped `CoroutineContext` that can be cancelled (e.g., in `onCleared`).
2. **[Must Fix]** Don't perform sorting logic inside the `Composable`. Move it to a `UseCase` or `ViewModel` to avoid blocking the UI thread during recomposition.
3. **[Improvement]** Use `StateFlow` instead of `LiveData` for better integration with the Flow-based engine.
4. **[Improvement]** Add a `key` to `LazyColumn` items. This prevents the entire list from flickering/resetting when a single score changes.
5. **[Tech Debt]** The current implementation uses a `MutableList` inside a Flow transformation. Switch to immutable collections to avoid concurrency issues.
6. **[Tech Debt]** Hardcoded strings in the UI should be moved to `res/values/strings.xml` for localization support.
7. **[Improvement]** Use `diffUtil` logic or `remember`ed states to highlight only the specific item that changed, rather than re-animating the whole list.

---

## 📅 Planning & Ownership

### 7-Day Shipping Plan
- **Non-negotiable**: Correct ranking logic, Real-time Flow connectivity, Basic list UI.
- **Deferred**: Advanced animations, Search/Filter functionality, Persistent storage of high scores.

### Task Distribution
- **Junior Dev**: UI implementation (Compose items, layout), String resources, basic Unit tests for models.
- **Mid-level Dev**: ViewModel implementation, integration of Flow between modules, Rank calculation logic.
- **Lead (Me)**: Architecture setup, Core Engine design (Concurrency/Flow strategy), Performance optimization, and Final Code Review.

---

## 🚀 How to Run
1. Sync Gradle.
2. Run the `app` module on an emulator or physical device.
3. You will see 23 users with scores updating randomly. Updated users will flash yellow and slightly scale up.
