# Atlas Postcard UI Redesign — Travel Stories

## Intent

Travel Stories now follows an **Atlas Postcard** visual direction: a travel-editorial interface built around cartography, mailed keepsakes, and warm paper rather than a generic app dashboard.

## Palette and travel language

- **Atlas navy:** `#263455` — app bar, map-inspired surfaces, and dark actions
- **Copper:** `#E67848` — primary publishing actions and postcard rails
- **Sea glass:** `#86CFC7` — travel-type stamp outlines
- **Sand:** `#F6E4C9` — rating labels and warm travel accents
- **Parchment:** `#FFF9EE` — application background
- **Soft ink:** `#2A3240` — readable editorial text

The interface uses thin postcard-style cards, copper top rails, stamp-like travel-type labels, sand rating tags, and an atlas/navigation vocabulary: **Postcard Atlas**, **Send a Postcard**, and **My Atlas**.

## UI changes

| Area | Atlas Postcard treatment |
|---|---|
| Toolbar | Atlas-navy bar with a compact rounded bottom edge. |
| Login | Navy “Go far. Write it down.” travel banner with copper entry action. |
| Register | Warm parchment onboarding for building a travel atlas. |
| Feed | “Atlas Postcards” masthead and card stack inspired by mailed travel keepsakes. |
| Story cards | Copper top rail, sea-glass travel stamp, sand rating tag, and postcard action. |
| Create Story | “Send a place home” form with framed photo area and copper send action. |
| My Stories | “Your Travel Atlas” page with a copper-outlined inline postcard editor. |
| Drawer | Atlas Postcards header and destination-focused navigation labels. |
| Documentation | Travel logo and README mock-ups regenerated to match this visual direction. |

## Features preserved

This redesign only changes presentation. Existing Kotlin, Firebase, Firestore, navigation IDs, ViewBinding IDs, and functional features remain intact:

- Email/password registration, sign-in, reset email, password update, and logout
- Case-insensitive username reservation
- Live Firestore story feed and destination/travel-type search
- One-photo travel stories with destination, category, rating, and story text
- Image compression and Firestore data-URI storage
- Owner-only edit/delete actions through My Stories
- Firebase Authentication and Firestore ownership rules

## Updated Android resources

```text
app/src/main/res/values/colors.xml
app/src/main/res/values/themes.xml
app/src/main/res/drawable/
app/src/main/res/layout/activity_main.xml
app/src/main/res/layout/nav_header.xml
app/src/main/res/layout/fragment_login.xml
app/src/main/res/layout/fragment_register.xml
app/src/main/res/layout/fragment_feed.xml
app/src/main/res/layout/fragment_create_story.xml
app/src/main/res/layout/fragment_my_stories.xml
app/src/main/res/layout/fragment_change_password.xml
app/src/main/res/layout/item_story.xml
```
