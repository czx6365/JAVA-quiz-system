# Java Quiz System

A console-based Java quiz application developed as an XJTLU coursework project. The repository demonstrates **object-oriented design, MVC-style separation, file-backed persistence, validation, session state, randomized question selection, and leaderboard indexing**.

## What the System Does

```text
Authentication
     ↓
Main Menu
 ┌───┼──────────────┐
 ↓   ↓              ↓
Quiz Dashboard  Leaderboard
 ↓
Topic Selection
 ↓
Question Validation
 ↓
Easy → Medium → Hard → Very Hard
 ↓
Weighted Scoring
 ↓
Recent History + Personal Record + Leaderboard
```

### Core Features

- Login and registration with local CSV persistence.
- Four quiz topics: Computer Science, Electronic Engineering, English, and Mathematics.
- One validated question from each of four difficulty levels.
- Weighted scoring of **10 / 20 / 30 / 40** points for a total of 100.
- Recent-score dashboard for the latest three attempts.
- Per-topic leaderboard backed by a descending `TreeMap`.
- User score history and topic records stored in CSV files.
- Controller-based navigation between authentication, menu, quiz, dashboard, and leaderboard views.

## Architecture

The application uses an MVC-inspired structure:

```text
                    Main
                     │
              Controller Router
                     │
       ┌─────────────┼─────────────┐
       ▼             ▼             ▼
   Controller     Service         View
       │             │             │
       └─────────────┼─────────────┘
                     ▼
                  Utility
                     │
                CSV / XML I/O
```

- **Controllers** coordinate user actions and navigation.
- **Services** manage session state, question rules, and leaderboard logic.
- **Views** handle console interaction.
- **Utilities** isolate input validation and file-backed data access.
- **Models** represent users, topics, and score records.

## Engineering Improvements

This cleaned version preserves the coursework design while improving correctness and portability:

- Fixed a switch fall-through bug in quiz sampling that could place an EASY question into a harder difficulty slot.
- Added a guard that prevents a quiz from starting unless all four difficulty levels are represented.
- Reworked the application loop into a clear `start → navigation request → next controller` lifecycle.
- Centralized resource paths in `ResourcePaths` instead of scattering one working-directory assumption across utility classes.
- Simplified leaderboard record lookup and removed empty score buckets after record replacement.
- Added `.gitignore` rules for Java build outputs, IDE metadata, and local runtime data.

## Repository Structure

```text
JAVA-quiz-system/
├── Main.java
├── controller/
│   ├── AuthController.java
│   ├── MenuController.java
│   ├── QuizController.java
│   ├── DashboardController.java
│   └── LeaderboardController.java
├── service/
│   ├── UserService.java
│   ├── QuestionService.java
│   └── LeaderboardService.java
├── my_model/
│   ├── User.java
│   ├── Score.java
│   └── Topic.java
├── my_util/
│   ├── InputUtil.java
│   ├── QuestionUtil.java
│   ├── ScoreUtil.java
│   ├── UserUtil.java
│   └── ResourcePaths.java
├── view/
├── test/
└── QuizSystem要求与设计思路.pdf
```

## Quiz Selection Logic

For a selected topic, the system loads the question bank, filters invalid questions, shuffles the valid pool, and independently fills four slots:

```text
slot 0 → EASY      → 10 points
slot 1 → MEDIUM    → 20 points
slot 2 → HARD      → 30 points
slot 3 → VERY_HARD → 40 points
```

A question is accepted only when it has at least two options and exactly one correct answer. The quiz starts only after every slot is filled.

## Leaderboard Design

Each topic is indexed as a descending map from score to user records:

```text
TreeMap<Integer, List<Score>>
```

When a user sets a new record, the previous record is removed before the new score is inserted. This keeps one active leaderboard record per user and makes highest-score lookup straightforward.

## Resource Configuration

The original coursework layout is retained as the default:

```text
assignment1_quizSystem/resources/
```

For a different local layout, the root can be configured through either:

```text
QUIZ_RESOURCE_ROOT=/path/to/resources
```

or:

```text
-Dquiz.resource.root=/path/to/resources
```

## Tests and Coursework Dependencies

The repository contains JUnit 4 tests covering input utilities, navigation, score handling, and user utilities.

The course environment also provides several assignment-specific classes and question resources referenced by this implementation, including `Question`, `Option`, and `IOUtilities`. Because those framework files are not duplicated here, the public repository should be read primarily as the implementation and design record of the coursework project rather than as a fully self-contained distribution.

## What This Project Demonstrates

- Java OOP and interface-based design
- MVC-style separation of concerns
- Collections including `HashMap`, `ArrayList`, and `TreeMap`
- CSV/XML-backed persistence
- Input and domain validation
- Session and application lifecycle management
- Constraint-aware randomized sampling
- JUnit-based testing practice
