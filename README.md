# Pixel Horde Survivors

A Vampire Survivors style HTML5 canvas game, wrapped as an Android app (WebView + AdMob rewarded ads).

Play in the browser: open `survivors/index.html`.

## Features (v2.0.0 "Big Edition")

- 3 heroes: Paladin, City Girl, Swordsman
- 6 weapons (level 1-5) that evolve at level 6 after player level 8:
  Storm Barrage, Blade Storm, Supernova, Inferno, Whirlwind, Thunder God
- 2 stages: Grave Yard and Frost Field
- Bosses at 1:15 (Queen), 2:30 (Reaper), 5:00 (King)
- Elites with crown, treasure chest pickups, XP gems
- Coin shop (vitality, might, agility, greed, second wind revive)
- Passives: crit, armor
- Rewarded ads: revive after death, free coins

## Project structure

```
survivors/               HTML5 game (index.html, ads.js, assets/)
mobile/                  Android project (WebView wrapper + AdMob)
  app/src/main/assets/www/   copy of survivors/ used by the app
  app/src/main/java/com/pixelhorde/survivors/MainActivity.java
```

## Run in the browser

Serve the `survivors/` folder with any static server, for example:

```
cd survivors && python3 -m http.server 8080
```

Then open `http://localhost:8080/index.html`.

In a normal browser, rewarded ads simulate a 3 second test ad.

## Build the Android app

Requirements: JDK 17, Android SDK with platform 36 and build-tools 36.0.0, Gradle 8.11.1.

1. Copy the game into the app assets (edit only `survivors/`):

   ```
   rsync -a --delete --exclude 'shot_*.png' survivors/ mobile/app/src/main/assets/www/
   ```

2. Add your release keystore at `mobile/keystore/release.keystore`
   (alias and keystore are not included in this repo).
   Set the passwords with environment variables:

   ```
   export PHS_KEYSTORE_PASSWORD=your_store_password
   export PHS_KEY_PASSWORD=your_key_password
   export PHS_KEY_ALIAS=pixelhorde
   ```

3. Build:

   ```
   cd mobile
   gradle bundleRelease
   ```

   The signed bundle is at `mobile/app/build/outputs/bundle/release/app-release.aab`.

## AdMob IDs (replace test IDs before release)

- App ID: `mobile/app/src/main/AndroidManifest.xml` (`com.google.android.gms.ads.APPLICATION_ID`)
- Rewarded ad unit: `mobile/app/src/main/java/com/pixelhorde/survivors/MainActivity.java` (`REWARDED_AD_UNIT_ID`)

The repo currently contains Google test IDs only.

## Credits

Sprites are CC0 pixel art from
[cayden970207/nb3-pixel-character-craft](https://github.com/cayden970207/nb3-pixel-character-craft).
