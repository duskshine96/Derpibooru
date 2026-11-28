# The Derpibooru Mobile Client for Android

> **This is a public fork of [auzbuzzard/Derpibooru](https://github.com/auzbuzzard/Derpibooru), which is itself a fork of [deliciousblackink/Derpibooru](https://github.com/deliciousblackink/Derpibooru).**

### Current status

This fork continues maintenance of the original client. The **2026 modern Android fix** brings the app back to a buildable,
installable and usable state on current Android versions and on the current Derpibooru API.

The latest side-load APK is available in [Releases](https://github.com/duskshine96/Derpibooru/releases).

### What was broken

- The project used Android Gradle Plugin 2.3.3, Gradle 3.3, the removed `jcenter()` repository and `targetSdk 23`.
  Android 14/15+ either refuses to install it or blocks it because of the low target SDK.
- The old `images.json` / `search.json` / HTML endpoints are gone. Derpibooru also protects its HTML pages with an
  Anubis anti-bot challenge, which a plain HTTP client cannot pass.
- Login, user data, image details, tags and comments were parsed from that HTML.
- Image sharing used the unmaintained CWAC provider, and downloads assumed legacy external-storage access.

### What changed in this fork

- **Build:** Gradle 8.9, Android Gradle Plugin 8.7.3, JDK 17+ (JDK 21 tested), `compileSdk 34`, `targetSdk 34`,
  `minSdk 21`. AndroidX, Material Components and ButterKnife 10 replace the old support libraries and ButterKnife 7.
- **Data:** every screen now uses the official JSON API (`/api/v1/json/...`):
  image lists and search, image details, tags, comments, profiles, filters and user filters.
- **Authentication:** sign in with a personal **Derpibooru API key**, or use the e-mail/password form on the real
  Derpibooru website inside the app. The in-app browser solves the site's anti-bot challenge and then reads the API key
  from your profile settings, so both ways end up using the official JSON API. The key is stored in the app's private
  preferences.
  Get it from your profile settings (`https://derpibooru.org/registrations/edit`) and paste it into the login screen.
- **Modern Android storage:** sharing uses AndroidX `FileProvider`; downloads use `DownloadManager` without the
  legacy storage permission on Android 10+; the permission is only declared for Android 9 and older.
- **UI:** Material Components theme, scoped-storage-safe download menu, spoiler placeholders from the API response,
  and graceful messages where the API cannot perform an action.
- **Manifest:** `android:exported` on the launcher activity, no cleartext traffic, backup disabled, namespace-based
  manifest.

### Known limitations

- The official API is read-only for user interactions. **Faving, upvoting and downvoting are not exposed by the API**;
  the app shows a message with an "Open" action that takes you to the image on the website, where you can interact.
- The old e-mail/password login cannot be restored without bypassing Derpibooru's anti-bot challenge, so it was
  replaced by API-key login.
- The legacy unit tests under `app/src/test` target the removed HTML parsers and were not rewritten.
- The app is a side-load build signed with the key in `keystore.properties` (not committed). Keep that file and
  `keystore/derpibooru-release.jks` if you want to publish updates with the same signature.

### Building (modern Android)

Requirements:

- JDK 17 or newer (JDK 21 recommended)
- Android SDK Platform 34 and Build-Tools 34.0.0
- The SDK path in `local.properties` (`sdk.dir=...`)

```bash
./gradlew assembleDebug
# or a signed release APK
./gradlew assembleRelease
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk` or
`app/build/outputs/apk/release/app-release.apk`.

The project can be built from a path containing non-ASCII characters (for example `Документы`) because
`android.overridePathCheck=true` is set in `gradle.properties`.

### About the original project

This app was originally created by [deliciousblackink](https://github.com/deliciousblackink/Derpibooru) and later
maintained by [auzbuzzard](https://github.com/auzbuzzard/Derpibooru) with the original author's approval.

### Requirements

- Android 5.0 (API 21) or newer.

### Screenshots

Take a peek at the main features [here](https://goo.gl/photos/MsFHCePJDjXW6Pc67).

### License

The project is distributed under the [revised (3-clause) BSD license](/LICENSE).

### Built With

- [AndroidX](https://developer.android.com/jetpack/androidx)
- [Google Material Components](https://github.com/material-components/material-components-android)
- [Google Guava Core Libraries](https://github.com/google/guava)
- [Glide](https://github.com/bumptech/glide), an image loading and caching library
- [OkHttp](https://github.com/square/okhttp)
- [Gson](https://github.com/google/gson), a Java serialization library
- [CommonMark](https://github.com/commonmark/commonmark-java), Markdown rendering for descriptions and comments
- [jsoup](https://github.com/jhy/jsoup), a Java HTML parser
- [Butter Knife](https://github.com/JakeWharton/butterknife), an Android view binding library
- [CircleImageView](https://github.com/hdodenhof/CircleImageView)
- [PhotoView](https://github.com/chrisbanes/PhotoView)

### Issue tracking

You can put a message [here](https://github.com/auzbuzzard/Derpibooru/issues/1).
