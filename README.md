# ChatNTravel

An Android instant messaging application with a PHP/MySQL backend built to discover and chat with people from around the world.

> **Historical Project Notice:** ChatNTravel was developed in **2015–2016** as a high-school final project. It is published here for archival and reference purposes. Several dependencies and services it relies on are now deprecated or discontinued (including Google Cloud Messaging, Gradle 2.0, `jcenter()`, and the external `:volley` module referenced in `settings.gradle`).

---

## Features

- **Authentication & Account Management**: Sign up, log in, log out (clearing local app data), and delete account from the server.
- **User Profiles**: Customizable profiles with profile picture and thumbnail, name, country, year of birth, occupation, bio/description, and places visited, plus full-screen profile image viewing.
- **Global User Search**: Multi-keyword search across user names, countries, and occupations to discover new people to chat with.
- **One-to-One Messaging**: Real-time message delivery via push notifications (Google Cloud Messaging).
- **Offline Persistence & Auto-Retry**: Local SQLite database storing contacts, conversations, and messages, paired with a connectivity receiver (`NetworkChangeReceiver`) that automatically retries undelivered messages when internet access returns.
- **Customizable Notifications**: Per-device settings for toggling notifications, ringtone, vibration, and LED indicator.

---

## Tech Stack

### Android Client (`Android/`)
- **Language**: Java (Android SDK 23, `minSdkVersion 14`)
- **UI**: Material Design (`appcompat-v7`, `design`, `recyclerview-v7`)
- **Networking**: Volley (HTTP POST requests with JSON responses)
- **Local Storage**: SQLite (`SQLiteHandler`) & `SharedPreferences` (`PreferencesManager`)
- **Push Notifications**: Google Cloud Messaging (GCM) via Google Play Services

### Server Backend (`Php/`)
- **Language**: PHP
- **Database**: MySQL (`mysqli` with prepared statements and `password_hash` / `password_verify`)
- **Push Relay**: Server-side cURL calls to the GCM HTTP endpoint

---

## Project Structure

```text
ChatNTravel/
├── Android/
│   ├── app/
│   │   ├── build.gradle
│   │   └── src/main/
│   │       ├── AndroidManifest.xml
│   │       ├── java/brickteamdevelopment/chatntravel/
│   │       │   ├── activity/   # Main, Login, SignUp, Chat, Profile, EditProfile, FullScreenImage, Settings
│   │       │   ├── adapter/    # RecyclerView & Spinner adapters
│   │       │   ├── gcm/        # GCM registration, push receiver, connectivity retry receiver
│   │       │   ├── helper/     # AppConfig, AppController, SQLiteHandler, PreferencesManager, Utility
│   │       │   └── model/      # UserItem, ChatItem, MessageItem
│   │       └── res/            # Layouts, drawables, menus, preferences, values
│   ├── build.gradle
│   └── settings.gradle
└── Php/
    ├── config.php              # Database credentials & GCM API key placeholders
    ├── db_connect.php          # MySQLi connection helper
    ├── db_handler.php          # Database queries and user/search operations
    ├── signup.php              # User registration & account deletion endpoint
    ├── login.php               # User authentication endpoint
    ├── details.php             # Profile fetch/update, image fetch & GCM token update endpoint
    ├── search.php              # Multi-keyword user search endpoint
    ├── send.php                # Message relay endpoint
    ├── gcm.php                 # GCM cURL client
    └── push.php                # Push notification payload builder
```

---

## Backend API Overview

All PHP endpoints accept `POST` requests routed via the `tag` parameter and return JSON payloads.

| Endpoint | `tag` | Description |
| :--- | :--- | :--- |
| `Php/signup.php` | `signup` | Creates a new user account with hashed password |
| `Php/signup.php` | `deleteUser` | Deletes an existing user account |
| `Php/login.php` | `login` | Verifies email/password and returns user profile data |
| `Php/details.php` | `getUserDetails` | Fetches full profile metadata for a user ID |
| `Php/details.php` | `updateDetails` | Updates profile details, image, and thumbnail |
| `Php/details.php` | `getUserImage` | Fetches full-resolution profile image |
| `Php/details.php` | `updateGcmRegId` | Stores/updates the user's GCM registration token |
| `Php/search.php` | `search` | Searches users matching space-separated terms across name, country, and job |
| `Php/send.php` | `send` | Sends a chat message to the recipient's device via GCM push |

---

## Configuration (Reference)

Sensitive credentials and server endpoints have been replaced with placeholders:

1. **Android Client** — `Android/app/src/main/java/brickteamdevelopment/chatntravel/helper/AppConfig.java`:
   - Set `URL_SIGNUP`, `URL_DETAILS`, `URL_SEARCH`, `URL_SEND`, and `URL_LOGIN` to your backend server base URL.
   - Set `ProjId` to your push messaging project/sender ID.
2. **PHP Backend** — `Php/config.php`:
   - Configure `DB_HOST`, `DB_USER`, `DB_PASSWORD`, `DB_DATABASE`, and `GOOGLE_API_KEY`.
   - The backend expects a MySQL `users` table with columns: `idUser`, `name`, `email`, `pwd`, `country`, `image`, `thumbnail`, `description`, `job`, `byear`, `visited`, `gcmregid`.
