# My TV Viewing

A local web app for browsing movies and TV shows, following actors, saving
favourites, and tracking what you have watched. Metadata and watch-provider
availability come from TMDB and JustWatch.

This is a standalone app for browsing and tracking. It contains no playback
engine, no streaming-server integrations, no downloader, and no backend API.

## Features

- Browse and search movies and TV shows with filters for year, genre, country,
  original language, audio language, keywords and more.
- Save favourites and reopen them from one place.
- Track what you have watched:
  - Movies have a watched toggle.
  - TV episodes and whole seasons can be marked watched.
- Title details with poster, synopsis, cast, trailer link, and streaming
  availability by country, plus every other country where JustWatch lists the
  title (streaming, free, with ads, rent or buy). Selecting a
  provider tries its installed app first, then opens its search page.
- Actor pages with filmography, biography, sorting and "hide self" filtering.
- Settings for the TMDB API key, the default **Where to watch in** country, and
  local watch/favourite data.
- Desktop, phone and Android TV layouts (`index.html?tv=1`).

The **Exit app** button works in the Android wrapper and falls back to a
browser message when a normal tab cannot close itself.

All personal data is kept in this browser's `localStorage`. Nothing is sent to
a server other than the public TMDB API.

## Run it

1. Start a static server:
   - Windows: double-click `serve.bat`. It starts the server first and opens a
     fresh browser page once it is ready.
   - Or run: `python serve.py 8000`.
2. If the browser did not open, use the URL printed in the server window
   (usually `http://localhost:8000/`).
3. Enter a free TMDB API key or v4 read access token when prompted.

`serve.py` starts on `8000`, or the next free port if another app is already
using it, so an old server cannot open the wrong page. It adds a cache-busting
query to the launched page, and the page reloads itself if the local server
restarts while it is open. A plain `python -m http.server 8000` also works, but
without the automatic launch or restart refresh.

The service worker needs `http://localhost`; opening `index.html` directly from
disk still works, but without offline caching.

## Android wrapper

The Capacitor project is in `capacitor/`. Ready-to-sideload debug builds are in
the project root:

- `My-TV-Viewing-phone.apk` — phone/tablet build.
- `My-TV-Viewing-tv.apk` — Android TV build with leanback launcher and banner.

These are debug-signed; they are not Play Store release builds. The Android
application id is `com.mytvviewing.app`; the TV flavour appends `.tv`.

To rebuild:

```text
cd capacitor
pnpm install
pnpm run sync
cd android
gradlew.bat assemblePhoneDebug assembleTvDebug
```

The APKs are written to `capacitor/android/app/build/outputs/apk/`. Release
signing material is not included in this project.
