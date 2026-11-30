# VocabApp – English Vocabulary Builder

VocabApp is an Android educational app that helps **university students and adult English learners** build their vocabulary through short, low-pressure quiz sessions. Learners read an English definition and choose the matching word, then see the pronunciation and an example sentence.

Built for **CP3406 Mobile Computing – Assessment 3** using Kotlin, Jetpack Compose and Material Design 3.

## Screenshots

| Home | Study | Progress | Settings |
|------|-------|----------|----------|
| ![Home](screenshots/home.png) | ![Study](screenshots/study.png) | ![Progress](screenshots/progress.png) | ![Settings](screenshots/settings.png) |

## Core Features

### 1. Landing Page (Home)
- Shows today's goal as a progress bar (words reviewed today vs. daily goal)
- Shows total words and mastered words
- Shortcuts to start studying and view progress

### 2. Activity Screen (Study)
- Multiple-choice quiz: read a definition, pick the right word from 4 options
- Instant feedback with ✓ / ✗ symbols **and** colours (not colour alone, for accessibility)
- After each answer, shows the word's phonetic spelling and an example sentence
- Optional sound feedback
- A word becomes "mastered" after 3 correct answers

### 3. User Statistics Screen (Progress)
- Mastered words, words being learned and overall accuracy
- Recent quiz sessions with scores
- "Words to practise" list of the words missed most often

### 4. Settings Screen
- Words per session (5 / 10 / 15 / 20)
- Difficulty (Easy / Medium / Hard)
- Sound effects on/off and dark theme on/off
- Privacy notice and a "Reset all progress" button with a confirmation dialog

## Technical Implementation

| Requirement | How it is implemented |
|---|---|
| UI | Jetpack Compose + Material 3 with a custom cream / white / green colour scheme |
| Navigation | Navigation Compose with a bottom navigation bar; tab state is saved and restored |
| Architecture | MVVM: Composable screens → ViewModels (StateFlow) → Repository → Room / Retrofit / DataStore |
| Dependency injection | Manual DI with `AppContainer` and a `ViewModelProvider.Factory` (`AppViewModelProvider`) |
| Networking | Retrofit + Gson calling the [Free Dictionary API](https://dictionaryapi.dev/) to fetch definitions, phonetics and examples |
| Database | Room with two tables: `words` (word list + learning progress) and `quiz_results` (quiz history) |
| Offline-first | Definitions are cached in Room after the first download, so studied words work offline |
| Settings storage | Jetpack DataStore (Preferences) |
| Testing | JUnit unit tests with fake repositories, and Compose UI tests |

### Project structure

```
com.zhang.vocabapp
├── data
│   ├── local        Room entities, DAOs and database
│   ├── remote       Retrofit API and response models
│   ├── repository   WordRepository, mapping logic and starter word list
│   └── settings     DataStore settings repository
├── di               AppContainer and ViewModel factory
├── ui
│   ├── home         Home screen + HomeViewModel
│   ├── study        Quiz screen + StudyViewModel
│   ├── stats        Progress screen + StatsViewModel
│   ├── settings     Settings screen + SettingsViewModel
│   ├── navigation   Bottom bar and NavHost
│   └── theme        Colours and Material 3 theme
├── MainActivity.kt
└── VocabApplication.kt
```

## Ethical Design

My Assessment 2 research focused on **privacy and location tracking** and on **dark patterns and addictive design**. These shaped the app directly.

### Privacy and location tracking
- **No location permission.** A vocabulary app does not need to know where the learner is, so the app never asks for location. The only permission is `INTERNET`.
- **No account, no ads, no analytics.** All progress is stored only on the device (Room + DataStore).
- **Data minimisation.** Only the word being studied is sent to the dictionary API. No personal data leaves the phone.
- **User control.** Learners can delete all of their progress at any time from Settings, with a clear confirmation dialog.
- **Transparency.** The Settings screen explains where definitions come from and exactly what is sent.

### Avoiding dark patterns and addictive design
- **No streaks** and no "you'll lose your streak" messages.
- **No push notifications** that pull users back into the app.
- **Sessions have a clear end.** Each session has a fixed number of words and finishes with a summary, instead of an endless feed.
- **Neutral, supportive feedback.** Wrong answers show "Not quite — keep going!" rather than shaming messages.
- **No fake urgency, rewards or hidden costs.** The daily goal is optional and chosen by the learner.

### Accessibility
- Feedback uses ✓ / ✗ symbols as well as colour, buttons are large, text follows the system font size, and switch rows are fully clickable for TalkBack users. A dark theme is available.

## Testing

- **Unit tests** (`app/src/test`): mapping API data to words, mastery logic, statistics calculation, quiz option generation, and `StudyViewModel` behaviour (scoring, finishing a session, offline error, all-mastered message). 16 tests.
- **UI tests** (`app/src/androidTest`): Compose tests for the Home, Study and Settings screens. 5 tests.

Run them in Android Studio by right-clicking the `test` or `androidTest` folder and choosing **Run 'Tests in vocabapp'**.

## How to Run

1. Clone this repository and open it in Android Studio.
2. Let Gradle sync finish.
3. Run the `app` configuration on an emulator or device (Android 8.0 / API 26 or higher).
4. An internet connection is needed the first time each word is studied.

## Credits

Word definitions are provided by the free [Free Dictionary API](https://dictionaryapi.dev/).