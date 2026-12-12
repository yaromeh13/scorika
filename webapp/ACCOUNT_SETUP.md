# Scorika Web Account Setup

This document covers the shared account layer used by the Scorika web app. Its API action names, PHP helper names, session model, and user-data synchronization flow intentionally follow Hamrahang so the two projects remain maintainable in parallel.

## Database

For a new database, import `scorikai.sql`. It includes the account columns and these tables:

- `user_devices`: one refresh-token session per installation/device.
- `user_favorites`: favorites for Song, Book, and Author.
- `user_history`: playback history for Song only.

For an existing Scorika database, back it up and run `migrations/001_user_accounts.sql` once. The migration preserves the existing Telegram-related user columns and records, adds the email/password/profile metadata fields, and creates the three user-data tables. Empty legacy usernames are converted to NULL; duplicate non-empty usernames keep the earliest row's username, while later duplicates are preserved in `u_data.legacy_u_name` before being cleared so the unique login index can be created.

## Server configuration

Do not put signing keys or SMTP credentials in tracked PHP files.

Set these environment variables on the PHP host:

- `SCORIKA_JWT_SECRET`: a cryptographically random secret of at least 64 characters. Use a new value for Scorika; do not reuse Hamrahang's signing key.
- `SCORIKA_SMTP_HOST`: SMTP hostname.
- `SCORIKA_SMTP_PORT`: SMTP port (defaults to 587).
- `SCORIKA_SMTP_USER`: SMTP username.
- `SCORIKA_SMTP_PASS`: SMTP password.
- `SCORIKA_SMTP_SECURE`: `tls` or `ssl` (defaults to `tls`).
- `SCORIKA_SMTP_FROM`: verified sender address (defaults to `noreply@scorika.ir`).

Email delivery falls back to PHP `mail()` when SMTP host is not configured. Registration and email-change flows require working outbound email. Session issuance and refresh are disabled until `SCORIKA_JWT_SECRET` is configured.

## API contract

### Authentication and devices — `?_qjs=ual`

The JSON body uses the Hamrahang shape `{ "a": "action", ... }`.

Supported actions:

- `login_password`
- `register_email`
- `verify_email`
- `resend_verify_email`
- `request_password_reset`
- `reset_password`
- `change_password`
- `update_profile`
- `request_email_change` / `request_email_add`
- `confirm_email_token`
- `refresh_session`
- `logout`
- `list_devices`
- `revoke_device`

Protected actions use an access token in the `Authorization: Bearer` header. Refresh tokens are stored hashed in `user_devices`; the raw refresh token is returned only to the client.

Scorika does not implement QR pairing, TV login, or device-code confirmation.

### Favorites and history — `?_qjs=uac`

The JSON body uses the Hamrahang envelope:

```json
{
  "q": {
    "a": "get_favorites",
    "p": "song",
    "q": [11210701],
    "items": {}
  }
}
```

Canonical content IDs are shared across SQL, PHP, and web storage:

| Content | `item_type` |
|---|---:|
| Song | 0 |
| Book | 1 |
| Author | 2 |

Favorite actions: `get_favorites`, `fav_add`, `fav_remove`, `fav_toggle`, `sync_favorites`, and `get_user`.

History actions: `get_history` and `sync_history`. History accepts Song only; opening a Book or Author does not create a history record.

Sync is additive, matching Hamrahang's local-first behavior. A pull merges server records into local records; manual favorite sync uploads local-only items. Removing a favorite uses `fav_remove` directly. Local favorites and history are retained when logging out.

## Web localStorage

- `did`: stable browser installation ID, shared naming convention with Hamrahang.
- `hm_user`: cached lightweight profile.
- `hm_rftk`: refresh token.
- `hm_settings`: web settings (including `scrollPaging`).
- `hm_favorites`: local Song/Book/Author favorites.
- `hm_history`: local Song playback history.

The previous Scorika `scorika_settings` value is migrated to `hm_settings` on first read. Access tokens are memory-only and are not written to localStorage.

## Deliberately excluded

Scorika has no TV app, QR login, playlists, or Audio/Video settings. The account page currently includes a Synthesizer settings placeholder for later web-specific controls.
