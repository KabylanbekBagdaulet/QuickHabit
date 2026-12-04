# AI usage

## Which AI tools I used and for what

I used **Claude** (claude.ai) for:
- understanding the SIS3 and SIS4 requirements and making a step-by-step plan;
- suggesting what to draw and label on the screen sketches (SIS3). I drew and photographed them myself;
- drawing the first architecture diagram for SIS4 from my whiteboard photo and the plan (`design/architecture.png`), and a final version with the real names (`design/architecture_final.png`);
- explaining the code step by step: in SIS3 the theme, components, screens and navigation; in SIS4 the Repository, `HomeUiState`, `HomeViewModel`, `HomeRoute` and the stateless `HomeScreen`. I asked it to tell me where to change the code and to write a comment for every line, and I typed the code into Android Studio myself, ran it and fixed the errors;
- explaining Git problems (wrong repository, author identity, rejected push);
- drafting the README structure and this file (I checked them against the app and edited them).

I also used Android Studio autocomplete and the `@Preview` panel to check my screens.

## My 3 most useful prompts

1. > Будем двигаться по немногу и просто говори места что бы поменяли вот код, потому что я сам буду писать а не просто копи пастить
   (sent with my current `MainActivity.kt`; this made Claude give me small steps with exact places to edit instead of one big file)
2. > можешь писать для каждой строки коментарий для чего toMutableSet напиример и в будущем тож
   (every line of the Repository, UiState and ViewModel came with a comment, so I can explain each of them at the defense)
3. > внутри функий таких как рефреш ничего нету шаг 12
   (I pasted my `HomeViewModel` code; it showed that I had not written `refresh()` yet and that I had a typo `gethabits` in the function name)

## One case where the AI was wrong (wrong layer)

In my SIS3 app, which was written with Claude's help, the filtering was **inside the `HomeScreen` composable**:

```kotlin
var selected by rememberSaveable { mutableStateOf("All") }
val filtered = when (selected) {
    "Done" -> habitList.filter { it.doneToday }
    "Not done" -> habitList.filter { !it.doneToday }
    else -> habitList.toList()
}
```

The same mistake was in `FilterChipRow`, which counted the habits for the chip labels with `habitList.count { ... }`. This is business logic in the View layer. It also kept the habit list in `remember` inside `QuickHabitApp`, so everything was lost on rotation.

How I moved it:
- The filtering became `HomeViewModel.applyFilter(filter)` and is called from `onFilterSelected` and `refresh()`. The selected filter is now `HomeUiState.selectedFilter`.
- The counters moved into `refresh()`: `doneCount` and `totalCount` are calculated in the ViewModel, and `FilterChipRow` only receives these numbers.
- The habit list moved into `HabitRepository`. `HomeScreen` now receives `uiState` and lambdas (`onFilterSelected`, `onToggle`, `onRetry`), and has no `remember` and no `filter` inside.
- I checked it with the rotation test: the selected filter and the habits survive.

Other small mistakes of the AI that I found while working:
- Claude first told me to type the Logcat filter as `HomeViewModel|MainActivity`. It showed "All log entries are hidden by the filter", because `|` in a plain text is not "or". The working filter was `tag~:HomeViewModel|MainActivity`.
- In SIS3, Claude's first version of the Home screen did not compile: the `material-icons-core` dependency and the `ic_empty_habits.xml` drawable were missing. I noticed it from the red errors and the broken previews, and added both.

The lesson for me: AI code can look fine but put logic in the wrong layer or depend on things I do not have. I need to build it, run it, rotate the phone and read the logs instead of trusting it.

## What I wrote or changed by hand

- All sketches in `design/` (drawn on paper and photographed).
- The Git setup, commits and pushes.
- I typed in, built and ran all the code, fixed the build errors (for example the typo in `refresh()` and the filtered list in the Detail screen), and tested the app on an emulator and on my phone.
- I made the Lifecycle and ViewModel logs, did the rotation test, tested the error state with `shouldFail = true`, and took the screenshots for the README.

---

# AI usage in SIS5–SIS7 and the final project

## Tools

- **Claude** (claude.ai, connected to my project folder in the Claude desktop app) for SIS5–SIS7 and the final project.
- **Gemini** in Android Studio for small questions inside the IDE.

## How the work was split

| Part | How it was done |
|---|---|
| SIS5 (Retrofit, repository, Loading/Success/Error), SIS6 (Koin), timer + notification feature, SIS7 steps 1–3 (Firebase setup, sign-in) | Claude explained each step and gave code in small parts with a comment on every line. I typed it into Android Studio myself, built it and fixed the errors. |
| SIS7 steps 4–7 (Firestore live list, FCM push, Analytics) | Claude wrote the code directly into my project folder. I read every file, asked it to explain the parts I did not understand (`callbackFlow`, `flatMapLatest`, FCM token, `snapshots()`), and tested everything. |
| Final project refactoring (clean `domain` with mappers, Room + Retrofit quotes cache, DataStore theme, one ViewModel per screen, `presentation/` package, rename habit) | Claude wrote the code directly into my project folder from the requirements list. I chose what to build first, built and ran the app, and checked each feature. |
| README (architecture diagram, requirements map) | Drafted by Claude. I checked it against the app and added my screenshots. |

## What I did myself

- Created the Firebase project, turned on Email/Password sign-in, created Firestore in production mode and published the security rules.
- Checked the rules in the Rules Playground (my uid → allowed, another uid → denied).
- Tested push notifications from the Firebase console (app open and in background) and the Analytics events in DebugView.
- Removed the old files after the refactoring, synced Gradle, built and ran the app.
- Went through the main flow on a clean emulator and on my own phone, including rotation, airplane mode (offline quotes) and dark theme after restart.
- Made the commits, built the debug APK and published the GitHub Release.
- Took the screenshots for the README.

## Cases where the AI was wrong

- **Lint error in `NotificationHelper`.** When Claude moved the permission check into a separate `hasPermission()` function, Android Studio showed 2 errors on `notify(...)`: Lint wants the check in the same function. I found the red marks; the fix was to wrap `notify` in `try { } catch (e: SecurityException)`.
- **`adb` command.** Claude told me to run `adb shell setprop ...` in the terminal, but `adb` is not in my PATH, so PowerShell did not find it. I had to run it with the full path `...\Android\Sdk\platform-tools\adb.exe`.
- **Git paths.** The first `git add domain` commands did not work, because the folders are under `app/src/main/java/com/example/quickhabit/`, and later the `$p` variable was empty in a new terminal. I fixed the paths and made the commits.

## What I learned

AI can write a lot of code fast, but I still have to understand it, because I must explain it at the defense without AI. I read every new file, asked for explanations of the parts I did not know, and checked every feature on a real device instead of trusting that it works.
