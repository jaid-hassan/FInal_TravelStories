# Travel Stories - A Firebase-Based Travel Story Sharing App

<p align="center">
  <img src="docs/images/travel-stories-logo.png" alt="Travel Stories logo" width="260">
</p>

<p align="center">
  <strong>Share travel moments, discover new destinations, and find inspiration for your next journey.</strong>
</p>

## Objective

The objective of **Travel Stories** is to provide a simple and secure Android platform where travellers can share destination experiences. Users can create an account, post one travel photo with a destination, travel type, trip rating, and personal story, search stories by destination or travel type, and manage only the stories that they created.

## Introduction

Travel Stories is a Kotlin Android application developed in Android Studio with Firebase Authentication and Cloud Firestore. The application follows a clear student-project workflow: a traveller signs in, explores destination stories, searches the feed, creates a story with one photograph, and can later edit or delete their own post.

The redesigned UI follows an **Atlas Postcard** direction: deep atlas-navy brand surfaces, copper primary actions, sea-glass travel stamps, sand rating tags, and warm parchment backgrounds. Postcard cards, a map-and-stamp vocabulary, and editorial dark-ink typography give the application an independent travel identity. The project uses **Cloud Firestore**, not Firebase Realtime Database, and avoids paid APIs. Because Firebase Cloud Storage requires a billing-enabled project under current Firebase policy, the app compresses a selected image and saves a small data URI inside the Firestore story document. This approach is suitable for a small classroom/demo project, not a high-volume production image platform.

## Features

### Account Management

- Register with a unique username, email address, password, and password confirmation.
- Reserve case-insensitive unique usernames through the `usernames/{lowercaseUsername}` collection.
- Sign in with Firebase email/password authentication.
- Restore an existing authenticated session when the app is reopened.
- Send a password-reset email from the Login screen.
- Change a password after confirming the current password.
- Log out securely from the navigation drawer.

### Travel Story Management

- Add exactly one travel image for every story.
- Enter a destination, travel type, one-to-five trip rating, and a 10–1024 character personal story.
- Preview the selected image before posting.
- Compress and resize the selected image before saving so it remains inside a Firestore-safe document size.
- View only the signed-in user's stories on **My Stories**.
- Edit destination, travel type, trip rating, story text, or image from an inline editor.
- Delete a story after a confirmation dialog.

### Destination Discovery

- Browse a live RecyclerView feed of shared travel stories.
- Each story card includes the travel image, destination, travel type, rating, username, date, and story text.
- Search while typing by **destination** or **travel type**.
- Search is case-insensitive: `Beach`, `beach`, and `BEACH` return the same matching results.
- Pull down to refresh the story feed.

### Navigation and Security

- Navigation drawer: Feed, Add Story, My Stories, Change Password, and Log Out.
- Drawer header displays the current user's username and email address.
- Firestore rules require authentication and enforce story ownership.
- A user can update or delete a story only when the stored `uid` matches their Firebase Auth UID.
- Private `users/{uid}` profiles remain protected; story cards include only the display username needed by the feed.
- Clear validation, loading states, and network error feedback are included.

## Workflow

### New Traveller

1. Open the app and select **Create an account**.
2. Enter a unique username, valid email address, password, and matching confirmation password.
3. Firebase Authentication creates the account and a Firestore transaction reserves the lowercase username.
4. The user is taken to the Story Feed.

### Signed-In Traveller

1. Browse recent travel stories on the Feed.
2. Use the search box to find a destination or travel type.
3. Open the drawer and select **Add Story**.
4. Select one local JPG/PNG travel image, enter the destination and travel type, choose a trip rating, and write the story.
5. Select **Post Story**; the compressed image and story data are saved to Firestore.
6. Open **My Stories** to edit the story or delete it after confirmation.
7. Use **Change Password** or **Log Out** from the drawer when needed.

## Methodology

The application follows a standard Android architecture suitable for a small Kotlin/Firebase project:

- **Kotlin + XML:** Kotlin manages application behaviour; XML provides the Android layouts.
- **Single Activity + Fragments:** `MainActivity` hosts navigation and the drawer. Individual Fragments provide Login, Register, Feed, Add Story, My Stories, and Change Password screens.
- **Repository pattern:** `FirebaseRepository` keeps Firebase calls separate from UI code.
- **Firebase Authentication:** Handles email/password account creation, sign-in, session persistence, password-reset email delivery, reauthentication, and password updates.
- **Cloud Firestore:** Stores user profiles, username reservations, and story documents. Snapshot listeners provide live Feed/My Stories updates.
- **ImageCodec:** Uses Android's Open Document picker, retains image read access, reduces image size, JPEG-compresses it, and converts it to a small data URI before posting.
- **Firestore Security Rules:** Protect user profiles, username reservations, and story ownership on the server side.

## Application Benefits

- Gives travellers a focused place to share destination experiences and personal trip stories.
- Keeps the travel image, destination, travel type, rating, author, date, and story text together in one readable card.
- Supports instant destination discovery through live search.
- Gives authors control over their own content without allowing them to modify another traveller's story.
- Uses Firebase services appropriate for a small classroom/demo application without requiring paid APIs.

## Screenshots

> **Note:** The images below are Atlas Postcard UI mock-ups created from the redesigned XML layouts. Replace the files inside `docs/images/` with emulator screenshots before publishing if real runtime screenshots are required.

### Account Management

| Login | Create Account | Change Password |
|---|---|---|
| <img src="docs/images/login.png" alt="Travel Stories login screen" width="220"> | <img src="docs/images/register.png" alt="Travel Stories create account screen" width="220"> | <img src="docs/images/change_password.png" alt="Travel Stories change password screen" width="220"> |

### Destination Discovery and Navigation

| Travel Story Feed and Search | Navigation Drawer |
|---|---|
| <img src="docs/images/feed.png" alt="Travel Stories story feed screen" width="250"> | <img src="docs/images/drawer.png" alt="Travel Stories navigation drawer" width="250"> |

### Story Creation and Management

| Add Travel Story | My Stories / Inline Edit |
|---|---|
| <img src="docs/images/create_story.png" alt="Travel Stories create story screen" width="250"> | <img src="docs/images/my_stories.png" alt="Travel Stories My Stories screen" width="250"> |

## Firebase Data Design

```text
users/{uid}
  uid, username, usernameLowercase, email, createdAt

usernames/{lowercaseUsername}
  uid, username

stories/{storyId}
  uid, username
  destinationName, destinationNameLowercase
  travelCategory, travelCategoryLowercase
  rating, storyText, photoBase64
  createdAt, updatedAt
```

## Getting Started

1. Download or clone this repository.
2. Open the outer **`TravelStories`** folder in Android Studio — do not open only the `app` folder.
3. Wait for Gradle sync to finish.
4. Create a Firebase project and register an Android app with this package name:

   ```text
   com.travelstories.app
   ```

5. Download Firebase's `google-services.json` file and place it here:

   ```text
   TravelStories/app/google-services.json
   ```

6. Enable **Email/Password** under Firebase Console → Authentication → Sign-in method.
7. Create a **Cloud Firestore** database in Production mode.
8. In Firebase Console → Firestore Database → Rules, publish the contents of:

   ```text
   firebase/firestore.rules
   ```

9. Select an emulator or Android device and click **Run ▶** in Android Studio.

> Do not paste `firebase/firestore.rules` into **Realtime Database → Rules**. This project uses Cloud Firestore, and the two rule formats are different.

## Requirements

- Android Studio with JDK 17 support
- Android SDK / emulator or a physical device running API 24 (Android 7.0) or newer
- Internet connection for Firebase services and Gradle dependency download
- Firebase project with Authentication and Cloud Firestore enabled
- `google-services.json` placed in `app/` (not included in the repository because it belongs to your Firebase project)

## Project Structure

```text
TravelStories/
├── app/
│   ├── src/main/java/com/travelstories/app/
│   │   ├── data/       # Story model and Firebase repository
│   │   ├── ui/         # Activity, fragments, RecyclerView adapter
│   │   └── util/       # Image compression and view helpers
│   └── src/main/res/   # XML layouts, theme, navigation, menu, drawables
├── docs/
│   ├── images/         # README logo and UI mock-ups/screenshots
│   ├── UI_REDESIGN.md  # Atlas Postcard visual-system notes
│   ├── Travel_Stories_Project_Report.docx
│   └── Travel_Stories_Project_Presentation.pptx
├── firebase/
│   ├── firestore.rules
│   └── storage.rules   # disabled reference; Cloud Storage is not used
├── README.md
└── build.gradle.kts
```

## Testing Checklist ....

- [ ] Invalid email, missing password, mismatched password, and duplicate username show clear feedback.
- [ ] A remembered signed-in user opens directly on the Story Feed after restarting the app.
- [ ] A story cannot be posted without one photo, destination, travel type, trip rating, and valid story text.
- [ ] Search matches destination and travel-type values without case sensitivity.
- [ ] A user can edit or delete only their own stories.
- [ ] Incorrect current password is rejected during password change.
- [ ] Password-reset email requests show clear feedback from the Login screen.
- [ ] Logging out returns to Login and does not reopen authenticated pages with Back.

## Contributions

This is a student project. Improvements and suggestions are welcome. Before adding a feature, keep the project's free-plan requirement and Firebase security rules in mind. If you change the Firestore document structure, update `firebase/firestore.rules` at the same time.

## Contact

```text
jaidhassan7200@gmail.com
```

## Author

**Jaid Hassan**  
**2320375**  
*Department of CSE*  
*University of Brahmanbaria*  
**Year:** 2026
