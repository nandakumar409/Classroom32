# Permissions

Expected merged-manifest permissions (checked by the `checkManifests` Gradle task in CI):

| Build | Permissions |
|---|---|
| offline | `USE_BIOMETRIC`, `USE_FINGERPRINT` (added by the biometric library, both normal-level), plus the app-specific `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` that AndroidX adds |
| onlineOptIn | the same, plus `INTERNET` |

The gate fails on any permission that is not in that list. It also fails on the forbidden list from
blueprint section 1.2 (media, storage, contacts, SMS, call log, location, microphone, camera, calendar,
accounts, phone state, usage access, query-all-packages, overlay, accessibility, device admin, VPN,
notification listener).

Other manifest rules checked: `allowBackup="false"`, no cleartext traffic, and every component
`exported="false"` except `MainActivity`. The profile-installer receiver, which AndroidX exports by default,
is removed with `tools:node="remove"`.

The app also shows the permissions of the installed build on Settings > Privacy and permissions.

## Decision table (blueprint section 7)

| Capability | In this build |
|---|---|
| Core study, reports | on, private storage only |
| Biometric app lock | optional, off by default |
| Single-file import | built: one file picked with `ACTION_OPEN_DOCUMENT`, read once, URI not kept |
| Cloud AI | online build only, off until consent |
| Learning links, focus timer, DND, hide apps, lock apps | not built |
| App usage history, contacts, SMS, photos, location, microphone, broad files | never |
