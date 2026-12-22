# AI Connect on Android

A small Kotlin and Jetpack Compose app that opens one page built with [AI Connect](https://github.com/tensorpass/aiconnect), TensorPass's open source SDK, in the three ways an Android app can show web content, so you can see which route the SDK gives a visitor in each.

| Way | What it is | What AI Connect's README says the visitor gets |
| --- | --- | --- |
| Custom Tab | The phone's browser drawn over the app, with that browser's engine and user agent | In Chrome, Samsung Internet, Edge and other Chromium browsers: **Use TensorPass**, which hands over to the TensorPass app through an intent address and comes back to the tab |
| In-app WebView | A `WebView` inside the app; its user agent carries `; wv)` | A link to the AI Wallet page, with no hand-over |
| Default browser | A plain `ACTION_VIEW` link | Same as the Custom Tab, for a baseline |

Each way's card on the home screen says what AI Connect's sign-in step will offer there, by a Kotlin port of the SDK's `androidBrowserOf` and `androidRoute`. For the WebView the app reads its real user agent. For a Custom Tab and the default browser it goes by the browser's package, since an app cannot read another browser's user agent, and says "can't tell" for a browser it doesn't know.

On a site that passes a site key, such as tensorpass.app, every visitor first gets 3 free answers in 24 hours with no sign-in, so the three ways look the same until those are used. The route shows at the sign-in step after them. A Custom Tab shares the browser's storage, so it shares that browser's count; the WebView keeps its own.

## Why it exists

Many apps show web content, such as a shop, a help centre or a booking page, in a Custom Tab or a WebView. A site that adds AI Connect's chat reaches those visitors too. This app makes it quick to check, on a real phone, what each of those visitors sees, and it handles the links a page hands to Android (`intent:`, `market:`, Google Play pages) the way a host app should.

## What is in it

- `LinkRouting.kt`: pure Kotlin rules for which navigations stay in the WebView and which go to Android, plus a port of the browser sorting and route rule in AI Connect's `walletRoute.ts`. Covered by JVM unit tests.
- `BrowserPackages.kt`: the kind of browser behind a Custom Tab or a link, from its package name.
- `ExternalLinks.kt`: opens `intent:` addresses safely. A page can write any intent address, so the app adds `CATEGORY_BROWSABLE` and clears the component and selector before starting it, and uses `browser_fallback_url` only when it is an https address.
- `CustomTabs.kt`: opens the page in a Custom Tab with `androidx.browser`.
- `Diagnostics.kt`: reads whether the TensorPass app is installed, which browser serves Custom Tabs, the WebView package and the Android version, with a button that copies them for test notes.
- `ui/WebViewScreen.kt`: the WebView, with a bar that shows whether AI Connect will read it as a web view and whether `window.aiwallet` is on the page.

## Run it

1. Open the folder in Android Studio and let it sync. It uses AGP 8.7, Kotlin 2.1, compileSdk 35 and minSdk 26. Accept Android Studio's offer to update the versions if it makes one.
2. Run the `app` configuration on a phone with USB debugging on.
3. Run the unit tests with `./gradlew test`.

## Test results

One row per way and run. The phone's facts come from the app's **Copy for the test notes** button.

| Date | Phone or emulator, and Android | Browser for Custom Tabs | TensorPass app | Way | Route label in the app | What the chat offered | Hand-over and return |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 22 Dec 2026 | Emulator, Medium Phone, API 37 | com.android.chrome | Not checked yet | Custom Tab | Use TensorPass | Free answers on first load, same as the other ways. Sign-in step not reached yet | Not tried yet |
| 22 Dec 2026 | Emulator, Medium Phone, API 37 | com.android.chrome | Not checked yet | WebView | A link to the AI Wallet page | Free answers on first load. Sign-in step not reached yet | Not tried yet |
| 22 Dec 2026 | Emulator, Medium Phone, API 37 | com.android.chrome | Not checked yet | Default browser | Use TensorPass | Free answers on first load. Sign-in step not reached yet | Not tried yet |

## Findings

First run, 22 December 2026, on an Android emulator (Medium Phone, API 37) with Chrome as the browser for Custom Tabs and links, opening https://tensorpass.app:

- The app's route labels match the SDK's rule: the Custom Tab and the default browser, both Chrome, get Use TensorPass, and the WebView, whose user agent carries `; wv)`, gets a link to the AI Wallet page.
- On first load the three ways look the same. tensorpass.app passes a site key, so every visitor starts with 3 free answers and sees no sign-in step until those are used.

Not yet observed, for the next run: the sign-in step itself in each way, the hand-over from a Custom Tab to the TensorPass app and back to the tab, and the same checks on a real phone and in Samsung Internet or Firefox.

## License

Apache License 2.0, the same as AI Connect. See `LICENSE`.
