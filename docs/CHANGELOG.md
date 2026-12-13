# Changelog

All notable product changes are recorded in this document.

## [1.10.1] - 2026-12-13

### Changed

- Start screen: the logo turns in, then the name "beOUT" (light lilac "be", bold white "OUT") settles from wide letter spacing, with a small spaced "STREAMS" under it. The side menu uses the same typeset name.
- Screensaver: wide pictures of titles from your subscription moving slowly (TMDB pictures when a key is set), with the title, year and rating, the time and date, a "Continue watching" card for the last title and tonight's match from the site's feed. Everything shifts a little every minute to protect OLED screens; without pictures a slow beOUT gradient is shown instead of a black screen.

## [1.10.0] - 2026-12-13

### Added

- Sound from another channel (Live TV): hold OK › Sound › "Sound from another channel", then pick the channel. The picture stays on the current channel (muted) and the sound plays from the other one (its picture is not decoded).
- Timing bar to line the sound up with the picture: Left/Right move the sound by 0.1 s, holding moves it by 1 s, up to 15 s either way. The earlier stream is held back for the chosen time (a live stream cannot be moved forward). The timing is kept for each pair of channels and applied next time.
- "Adjust sound timing" and "Back to original sound" in the panel; zapping to another channel returns to the original sound.
- Known limits: both streams download at once (about 30 Mbit/s for 4K + HD), the subscription must allow 2 connections, and the timing can drift if a stream stalls.

## [1.9.1] - 2026-12-13

### Added

- Series pages now have "+ My list" and the trailer button (when the provider sends a trailer), as film pages already had.
- "New" marks: a series shows "New" when the provider added an episode since you last opened it, and Home gets a "New episodes" row for those series.
- The in-player channel list shows what each channel is playing now, with its progress.

## [1.9.0] - 2026-12-13

### Changed

- New look "beOUT 2 – Royal", matched to the beOUT website's purple: deep navy-purple backgrounds, lilac for focus and brand, white text, gold only for ratings and 4K, red LIVE badges. It is the default theme for everyone (other themes stay in Settings › Appearance).
- Rounded corners everywhere in place of the cut corner; plain white focus ring with a lilac glow; no light sweep.
- Film and series cards: the name and "year · ★ rating" now sit under every poster, always visible; the rating chip on the poster is gone.
- Settings sections use the brand colour instead of mixed colours.

## [1.8.2] - 2026-12-13

### Added

- Themes: Settings › Appearance has 6 app colours (fuchsia, violet, sky, mint, sunset, rose) and 3 backgrounds (warm, night, black). The whole app changes at once and the choice is kept.

## [1.8.1] - 2026-12-13

### Added

- beOUT panel in the player: hold OK (or press "More") to open it on the screen edge while the video keeps playing. Tabs: Picture (aspect ratio, video quality), Sound (audio track, mute, A/V sync), Subtitles (track, size, text colour, background, applied at once), Playback (speed, stop playback after, idle standby), More (picture in picture, cast). Back closes it.
- Episodes of the current season in a strip above the player controls (Up from the progress bar); the playing episode has a gold frame.

## [1.8.0] - 2026-12-13

### Added

- Faster seeking with the remote: presses close together jump further (10 s, then 30 s, then 60 s).
- A slim "glance" bar while seeking with the controls hidden: name, season and episode, progress and how far the jump goes ("+00:30"). It fades away on its own.
- "Skip intro" on episodes: in the first minutes, press OK to jump 85 s (once per episode). IPTV providers do not send intro times, so the jump is fixed.

### Changed

- "Up next" card: larger picture, gold label, fuchsia countdown ring, clean "Episode 4 · title" and "Season 1", white "Play now" button.
- "Resume" card: lighter, the video stays visible behind it, white "Resume" button.
- Audio, subtitle, quality and speed choices open as a panel on the screen edge instead of a box in the middle, with radio rows (focused row white, chosen one with a fuchsia dot).
- In-player channel list: slimmer edge panel, compact rows with channel logo, quality badge (4K/FHD/HD) and a white focused row.

## [1.7.2] - 2026-12-12

### Changed

- New player bar for films and episodes: the name is written once (clean, with "Season 1 · Episode 1" under it), a slim violet-fuchsia progress bar with time left, drawn icons for back 10 s / play / forward 10 s instead of emoji, and one row of tools with icons. Less used tools (sleep timers, picture in picture, cast, aspect ratio, mute) are under "More". The bar sits over a dark fade instead of a large box.
- The Live TV player uses the same drawn icons.
- Fonts: Cairo for Arabic and Inter for English everywhere; the Kufi headings are gone.
- The background picture now disappears completely once you scroll below the hero.

### Fixed

- The folded side menu now opens when the mouse is over it (Android players on a PC) and when the remote focus enters it.
- After saving the TMDB key in Settings, focus returns to the key row, so the same key press can no longer open the subscription screen.

## [1.7.1] - 2026-12-12

### Changed

- The side menu folds to icons so the screen keeps its space; moving onto it opens it over the page with the section names, and it folds again when you leave it.
- Search button in the top corner of Home, Movies, Series and Live TV.
- Row titles on Movies and Series are cleaner ("TOP MOVIES ⁴ᴷ" reads "TOP MOVIES 4K", "AR| …" reads "AR · …"), and "See all" sits small beside the title.
- Posters stay clean: the name shows only on the card you stand on. Ratings use one format ("★ 7.2").
- Live TV group names are cleaned the same way, and the groups column is a little narrower.

### Fixed

- The Home hero is never empty: when TMDB gives nothing, it shows the newest titles of your list.
- The background picture no longer mixes with the cards when you scroll down; it comes back at the top.
- Live TV opened on an empty Favorites group that kept saying "Loading channels…"; it now opens All channels when Favorites is empty.

## [1.7.0] - 2026-12-12

beOUT Signature: a look of its own.

### Changed

- New identity: cards, buttons, chips and panels have one corner cut on a slant (the fold of the logo ribbon) instead of round corners.
- The logo's violet-to-fuchsia ribbon is the brand colour: the focused card gets a white-fuchsia-violet ring, a soft glow and a band of light crossing it; progress bars and Top 10 numbers use the same ribbon.
- Warm black background; gold for ratings, LIVE badges and 4K.
- The side menu is written in words with a Kufi font (Reem Kufi, SIL Open Font License) instead of icons; Search and Settings are two small buttons at its bottom.
- Big headings use Reem Kufi.
- Live TV channel rows are compact (40-44 high instead of 58-62): number, small logo, name, programme now, quality badge and a thin progress line on one line, so about twice as many channels fit.
- Sports matches look like cinema tickets; the channel banner is a slanted ribbon with the channel number in the ribbon colours.

### Added

- Control from the beOUT website: the panel's new section "TV app" switches menu buttons on and off and orders them, switches features (Sports, Pick for me, TMDB, platform tiles, screensaver and its delay), hides home rows, sets the hero slides, the match channels, a one-time message, the contact links, the channel row size and language of new installs, and the lowest allowed version (older apps are asked to update). The app reads it at every start; the GitHub file and the copy on the device stay as fallbacks.

## [1.6.0] - 2026-12-12

### Added

- Sports: matches of today and the coming days (the same source as the beOUT web player), live scores, and a Watch button that opens the channel showing the match from your subscription.
- Settings from the beOUT website: side rail buttons (show, hide, order), TMDB, sports source and channels, home rows, hero slides, contact links and a one-time message can be changed without a new release (see docs/BEOUT-APP-CONFIG.md).
- TMDB works without typing a key: the app uses the beOUT website, which keeps the key on its server. A key typed in Settings > TMDB still wins.
- Title logos from TMDB in the hero and on details pages, and TMDB backdrops for titles of the subscription.
- Logos for every platform tile (STARZ, Peacock, Crunchyroll, Yango Play, TOD, stc tv).

### Changed

- Titles no longer show provider codes such as "4K-FR-HDR -" or "AR-TR-S -", and big headings hide the year (it is shown next to the rating).
- Seasons are always named the same way ("Season 1", "الموسم 1"), whatever the provider wrote ("Sezon 1").
- Episode lengths read "2h 39m".
- Changing channels shows a slim receiver banner (number, logo, name, programme now and next, progress, clock); the full channel menu opens with OK.
- The channel menu buttons are single-word pills.
- Dialogs, selection lists, the sign-in screen and the programme guide use the new look (glass panels, violet highlights, white focused buttons).
- "Pick for me" on the home opens a random well-rated title of your subscription.
- Screensaver: after 5 minutes without a key press, the pictures of the titles you looked at drift across the screen with the emblem and the clock (not on Live TV). Any key closes it.

## [1.5.0] - 2026-12-11

beOUT Cinema, stages B to E: the new look on every screen.

### Changed

- One details page for films, series and TMDB titles: the title's picture fills the screen, with rating, year, length, story and pill buttons (Play or Resume, Trailer, My list). Series show seasons as chips and episodes as wide cards with their picture, length and how much you watched.
- Movies and Series: the featured title has no frame and sits on the full-screen backdrop; chips are glass pills (violet when chosen, white when focused); cards glow violet on focus; Continue watching uses wide cards with a violet progress bar.
- Search fields are large glass pills.
- Live TV in TiviMate style: channel number, logo, name, current programme and its progress on each row; the focused channel turns white; groups and the live preview use the new look with a LIVE badge.
- Player: glass pill buttons that turn violet with a white ring on focus; darker, clearer panels.
- Settings: sections as pills (violet when chosen, white when focused).
- Animated start screen: the emblem grows in over a violet glow, then the wordmark rises in. The app opens on the dark canvas colour instead of black.

## [1.4.0] - 2026-12-10

beOUT Cinema, stage A: new look for the app shell and the home.

### Added

- Side rail instead of the top bar: icons only on the screen edge (right in Arabic, left in English); it opens with the section names when you move onto it.
- Live backdrop: the picture of the title you stand on fills the screen behind everything and changes with a soft fade.
- One bundled font for English and Arabic (IBM Plex Sans Arabic, SIL Open Font License, see third_party_licenses/).

### Changed

- The home hero has no frame any more; it sits on the full-screen backdrop and its height follows the screen, so it is no longer cut on short windows such as PC emulators.
- Poster cards are clean pictures: on focus they grow, get a white frame and a violet glow, and show their name.
- Top 10 rows show big outlined numbers behind the posters.
- Faster pictures: smaller TMDB posters and a larger picture cache (250 MB on disk).

## [1.3.0] - 2026-12-10

beOUT Streams: home, pages and data of the beouts.com web player.

### Added

- Settings > TMDB: enter your own TMDB API key (v3 key or v4 read token; it is checked before it is saved) and choose the country for Top 10 (automatic by default, detected from the internet connection like the web player).
- Home in the web player's order: Live now, a hero slide show of today's trending titles in the subscription, Top 10 in your country, Platforms, Continue watching, My list, New this week, latest films and series, Top 10 films and series today, Because you watched, top rated lists, In cinemas now and genre rows.
- Platform pages (Netflix, Prime Video, Shahid, OSN+, beIN and more): the subscription's groups of that platform.
- TMDB title page with picture, story, genres, cast, trailer and similar titles; titles outside the subscription say so. Person pages with biography and works.
- My list tab with saved films and series.

### Changed

- Film and series names are shown without the provider's language tag ("IR - ").
- The sports section was removed.

## [1.2.0] - 2026-12-10

beOUT Streams, design stages 2 to 4 and fixes after the first test.

### Added

- Sports section in the top bar: matches of the main football leagues and the NBA for yesterday, today and tomorrow, with live scores (ESPN public data).
- Movies and Series open with a large backdrop picture of the featured title, with year, rating, genre and its story.
- The channel banner in the player looks like a satellite receiver: large channel number, larger logo and channel name, the current time, and bigger programme titles.

### Changed

- Top bar: only the beOUT emblem at the start, the sections centred.
- Arabic labels: "Live", "Series" and "TV guide" use the usual words.
- English is the default language again (every language stays selectable in Settings).
- Adding a provider offers only MAC Portal, Xtream Codes and M3U link.

## [1.1.0] - 2026-12-10

beOUT Streams, design stage 1 (based on StreamVault by David Nashash).

### Changed

- New look taken from the beouts.com web player: dark ink background with a violet glow, glass top bar with the beOUT logo, violet accents.
- Larger text everywhere for viewing from the sofa.
- The focused section in the top bar is a white pill, so the remote position is easy to see.
- Arabic is the app language of a new install (all languages stay selectable in Settings).
- The start screen shows the beOUT logo.

## [1.0.10] - 2026-05-11

### Added

- Added Import Backup to startup provider setup, so new installs can restore saved providers from a backup instead of entering provider details manually.
- Added Android TV-friendly backup sharing and open-with import fallback for devices with limited file picker support.
- Added optional provider-level HTTP User-Agent and custom header overrides for Xtream and M3U providers.

### Changed
- Entire Xtream sync methodolgy was changed.

### Fixed

- Fixed long category names in Live TV and VOD classic view so focused rows marquee to reveal the full label, with RTL-aware direction for pure RTL names.
- Fixed movie and series fullscreen overlays taking too much screen space; VOD controls are now slimmer and quick actions stay on a single horizontal row instead of wrapping into a large second row.
- Fixed Live TV preview surface mode now matching fullscreen playback.
- Fixed fullscreen live playback now falling back from broken `TextureView` sessions to `SurfaceView`.
- Fixed player A/V sync state wiring in the fullscreen player UI.
- Fixed generic provider requests sometimes being sent without a User-Agent or consistent request identity. Xtream API, M3U playlist, and provider EPG requests now use a shared app-level User-Agent fallback with provider-scoped request profiles and sanitized request-header diagnostics; Stalker keeps its dedicated MAG-style identity path.
- Fixed favorites, recent live, and continue-watching provider scoping in all-providers mode.
- Fixed favorites persistence: partition-safe reorder, atomic move/merge, duplicate-safe global favorites, correct group counts.
- Fixed favorites screen empty-state so recent activity still appears when no favorites are saved.
- Fixed provider onboarding completing with a warning instead of failing when saved providers have a failed initial sync.
- Fixed Xtream and M3U onboarding validation: rejects embedded credentials, safe playlist-to-Xtream conversion, shared password validation.
- Fixed Xtream Live TV categories showing zero items when providers only send category membership in `category_ids`.
- Hardened playback session lifecycle for main, preview, and multiview engines; fixed stream renewal/catch-up/rewind losing headers, stale quality selections, and needless full re-prepares on metadata-only route updates.
- Fixed live playback decoder startup crashes and Auto-mode stutter by preferring hardware first with one software fallback.
- Fixed Fire OS / Android 9 playback-start crashes caused by unsupported SQLite UPSERT syntax in playback compatibility history persistence.
- Fixed default `AUTO` playback startup to use a safer stock Media3 path unless users explicitly enable AV sync or select a non-default decoder mode.
- Fixed automatic playback recovery to stay bounded and progressive instead of looping through aggressive startup-time workarounds.
- Fixed compatibility history so it is advisory only, non-fatal, and ignored during clean first startup.
- Added release-safe crash reports for fatal playback failures so users can view, share, and delete the latest report from Settings.
- Fixed several DVR lifecycle edge cases around recording promotion, foreground-service startup, handoff, and recovery.
- Fixed recording schedule backup/restore for padding, recurring rules, and partial import failures.
- Fixed reminder and recording scheduling: exact-alarm enforcement, stale suppression, alarm identity/cleanup, OS alarm cancel on provider delete.
- Fixed Android 13+ reminder and recording alert delivery by adding notification permission handling.
- Fixed backup import applying preferences before Room restore completed.
- Fixed movie and series filtered browse views returning drifted totals or broken paging.
- Fixed persistence guardrails: single active provider, cross-provider favorite group assignments rejected.
- Fixed Android TV app-shell re-entry for launcher and external navigation; rejected unsupported route payloads.
- Fixed Watch Next, launcher recommendations, and Live Channels staying aligned during provider switches and deletes.
- Fixed TV continue-watching and guide resilience: episode resume context preserved, Live Channels holds last-known-good rows during EPG gaps.
- Fixed search oversampling to 500 candidates before reranking so alphabetical SQL order no longer drops better matches.
- Fixed partial search failures showing as full empty state; sections now fail independently with a distinct "Search unavailable" notice.
- Fixed dashboard combined-profile VOD/health sourcing from a non-member provider.
- Fixed continue-watching in combined-profile mode now spanning all member providers.
- Fixed continue-watching and recommendations degrading silently to empty on transient IO failures; explicit degraded state shown instead.
- Fixed TV launcher recommendation channels being deleted on transient failures; channels preserved until a successful refresh confirms empty.
- Fixed TV launcher recommendations in combined-profile mode sourcing from a validated member, not the globally active provider.
- Fixed switching to a combined live profile not triggering a launcher recommendation refresh.
- Fixed provider delete requiring no confirmation; now requires explicit confirmation, is blocked while in-flight, and reports success/failure.
- Fixed active-provider switch writing preferences before the repository call succeeded.
- Fixed combined M3U profiles allowing activation with no enabled members and removal/disabling of the last enabled member while active.
- Fixed settings forms (combined M3U, EPG source add) dismissing before async operations complete; forms stay open with input intact on failure.
- Fixed backup import dialog allowing double-confirm in-flight and confirmation with all sections disabled; guard is now an atomic state transition.
- Fixed EPG source refresh only updating providers visible in the current settings session.
- Fixed EPG assignment observer jobs accumulating for deleted providers; cleaned up immediately on provider removal.
- Fixed recording storage settings (folder, pattern, retention, concurrency) racing on concurrent updates; writes serialized behind a mutex.
- Fixed privacy toggle rows firing twice from outer surface and inner Switch; Switch is now a passive indicator.
- Fixed internet speed test card allowing concurrent test runs.

---

## [1.0.9] - 2026-04-27

### Added

#### Player
- A/V sync offset controls — global and per-channel overrides; accessible from the channel info overlay (live) and player controls overlay (VOD).
- Compatibility Mode — improved decoder/surface fallback for stalled video playback.
- Video Surface selection — choose Auto, SurfaceView, or TextureView in Playback settings for device-specific rendering issues.
- Time format preference (System default, 12-hour, 24-hour) in Settings.
- Sleep timers — Stop Playback After and Allow Standby After Idle, with presets, countdowns, and warning overlays; defaults saved in Playback settings.
- Auto-Play Next Episode for series — 10-second **Up Next** countdown with Play Now and Cancel; toggle in Playback settings (on by default).

#### VOD
- Infinite scroll preference for Movies and Series — auto-load more rows and posters while browsing, or keep a manual Load More button.

### Fixed

- Fixed excessive live TV buffering from 1.0.8 — minimum buffer threshold reduced to 8 seconds (was effectively 30 seconds).
- Fixed inconsistent AM/PM and 24-hour timestamps — selected time format now applied consistently across Guide, Player overlays, Home, History, Dashboard, and Settings.
- Fixed EPG guide cutting off at 60 channels per category — additional channels now load automatically on scroll.
- Fixed a crash when opening Settings → EPG Sources on some devices by making the EPG source and provider list item keys unique.
- Fixed background EPG sync from stalling Live TV category loading after provider add.
- Fixed Stalker live sync loading large `get_all_channels` catalogs in a streaming, batched path to avoid out-of-memory crashes.
- Fixed Stalker live sync when portal category requests fail — the app now stages bulk live channels first and recovers fallback categories instead of leaving Live TV empty.
- Fixed Stalker native EPG fallback on portals that ignore per-channel `ch_id` requests and keep returning the full bulk guide — sync now detects the broken response shape and stops repeating the large download loop.
- Fixed modern VOD/series shelves to load on demand in smaller visible batches, with paged Stalker category loading and throttled Xtream category previews.
- Fixed Stalker series details using local numeric IDs instead of provider-native series IDs, which broke series info loading on portals that use composite IDs.
- Fixed Stalker series titles being overwritten by season-shell or numeric fallback names when detail payloads omitted the real title.
- Fixed shell-only Stalker series seasons to follow up with derived `season_id` requests and use explicit episode commands when the portal provides them.
- Fixed shell-based Stalker episode playback on stricter portals by passing the episode number into `create_link` instead of always using `series=0`.

---
## [1.0.8] - 2026-04-22

### Added

- Added resume action on movie and series detail screens — shows formatted position and episode context (e.g. "Resume · S2 E3 · 23:45").

### Fixed

- Fixed Pro-mode Live TV preview to fullscreen handoff so live playback can continue more smoothly without media-session crashes.
- Fixed manual EPG add flow crashing instead of showing a proper error.
- Fixed M3U/M3U8 playlists using `#EXTGRP` loading all Live TV channels into one group.
- Fixed Stalker live sync over-requesting channels on provider add.
- Fixed Stalker EPG sync making redundant requests for duplicate or placeholder guide keys.
- Fixed Stalker background EPG sync skipping the bulk portal request and going straight to per-channel fetches.
- Fixed new Stalker providers defaulting to upfront EPG sync instead of background sync.
- Fixed Stalker playback on portals requiring MAG-style headers or fresh direct-URL resolution.
- Fixed Stalker probe failures and HTTP `456` errors being reported too generically.
- Fixed Xtream fast sync leaving movie and series categories temporarily empty.
- Fixed VOD browse pagination skipping items or leaving groups incomplete.
- Fixed VOD resume position, episode progress, and continue-watching state not updating reliably.
- Fixed silent audio when a stream's codec (e.g. EAC3, AC3) is unsupported — player now surfaces a clear error.
- Fixed Xtream Live TV taking a very long time to load on first sync with large providers (50k+ channels).

---

## [1.0.7] - 2026-04-20

### Added

- Added Stalker Portal provider support.

### Fixed

- Fixed startup crashes on some Android 9 devices when secure preference storage fails to initialize.
- Fixed Picture-in-Picture setup on devices that report invalid or unsupported video aspect ratios.
- Fixed launch crashes for some upgrades from 1.0.4 or earlier caused by orphaned provider content left behind by older deletes.
- Fixed first-frame video freezes on some devices in fullscreen, live preview, and multiview playback.
- Fixed some playback failures not retrying after video had already started.

---

## [1.0.6] - 2026-04-19

### Fixed

- Fixed crash on upgrade from 1.0.4 to 1.0.5. The database migration FK integrity check (`PRAGMA foreign_key_check`) was running against the entire database instead of only the tables each migration modified. Users with any pre-existing orphaned rows (deleted provider history, stale EPG mappings, etc.) would hit an `IllegalStateException` and the app would crash on launch. Fresh installs were unaffected. The check is now scoped to the specific tables each migration writes to.

---

## [1.0.5] - 2026-04-16

### Added

#### Live Playback & DVR
- Added live rewind (timeshift) for live channels — up to 30 minutes buffer.
- Added timeline scrubber with live-edge indicator and seek controls.
- Added recording, catch-up, and restart controls directly in the player overlay.
- Added DASH stream support to the rewind engine.

#### Performance & Browsing
- Added incremental channel loading for large providers.
- Added incremental search results with automatic loading on scroll.
- Added automatic paging when reaching the end of the channel list.
- Added HTTP conditional requests (`ETag` / `If-Modified-Since`) to EPG refresh — unchanged feeds return `304 Not Modified` and skip download and parse entirely.
- Added EPG channel icon fallback — channels without a provider logo now use the icon from their matched EPG source.

#### System & Settings
- Added timeshift storage manager with automatic cleanup.
- Added auto-return on failed channels toggle.
- Added automatic update download option.
- Added options to show/hide “All Channels” and “Recent Channels”.
- Added "Hidden" option to Live TV Channel Numbering — hides channel numbers everywhere in the app (channel lists, player overlay, EPG, zap banner).
- Added live channel grouping settings with grouped/raw modes, grouped label style, and variant preference options.
- Added live channel variant selection in the player overlay, separate from adaptive stream quality selection.
#### Recording
- Schedule recordings directly from the EPG guide — Record, Record Daily, and Record Weekly buttons on any future program.
- Configurable pre/post recording padding (start early / end late) — applied automatically to all scheduled recordings.
- WiFi-only recording restriction — optionally prevent recordings from starting on mobile data.
- HLS recording quality cap — respects the per-network video quality preference instead of always picking the highest bandwidth variant.
- Recording conflict resolution dialog — shows which recordings overlap and offers to replace them instead of just showing an error.
- Recording status indicators on channel cards — REC and Scheduled badges on Dashboard and Search screens.
- Skip single occurrence of a recurring recording without cancelling the series.
- Search and filter in the recordings browser by title, channel, or status.
- Stalled-capture watchdog — recordings that stop receiving data for 60 seconds are automatically aborted.
- Automatic retry with exponential backoff on transient network failures during capture.
- Low disk space pre-flight check — scheduled recordings fail early with a clear message instead of writing partial files.
- Push notification on recording failure with channel name and reason.
- Completed recordings open in the player with resume position tracking.
#### VOD
- "Filter & Sort" button now shows active selections as a subtitle (e.g. "Favorites · Rating") and highlights with brand colour when non-default settings are applied — applies to both Movies and Series, modern and classic views.

#### Search
- Long-pressing a channel, movie, or series in Search now opens a context menu with Add/Remove Favorites, Hide, and Parental Lock/Unlock actions — consistent with the same actions available in other screens.

#### Parental Controls
- Added **PRIVATE** protection level — adult categories appear in the sidebar with a PIN lock, but are excluded from Search, EPG Guide, All Channels, and Recent so individual channel names (e.g. explicit titles) are never shown in mixed lists.
- PRIVATE is now the default protection level for new installs.
- Existing users with the old HIDDEN level are automatically migrated to the new HIDDEN (level 3); users previously on LOCKED remain on LOCKED.
- Protection level selection dialog upgraded to a title + description card layout matching other mode-selection dialogs.
- LOCKED level now correctly shows adult content in all views (EPG, Search, All Channels, Recent) — it previously blocked adult content from the EPG guide despite that not being the intended behaviour.

#### Database & Sync
- Search now indexes title, cast, director, and genre with BM25 relevance ranking — results are ordered by match quality.
- Program reminders — tap any guide entry to be notified before a show starts without scheduling a full recording.
- Watch progress and favorites are unified across providers for the same TMDB title — resume a movie on any provider from where you left off.
- Provider catalogs now enforce per-provider row limits to prevent malformed feeds from consuming device storage.
- EPG channel match quality is tracked per channel; channels with weak or missing EPG assignments surface in provider settings.
- Database diagnostics in Settings showing storage usage, per-table row counts, fragmentation level, and maintenance history.
- Background catalog and EPG sync jobs now survive process death and retry automatically on network recovery.
- Search history is now per content-type, timestamped, and stored in the database.
---

### Improved
- Faster loading and lower memory usage for large channel lists.
- More stable playback when switching channels.
- Live channel grouping now keeps raw provider rows intact and builds logical channels with explicit variants at read time.
- Live variant quality parsing now recognizes more tags, including `2K`, `576p`, `540p`, `fullhd`, `ultra hd`, and `uhd`.
- Live variant preference modes now support tag-first ranking and an observed-only mode based on actual playback telemetry.
- Channel grouping sub-options in Settings are visually nested under the main grouping control for clarity.
- Numeric channel entry now accepts up to 6 digits before resetting, which supports larger provider lineups.
- Better handling of live stream buffering and recovery.
- Improved recording settings layout with cleaner action grouping and a dedicated recordings browser dialog.
- Improved update UI feedback during downloads.
- EPG source delete now requires confirmation to prevent accidental removal.
- Refreshing an EPG source shows a per-source loading indicator instead of a global spinner, so multiple sources can refresh independently.
- Settings screen content scrolls up correctly when the keyboard opens, keeping text fields visible while typing.
- EPG feeds with non-UTF-8 encodings (ISO-8859-1/2, Windows-1252, etc.) now parse correctly — channel names and programme titles no longer appear garbled.
- EPG download read timeout increased from 30 s to 120 s for large or slow feeds.
- Catalog sync for large providers is significantly faster — field changes are diffed in Kotlin and applied in a single batched update instead of per-column correlated subqueries.
- EPG program data is now retained for the full catch-up window of each channel (up to 7 days) instead of a fixed 24-hour cutoff.
- EPG staging writes for large feeds are committed in a single transaction, cutting write time for 50 000-program feeds by roughly 10×.
- Series sync now skips unchanged series using server-provided last-modified timestamps, reducing API traffic on repeat refreshes.
- EPG and Xtream API responses are cached using server Cache-Control and ETag headers, eliminating redundant downloads on unchanged feeds.
- Channel and VOD browse lists now use keyset pagination — no items are skipped or duplicated during concurrent syncs and deep pages load faster.
- Movie and series watch-count sort no longer runs a subquery per row — watch count is stored on the content record.
- Playback progress is batched and flushed on a 30-second interval instead of writing to the database on every player tick.
- Partial sync no longer resets the provider refresh timer — only a complete successful sync marks a provider as up to date.

---

### Fixed

#### Playback
- Fixed incorrect channel info after auto-revert.
- Fixed repeated auto-revert causing channel switching loops.
- Fixed last-channel behavior after fallback.
- Fixed RTSP stream playback handling.
- Fixed MPEG-TS playback issues (black screen / corrupt frames).
- Fixed live buffer seeking returning incorrectly.
- Fixed player crashes on some devices.

#### Streaming & Stability
- Fixed stream detection for Xtream channels.
- Fixed DRM handling causing repeated retries.
- Fixed expired stream URLs during playback.
- Fixed heavy live-channel grouping work running too close to UI input paths by moving repository presentation transforms off the main thread.
- Fixed Xtream live recordings failing when provider direct-source URLs expired mid-recording.
- Fixed behind-live-window recovery issues.
- Fixed playback restarting due to EPG updates.

#### UI & Behavior
- Fixed update status stuck on “Downloading”.
- Fixed numeric channel input issues (0 handling).
- Fixed Picture-in-Picture activating incorrectly.
- Fixed missing channel handling after playlist refresh.
- Fixed active recording failures disappearing silently from the player without a notice.
- Fixed garbled average-speed placeholder text in recording details.
- Fixed favorites and custom groups being shared across unrelated providers. Combined M3U sources now merge member-provider favorites and groups in Home and Guide while saving changes back to the original provider.
- Fixed EPG category fallback logic.

#### EPG & Guide
- Fixed `.gz` EPG feeds being double-decompressed and failing to parse.
- Fixed blank URL accepted past the scheme validator when adding an EPG source.
- Fixed EPG list always appearing empty after a fresh install (list was never populated into the UI state).
- Fixed EPG sync rejecting plain HTTP URLs — M3U playlist header EPG (`x-tvg-url`), manual EPG sources, and M3U provider EPG fields now accept HTTP and HTTPS, matching the same policy already applied to Xtream providers.
- Fixed EPG search not escaping `%` and `_` wildcards, returning too many results on certain queries.
- Fixed "now & next" picking the wrong next program when programs had gaps.
- Fixed EPG channel-matching trimming whitespace inconsistently between ID index build and lookup.
- Fixed EPG source refresh not recording errors on failure, leaving stale "refreshing" status.
- Fixed EPG source refresh replacing live data non-atomically — writes now go to a staging area and swap in a single transaction.
- Fixed EPG override-candidates query loading all channels into memory instead of filtering in SQL.
- Fixed `MAX_EPG_SIZE_BYTES` duplicated across two repositories — now defined once in shared config.
- Fixed EPG source refresh not being rate-limited, allowing rapid repeated fetches.
- Fixed `jumpToDay` and `jumpToPrimeTime` using UTC epoch modulo instead of local-timezone arithmetic.
- Fixed guide timeline and program times using hardcoded 24-hour format instead of respecting the device locale.
- Fixed program progress bar gated on `isNowPlaying` flag instead of computing from timestamps.
- Fixed `EpgUiState` using `System.currentTimeMillis()` in default field values, causing inconsistent anchor times.
- Fixed guide search query not debounced, firing a database query on every keystroke.
- Fixed `nowTicker` flow restarting a new timer per collector instead of sharing a single upstream.

#### VOD
- Fixed "New to Old" sort not working for Movies. The `added` timestamp is now correctly used across the full pipeline, matching how series sorting works.

#### Provider Sync
- Fixed sync failing with "Login succeeded, but the initial sync failed" for live-only providers with no VOD or series content.
- Fixed providers with fast sync enabled showing **Partial** status incorrectly — providers now show **Active** when fast sync completes as intended.
- Fixed VOD-only providers (no live TV) failing on first sync when the server returns an empty live-streams response.

#### Database & Cache
- Fixed watch status not updating correctly after history was cleared — unwatched state is now read from the authoritative history table.
- Fixed stale data left behind when a provider was deleted while a sync was in progress.
- Fixed a background EPG job leaking a phantom reference when the job completed before it was registered.
- Fixed "now playing" showing an ended program on long-lived guide screens — current time is refreshed on each display tick.
- Fixed a forward clock jump suppressing cache refreshes beyond the corrected window.
- Fixed FTS search queries with unbalanced quotes or SQLite reserved operators causing crashes — malformed input is now sanitized before reaching the database.
- Fixed EPG provider mutex entries not being removed on provider deletion, leaking memory over long sessions.
- Fixed VACUUM maintenance running concurrently with an active sync, causing spurious sync failures.
- Fixed VACUUM pre-flight silently truncating the WAL file — replaced with a non-destructive passive checkpoint.
- Fixed favorites reordering issuing one database write per item — reordering now uses a single bulk update.
- Fixed category protection not being cleared when category IDs were remapped during a provider catalog restructure.
- Fixed sync session ID collisions after a clock correction — sessions now use random identifiers.
- Fixed database migrations that rebuild tables not verifying foreign key integrity before completing.
---

### Notes
- Live rewind works without provider catch-up support.
- Large playlists now load progressively instead of all at once.

## [1.0.4] - 2026-04-11

### Improved

#### Playback & Streaming
- Improved VOD playback compatibility with provider-resolved streams.
- Improved handling of expired Xtream stream URLs with automatic retry.
- Improved live-stream retry behavior and recovery.

#### TV Guide & Browsing
- Favorites and custom groups now appear in the TV Guide.
- Guide can now start on a selected default category.
- Improved category fallback when channels are missing.
- Improved browsing experience for Movies and Series categories.

#### Settings & UX
- Split Settings into separate Playback and Browsing sections.
- Improved provider sync with faster quick-sync and clearer progress feedback.
- Added Base64 compatibility toggle for Xtream providers.
- Improved About screen with build verification.

---

### Fixed

#### Playback
- Fixed playback failures for expired or invalid stream URLs.
- Fixed RTSP/RTMP casting failing silently.
- Fixed player startup crashes in some cases.
- Fixed audio-only streams not starting correctly.
- Fixed seek-preview thumbnails not clearing properly.

#### EPG & Guide
- Fixed EPG refresh stability and fallback behavior.
- Fixed EPG updates causing unnecessary UI refreshes.
- Fixed stale EPG data overwriting active channels.

#### DVR & Scheduling
- Fixed recurring recording conflicts and scheduling issues.
- Fixed DST-related recording time drift.
- Fixed invalid recordings being scheduled from outdated guide data.

#### Providers & Data
- Fixed Xtream playlist detection and import handling.
- Fixed M3U catch-up and replay support.
- Fixed provider sync inefficiencies and repeated loading.
- Fixed provider deletion cleanup and background sync issues.

#### Updates & Security
- Fixed update downloads getting stuck.
- Enforced HTTPS for update downloads.
- Improved APK integrity verification before install.
- Fixed URL validation edge cases.

#### UI & Behavior
- Fixed navigation focus issues in TV UI.
- Fixed numeric channel input handling.
- Fixed empty-state handling for offline libraries.
- Fixed long-press dialog accidental actions.

#### Performance & Stability
- Reduced memory usage during large operations (EPG, backups, search).
- Improved database maintenance behavior to avoid blocking operations.
- Reduced unnecessary UI recompositions and background work.

## [1.0.3] - 2026-04-09

### Added

#### DVR & Recording
- Added full DVR support with scheduled and background recording.
- Added conflict detection, persistence, and recovery handling.
- Added in-player recording controls and live recording indicator.

#### Providers
- Added combined M3U live sources with merged-provider profiles.
- Added provider management and active source selection in Settings.
- Added optional in-app provider/source browser for Live TV.

#### Localization
- Added broader locale support with improved typography handling.

---

### Improved
- Improved recording and provider settings UI for better TV navigation.
- Improved playback of recordings (now treated as local media).
- Improved storage handling with safe default folders and optional custom locations.

---

### Fixed
- Fixed recording failures/crashes on newer Android versions.
- Fixed D-pad navigation and click issues in recording settings.
- Fixed focus and styling issues in combined-provider dialogs.
- Fixed incorrect or broken translations across some locales.

## [1.0.2] - 2026-04-08

### Added

#### Updates & Settings
- Added in-app update support with download and install.
- Added playback troubleshooting controls (Media Session, decoder preference, timeouts).

#### Providers & M3U
- Added bulk category controls (Hide All / Unhide All).
- Added per-provider M3U VOD classification with refresh support.

---

### Improved
- Improved M3U EPG detection with broader header support and better parsing.
- Improved XMLTV and M3U ingestion to handle malformed feeds more reliably.
- Improved provider setup flows with clearer separation between M3U and Xtream options.
- Improved playback timeout settings with simpler controls.
- Improved player initialization and decoder fallback behavior.

---

### Fixed
- Fixed M3U imports missing EPG URLs due to BOM issues.
- Fixed provider sync to skip hidden categories and reduce overhead.
- Fixed category visibility controls not preserving existing hidden states.
- Fixed M3U sync inconsistencies across refreshes.
- Fixed XMLTV parsing errors on some real-world feeds.

## [1.0.1] - 2026-04-08

### Added

#### EPG Management
- Added manual EPG matching directly from the guide.
- Added EPG source priority controls in Settings.

---

### Improved
- Improved EPG resolution across playback, guide, and Home.
- Improved EPG refresh and assignment to update immediately after changes.
- Improved XMLTV support including gzip-compressed feeds.

---

### Fixed
- Fixed M3U imports not consistently carrying EPG sources.
- Fixed manual EPG overrides not persisting correctly.
- Fixed guide and playback ignoring resolved EPG mappings in some cases.
