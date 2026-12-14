# Google Play: inoutin

Everything to paste into Google Play Console for the first release. Images are in this folder.

## App details

| Field | Value |
|---|---|
| App name (max 30) | inoutin: Trip Planner |
| Package name | com.inoutin.android (created in Play Console; com.inoutin.app was taken) |
| Default language | English (United Kingdom) or English (United States) |
| App or game | App |
| Free or paid | Free |
| Category | Travel & Local |
| Contact email | contact address you want shown publicly |
| Website | https://inoutin.com |
| Privacy policy | https://inoutin.com/privacy |

**Short description** (80 characters, the limit):

> Plan trips with real travel times, find a day out near you, read honest reviews.

**Full description**:

> inoutin plans trips that fit your time, budget and mood.
>
> PLAN A TRIP
> Pick a place, choose how many days, who is going and what you enjoy. inoutin builds a day-by-day plan with real travel times between stops, a lunch break, and more ideas nearby. Change the order, move a stop to another day or remove it, and open each day's route in your map app.
>
> DAY OUT NEAR ME
> Use your location (or type a town), say how far you want to travel and what you are in the mood for. inoutin suggests places that fit, with travel times by car, two-wheeler, bus or taxi.
>
> EXPLORE
> Destinations around the world, the best things to do and places to eat, with photos from Wikimedia Commons credited to their photographers.
>
> MY TRIPS, EVEN OFFLINE
> Keep the trips you like in My trips. They are saved on your phone, so they open without a connection.
>
> HONEST REVIEWS
> Read reviews from travellers and write your own. Every review follows our guidelines, and some are read by a person before they go live.
>
> TRAVEL BLOG
> Destination guides, itineraries, food and travel tips.
>
> inoutin is free. It never takes payments: some links go to partner sites such as table booking, and inoutin may earn a commission when you book there, at no extra cost to you.

## Graphics

| Asset | File |
|---|---|
| App icon, 512 x 512 PNG | `icon-512.png` |
| Feature graphic, 1024 x 500 PNG | `feature-1024x500.png` |
| Phone screenshots, 2 to 8 | from the `ci-screens` branch of this repository (pick the best 4 to 8 once the app API is live) |

## App content answers

**Privacy policy**: https://inoutin.com/privacy

**Ads**: No, the app does not contain ads. (Partner booking links are not ads.)

**App access**: Some features need an account (My trips, writing reviews). Give Google a test account: create one on inoutin.com, confirm its email, and enter its email and password under "All or some functionality is restricted".

**Content rating questionnaire** (category: Reference, News, or Educational / or "All other app types"):
- Violence, sexuality, language, controlled substances, gambling: No.
- Users can interact or exchange content: Yes (public reviews written by members; they are checked against guidelines and can be reported).
- Shares the user's location with other users: No.
- Digital purchases: No.

**Target audience**: 18 and over (accounts are for people aged 18 or over).

**News app**: No. **Government app**: No. **Health app**: No. **Financial features**: None.

**Account deletion**
- Delete account URL: https://inoutin.com/delete-account
- In the app: Account, Delete my account.

### Data safety

Data is encrypted in transit (HTTPS): **Yes**. Users can ask for their data to be deleted: **Yes**.

| Data type | Collected | Shared | Optional? | Purposes | Notes |
|---|---|---|---|---|---|
| Personal info: Name | Yes | No | Optional (only with an account) | Account management, App functionality | The display name shown on reviews |
| Personal info: Email address | Yes | No | Optional (only with an account) | Account management | Checked by an email verification service working for us |
| Location: Approximate location | Yes | No | Optional | App functionality | Day out near me only; processed ephemerally, not stored |
| Location: Precise location | Yes | No | Optional | App functionality | Day out near me only; processed ephemerally, not stored |
| App activity: Other user-generated content | Yes | No | Optional | App functionality | Reviews and kept trip plans |
| App activity: In-app search history | No | | | | Searches are not stored with the account |

Not collected: financial info, health, messages, photos and videos, audio, files, calendar, contacts, web browsing, device or other IDs, crash logs, diagnostics. The app has no analytics or advertising SDK.

## Release steps

1. Create the app in Play Console (All apps, Create app) with the name and details above.
2. Set up **Play App Signing** (default). The `.aab` from GitHub must be signed with the **upload key**: add the four signing secrets described in the README, then push or re-run the build.
3. Testing first: Testing, Internal testing, create a release, upload `app-release.aab` from the latest "Test build" on the GitHub Releases page, add your own Google account as a tester.
4. If the developer account is a **personal** account created after November 2023, Google requires a **closed test with at least 12 testers for 14 days** before production. Organisation accounts do not have this rule.
5. Complete the store listing, app content and data safety sections, then send the release for review. First reviews usually take a few days.
6. After the first release, add the app's SHA-256 signing certificate (Play Console, App integrity) to `https://inoutin.com/.well-known/assetlinks.json` so inoutin.com trip and blog links open straight in the app.
