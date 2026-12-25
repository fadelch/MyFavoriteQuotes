<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" width="96" height="96" alt="A heart above an open book">
</p>

<h1 align="center">My Favorite Quotes</h1>

<p align="center">
  Save quotes offline, pin a favorite, and export your collection as a text file.
</p>

<p align="center">
  <a href="#screenshots">Screenshots</a> ·
  <a href="#quick-start">Quick start</a> ·
  <a href="#how-it-works">Architecture</a> ·
  <a href="#tests">Tests</a> ·
  <a href="https://fadel-chaaban-portfolio.netlify.app/">Developer portfolio</a>
</p>

<!-- myfavoritequotes:screenshots:start -->

## Screenshots

Home and Random Quote use the light theme. Add Quote and Settings show dark mode.

| Home | Add Quote | Random Quote | Settings |
| :---: | :---: | :---: | :---: |
| [![Favorite card and saved quotes](docs/screenshots/home.png)](docs/screenshots/home.png) | [![Quote and author entry form](docs/screenshots/add-quote.png)](docs/screenshots/add-quote.png) | [![A random quote and its author](docs/screenshots/random-quote.png)](docs/screenshots/random-quote.png) | [![Theme controls and collection settings](docs/screenshots/settings.png)](docs/screenshots/settings.png) |

<!-- myfavoritequotes:screenshots:end -->

## Using the app

1. Tap **Add quote**, enter up to 500 characters and the author's name, then tap **Save quote**.
2. Tap the heart beside a quote to feature it at the top of the list. Pick a different heart to replace your favorite, or tap the selected heart again to clear it.
3. Open **Settings → Export quotes** and choose where to save `MyFavoriteQuotes.txt`. The UTF-8 file includes each quote, its author, and a star beside your favorite.

A favorite looks like this in the exported file.

```text
1. “Never stop learning.”
   — Fadel Chaaban
   ★ Favorite
```

Tap a saved quote to read it in full. Long-press it to delete it, or use **Clear all quotes** in Settings to empty the collection. Both actions ask for confirmation. Settings also lets you choose light, dark, or system mode.

## Quick start

Open the project in Android Studio with Android SDK Platform 37 installed. Use a device or emulator running Android 7.0 (API 24) or later.

```sh
git clone https://github.com/fadelch/MyFavoriteQuotes.git
cd MyFavoriteQuotes
```

Open the cloned folder, sync Gradle, select the **app** configuration, and click **Run**. You can save, favorite, and export quotes without an API key.

### Optional random quotes

The shuffle button fetches a quote from [API Ninjas](https://api-ninjas.com/api/quotes) over the internet. Request another or save the one on screen.

1. Get an API key from API Ninjas.
2. Create a file named `.env` beside `settings.gradle.kts` in the project root.
3. Add the following line with your own key, without quotation marks.

```dotenv
API_NINJAS_KEY=your_key_here
```

Sync Gradle and rebuild the app. Once saved, a random quote stays available offline.

> **Key handling** — Git ignores `.env`. The [app build script](app/build.gradle.kts) embeds the key in `BuildConfig`, so someone with the APK can recover it. Use a local development key and keep private production credentials on a server.

## How it works

The app uses Kotlin, XML layouts, and MVVM. A single [MainActivity](app/src/main/java/com/example/myfavoritequotes/landing/MainActivity.kt) hosts four fragments through the [navigation graph](app/src/main/res/navigation/nav_main.xml). Fragments use View Binding and observe LiveData exposed by their ViewModels.

| Responsibility | Where to look |
| --- | --- |
| Display the collection | [MainFragment](app/src/main/java/com/example/myfavoritequotes/landing/fragments/MainFragment.kt) renders the favorite card and binds the list to a RecyclerView through [QuoteAdapter](app/src/main/java/com/example/myfavoritequotes/landing/adapters/QuoteAdapter.kt). |
| Save a quote | Manual entry and random quotes share [AddQuoteViewModel](app/src/main/java/com/example/myfavoritequotes/landing/viewmodels/AddQuoteViewModel.kt). Its repository inserts the quote into Room. |
| Store preferences | [DataStoreManager](app/src/main/java/com/example/myfavoritequotes/base/DataStoreManager.kt) saves the theme and the favorite quote's ID. [MainRepository](app/src/main/java/com/example/myfavoritequotes/landing/repositories/MainRepository.kt) looks up the matching record in Room. |
| Fetch a random quote | [RandomQuoteRepository](app/src/main/java/com/example/myfavoritequotes/landing/repositories/RandomQuoteRepository.kt) calls the [Retrofit service](app/src/main/java/com/example/myfavoritequotes/base/retrofit/ApiService.kt). A quote enters the local collection only when the user saves it. |
| Export the collection | [ExportRepository](app/src/main/java/com/example/myfavoritequotes/landing/repositories/ExportRepository.kt) reads the quotes and favorite ID, then writes the file to the location chosen in Android's document picker. |

## Tests

Run the following commands from the project root in PowerShell. On macOS or Linux, replace `.\gradlew.bat` with `./gradlew`.

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

[AddQuoteViewModelTest](app/src/test/java/com/example/myfavoritequotes/landing/viewmodels/AddQuoteViewModelTest.kt) covers blank inputs, Arabic text, the 500-character boundary, and the initial save state.

Start an emulator or connect a device before running the instrumented tests.

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

[MainActivityLaunchTest](app/src/androidTest/java/com/example/myfavoritequotes/landing/MainActivityLaunchTest.kt) uses Espresso to verify that the home screen title and **Add quote** button are visible after launch.

---

Built by **Fadel Chaaban** · [Portfolio](https://fadel-chaaban-portfolio.netlify.app/) · [GitHub](https://github.com/fadelch)
