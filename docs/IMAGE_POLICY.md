# Scorika Shared Image and Artwork Policy

> **Status:** Canonical cross-platform policy for catalog and media artwork.
> **Scope:** Web App, Android, shared API metadata, and every UI surface that displays catalog artwork.
> **Implementation reference:** `android/core/src/main/java/ir/scorika/tv/util/ImageResolver.kt` and `webapp/s_api.php` (`S_image_metadata()`).

## 1. One source of truth

This document is the single source of truth for image-source selection and artwork presentation across Scorika. Home cards, search results, browse/list rows, detail headers, More sheets, related-item cards, hero backgrounds, and any future catalog surface must follow it.

- Do not select an image ad hoc in an adapter, Fragment, page renderer, or player.
- Do not treat arbitrary image URLs carried by a navigation card/player as interchangeable with the canonical catalog artwork.
- Resolve artwork from the loaded catalog item's metadata using the shared resolver contract.
- Android uses Core `ImageResolver`; the Web App must implement equivalent source selection. Platform-specific image-loading libraries do not change the source priority.
- A screen may choose its frame size, aspect ratio, shape, and placeholder according to the item/purpose rules below. It may not invent a different source priority.

## 2. API metadata contract

The PHP API's `S_image_metadata()` normalizes legacy image data for catalog items:

- `meta.tmb` is the primary thumbnail. If the stored legacy `tmb` is an array, its first entry is exposed as the thumbnail string only when that first entry is non-empty; the API does not scan later entries to find a replacement.
- `meta.pic` retains the full ordered legacy `tmb` list.
- Other metadata such as `art`, `tmv`, and `cvr` is separate data. Their presence does not make them general-purpose thumbnail fallbacks.
- All fields are optional. A missing or blank image field must be handled without a crash or a fabricated URL.
- Keep the original value/order from the API. Do not rewrite filenames, invent alternate extensions, or build URLs from unrelated metadata.

## 3. Canonical source priority by purpose

Use only the applicable resolver below; do not create extra fallbacks.

| Item / purpose | Canonical source |
|---|---|
| Song artwork (all catalog surfaces) | `meta.tmb` |
| Book artwork (all catalog surfaces) | `meta.tmb` |
| Author card / thumbnail | `meta.tmb` |
| Author detail artwork | `meta.art`, then Author thumbnail (`meta.tmb`) |
| Playlist artwork | `meta.tmb` |
| Wide hero background | `meta.art`, then `meta.tmv` |
| Owner/avatar icon | Existing owner-icon resolver contract only; do not substitute catalog-item rules |

Additional rules:

- `meta.pic` is the retained image-list/gallery data; it is not an automatic fallback for a missing `tmb`.
- `meta.cvr` is not currently part of the canonical `ImageResolver` priority. Do not start using it as a cover fallback without an explicit product decision and a coordinated resolver/policy update.
- `meta.tmv` is a hero fallback only. It must not replace Song, Book, or Author card thumbnails.
- Author card and Author detail intentionally have different sources: cards use `tmb`; detail uses `art` first and then `tmb`.
- A full URL already supplied by the canonical field is preserved. A relative filename is resolved against the Scorika image base `https://scorika.ir/image/`. Do not use the API host as the image CDN base.

## 4. Presentation rules

Image source and image presentation are separate concerns. Cropping must not cause a screen to choose a different source.

| Item / purpose | Frame and transformation |
|---|---|
| Song card, list, detail, and More artwork | Square frame; CENTER_CROP; rounded corners where the surface uses them |
| Book card, list, detail, and More artwork | Portrait 3:4 frame; CENTER_CROP; rounded corners where the surface uses them |
| Author card and Author detail | Circular frame/crop |
| Wide hero background | Wide frame; crop to fill the hero region |

- Book artwork is not FIT_CENTER. Keep the 3:4 frame, but use CENTER_CROP consistently. This applies to Home, Browse, Search, Bookmarks, related lists, Detail, and More.
- The item kind determines the presentation in every layout: Book cards and rows remain 3:4 in both Grid and List, regardless of which screen or navigation source supplied them. A layout or section must not infer that an item is a Song merely because it came from a generic Search, Browse, or Home source.
- Do not stretch images or change their intrinsic aspect ratio.
- Keep item-specific placeholders consistent across all surfaces: Song placeholder for Song, Book placeholder for Book, Author placeholder for Author.
- A missing image uses the correct placeholder; do not substitute another catalog item's image or a generic unrelated image.
- Loading failure must fall back to the placeholder and must not block catalog content or navigation.
- Reuse the shared Android `CardPlaceholders.loadArtwork()` pipeline and Core resolver. The Web App should centralize equivalent resolution rather than duplicating source-selection conditions across pages.

## 5. Change requirements

Before changing image behavior:

1. Inspect the current API metadata builder and Core `ImageResolver`.
2. Update this document if an approved source or priority changes.
3. Update Android and Web App implementations to match the same source contract.
4. Update affected UI surfaces without adding local exceptions.
5. Verify missing/blank metadata, relative paths, absolute URLs, and each item-specific placeholder.
6. Verify crop and frame ratio independently: source selection must remain unchanged when a layout changes.

Any exception must be explicitly documented here and approved before implementation. Do not leave contradictory image rules in platform-specific policies.
