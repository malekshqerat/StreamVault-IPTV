# beOUT port onto upstream StreamVault (Dec 2026)

Goal: every beOUT change from the old fork (master @ 0cc0174e, v1.10.1) re-applied on top of upstream Davidona/StreamVault-IPTV @ 3f979891 (2 Dec 2026), branch `beout2`.
The old branch stays in `master` until the port reaches parity; only then `beout2` replaces it (versionCode must stay above 27 and the signing key must stay the same so users update in place).

## Phases
1. Identity: applicationId com.beouts.tv, name, icons, banner, launcher colours, release workflow, update checker, links (keep StreamVault credit + 2 links in About).
2. Design system: Royal palette, BeoutShapes, Cairo/Inter fonts, BeoutTheme (themes), focus ring, cards with captions.
3. Shell: collapsible side rail, search button, ambient backdrop, screensaver, notice/force-update hosts, BeoutConfig (panel control), splash wordmark.
4. Screens: beOUT Home (hero, rows, platforms, top 10), details pages, sports, movies/series rows (clean names), live TV list.
5. Player: glance/seek acceleration, skip intro, new VOD bar, beOUT panel, episode strip, up-next/resume cards, edge panels, channel list now-playing, zap banner.
6. Features: audio swap (sound from another channel), new-episode marks, my list on series, TMDB client + proxy.
7. Upstream extras worth adding from forks: phone remote + unified live banner (karsfan), low-latency live / DNS fallback (felipefedel161), perf (edwinjom, m-kudahl).

## Status
- Phase 1 done (a9e0136e, CI green, signed release APK builds with the beOUT key).
- Phase 2a done (CI green): theme `BEOUT_ROYAL` ("beout_royal") added to upstream's AppTheme/AppPalette and made the default and the fallback for unknown values; contrast-checked in all palette tests (selectedContainer #7552D2 with white label, controlContainer #443C60). Cairo for Arabic, Inter for English (core/ui AppTypography). App unit tests run with a 2 GB heap (Robolectric OOM).
- Phase 2b: kept upstream's card and shape system (already rounded, title + year on posters); beOUT colours via `app/ui/design/BeoutColors.kt` read the active palette.
- Phase 3 done: `AppScreenScaffold` (app) draws the beOUT shell for TV screens with the top bar: beOUT side rail, live backdrop, search button, panel notice / forced update, screensaver (`BeoutScreenShell`). `CoreAppScreenScaffold` got `drawBackdrop`. beOUT routes open through `LocalBeoutNavigate` (provided in `AppNavHost`). Splash: `BeoutSplash` in feature/system WelcomeScreen.
- Phase 4a done: beOUT home (`BeoutHomeShelf`) fills the dashboard slot upstream used for Stremio; My list, Sports, TMDB title/person and platform pages registered in `navigation/BeoutRoutesRegistration.kt`. TMDB, BeoutConfig (panel) started in `StreamVaultApp`.
- Phase 6a done: sound from another channel in feature/playback (`player/beout/BeoutAudioSwap*.kt`), entry in the live Audio list; `PlayerEngine.setVideoDisabled`.
- Phase 6b: "New" marks (`core/ui/beout/NewEpisodes.kt`, badge on catalog SeriesCard, marked seen in SeriesDetailViewModel); Jellyfin hidden from new provider setup.
- Phase 5/6c: accelerating seek on films and episodes (`SeekTargetTracker(accelerate = true)`, 10 s / 30 s / 60 s); "Skip intro" (+85 s, 0:10-5:00) on episodes without an intro chapter (`player/beout/BeoutSkipIntro.kt`); TMDB key and Top 10 country in Settings > Movies (`BeoutTmdbSettings.kt`, prefs "beout_tmdb", followed by app `TmdbSettings`); Trakt category hidden.
- Phase 7: phone remote (`app/beout/BeoutPhoneRemote.kt`, screen `BeoutRemoteScreen`, rail button "remote"): local HTTP page with a random secret, keys and typing go into beOUT's window. Already in upstream, so not re-added: health-aware DNS (`PlayerDnsPolicy`), live target offsets, baseline profiles, QR provider pairing, hide/order channels.
- Not ported (upstream has its own version): seek glance card, beOUT player panel (long OK), VOD bar restyle, in-player season strip.
- Next: review on device, then fork extras (phase 7), then release by merging beout2 into master.

## beOUT changelog (what must exist after the port)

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

## Files added by beOUT (old tree paths)
- app/src/main/java/com/streamvault/app/beout/BeoutConfig.kt
- app/src/main/java/com/streamvault/app/beout/NewEpisodes.kt
- app/src/main/java/com/streamvault/app/tmdb/PlatformCatalog.kt
- app/src/main/java/com/streamvault/app/tmdb/TitleText.kt
- app/src/main/java/com/streamvault/app/tmdb/TmdbClient.kt
- app/src/main/java/com/streamvault/app/tmdb/TmdbRegion.kt
- app/src/main/java/com/streamvault/app/tmdb/TmdbSettings.kt
- app/src/main/java/com/streamvault/app/ui/components/shell/BeoutChrome.kt
- app/src/main/java/com/streamvault/app/ui/design/BeoutShapes.kt
- app/src/main/java/com/streamvault/app/ui/design/BeoutTheme.kt
- app/src/main/java/com/streamvault/app/ui/screens/beout/BeoutDetailUi.kt
- app/src/main/java/com/streamvault/app/ui/screens/beout/BeoutHomeUi.kt
- app/src/main/java/com/streamvault/app/ui/screens/beout/BeoutHomeViewModel.kt
- app/src/main/java/com/streamvault/app/ui/screens/beout/BeoutScreens.kt
- app/src/main/java/com/streamvault/app/ui/screens/beout/BeoutScreensViewModel.kt
- app/src/main/java/com/streamvault/app/ui/screens/beout/BeoutScreensaverViewModel.kt
- app/src/main/java/com/streamvault/app/ui/screens/beout/BeoutSports.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/AudioSwapOffsets.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/PlayerAudioSwap.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/PlayerChannelListNowPlaying.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/SeekAccelerationLogic.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/SkipIntroLogic.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/overlay/PlayerAudioSwapOverlay.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/overlay/PlayerBeoutPanel.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/overlay/PlayerGlance.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/overlay/PlayerZapBanner.kt
- app/src/main/java/com/streamvault/app/ui/screens/settings/SettingsAppearanceSection.kt
- app/src/main/java/com/streamvault/app/ui/screens/settings/SettingsTmdbSection.kt
- app/src/main/res/drawable-nodpi/beout_mark.png
- app/src/main/res/drawable-nodpi/beout_wordmark.png
- app/src/main/res/drawable-nodpi/platform_apple.png
- app/src/main/res/drawable-nodpi/platform_bein.png
- app/src/main/res/drawable-nodpi/platform_crunchyroll.png
- app/src/main/res/drawable-nodpi/platform_disney.png
- app/src/main/res/drawable-nodpi/platform_hbo.png
- app/src/main/res/drawable-nodpi/platform_hulu.png
- app/src/main/res/drawable-nodpi/platform_netflix.png
- app/src/main/res/drawable-nodpi/platform_osn.png
- app/src/main/res/drawable-nodpi/platform_paramount.png
- app/src/main/res/drawable-nodpi/platform_peacock.png
- app/src/main/res/drawable-nodpi/platform_prime.png
- app/src/main/res/drawable-nodpi/platform_shahid.png
- app/src/main/res/drawable-nodpi/platform_starz.png
- app/src/main/res/drawable-nodpi/platform_stc.png
- app/src/main/res/drawable-nodpi/platform_tod.png
- app/src/main/res/drawable-nodpi/platform_watchit.png
- app/src/main/res/drawable-nodpi/platform_yango.png
- app/src/main/res/font/cairo_bold.ttf
- app/src/main/res/font/cairo_medium.ttf
- app/src/main/res/font/cairo_regular.ttf
- app/src/main/res/font/cairo_semibold.ttf
- app/src/main/res/font/plex_sans_arabic_bold.ttf
- app/src/main/res/font/plex_sans_arabic_medium.ttf
- app/src/main/res/font/plex_sans_arabic_regular.ttf
- app/src/main/res/font/plex_sans_arabic_semibold.ttf
- app/src/main/res/font/reem_kufi_bold.ttf
- app/src/main/res/font/reem_kufi_semibold.ttf
- app/src/test/java/com/streamvault/app/beout/NewEpisodesLogicTest.kt
- app/src/test/java/com/streamvault/app/tmdb/TitleTextTest.kt
- app/src/test/java/com/streamvault/app/ui/screens/player/AudioSwapSyncLogicTest.kt
- app/src/test/java/com/streamvault/app/ui/screens/player/SeekAccelerationLogicTest.kt
- app/src/test/java/com/streamvault/app/ui/screens/player/SkipIntroLogicTest.kt
- beout/app-config.json
- docs/BEOUT-APP-CONFIG.md
- third_party_licenses/Cairo-OFL.txt
- third_party_licenses/IBM-Plex-Sans-Arabic-OFL.txt
- third_party_licenses/Reem-Kufi-OFL.txt

## Files changed by beOUT (old tree paths)
- .github/workflows/release.yml
- README.md
- app/build.gradle.kts
- app/src/main/AndroidManifest.xml
- app/src/main/java/com/streamvault/app/MainActivity.kt
- app/src/main/java/com/streamvault/app/StreamVaultApp.kt
- app/src/main/java/com/streamvault/app/backup/BackupFileBridge.kt
- app/src/main/java/com/streamvault/app/diagnostics/CrashReportStore.kt
- app/src/main/java/com/streamvault/app/navigation/AppNavigation.kt
- app/src/main/java/com/streamvault/app/ui/components/Cards.kt
- app/src/main/java/com/streamvault/app/ui/components/CategoryRow.kt
- app/src/main/java/com/streamvault/app/ui/components/ContinueWatchingRow.kt
- app/src/main/java/com/streamvault/app/ui/components/SearchInput.kt
- app/src/main/java/com/streamvault/app/ui/components/SelectionChipRow.kt
- app/src/main/java/com/streamvault/app/ui/components/dialogs/PremiumDialog.kt
- app/src/main/java/com/streamvault/app/ui/components/shell/AppMediaCards.kt
- app/src/main/java/com/streamvault/app/ui/components/shell/AppShell.kt
- app/src/main/java/com/streamvault/app/ui/components/shell/VodChrome.kt
- app/src/main/java/com/streamvault/app/ui/design/AppColors.kt
- app/src/main/java/com/streamvault/app/ui/design/AppTypography.kt
- app/src/main/java/com/streamvault/app/ui/model/VodRatingFormatter.kt
- app/src/main/java/com/streamvault/app/ui/screens/dashboard/DashboardScreen.kt
- app/src/main/java/com/streamvault/app/ui/screens/epg/EpgGridComponents.kt
- app/src/main/java/com/streamvault/app/ui/screens/home/HomeScreen.kt
- app/src/main/java/com/streamvault/app/ui/screens/home/HomeSidebarComponents.kt
- app/src/main/java/com/streamvault/app/ui/screens/home/HomeViewModel.kt
- app/src/main/java/com/streamvault/app/ui/screens/movies/MovieDetailScreen.kt
- app/src/main/java/com/streamvault/app/ui/screens/movies/MoviesScreen.kt
- app/src/main/java/com/streamvault/app/ui/screens/multiview/EnhancedMultiViewControlHud.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/PlayerOverlayActions.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/PlayerPlaybackControlActions.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/PlayerPlaybackPreferenceActions.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/PlayerScreen.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/PlayerViewModel.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/PlayerViewModelActions.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/PlayerViewModelModels.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/PlayerZapActions.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/overlay/PlayerAuxiliaryOverlays.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/overlay/PlayerChannelInfoOverlay.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/overlay/PlayerControlsChrome.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/overlay/PlayerOverlayShared.kt
- app/src/main/java/com/streamvault/app/ui/screens/player/overlay/PlayerSystemOverlays.kt
- app/src/main/java/com/streamvault/app/ui/screens/provider/ProviderSetupScreen.kt
- app/src/main/java/com/streamvault/app/ui/screens/series/SeriesDetailScreen.kt
- app/src/main/java/com/streamvault/app/ui/screens/series/SeriesDetailViewModel.kt
- app/src/main/java/com/streamvault/app/ui/screens/series/SeriesScreen.kt
- app/src/main/java/com/streamvault/app/ui/screens/settings/SettingsBackupAboutSections.kt
- app/src/main/java/com/streamvault/app/ui/screens/settings/SettingsContentPane.kt
- app/src/main/java/com/streamvault/app/ui/screens/settings/SettingsNavigationRail.kt
- app/src/main/java/com/streamvault/app/ui/screens/settings/SettingsRecordingBrowserDisplay.kt
- app/src/main/java/com/streamvault/app/ui/screens/settings/SettingsRowComponents.kt
- app/src/main/java/com/streamvault/app/ui/screens/settings/SettingsSelectionDialogComponents.kt
- app/src/main/java/com/streamvault/app/ui/screens/settings/parental/ParentalControlGroupScreen.kt
- app/src/main/java/com/streamvault/app/ui/screens/welcome/WelcomeScreen.kt
- app/src/main/java/com/streamvault/app/ui/theme/Color.kt
- app/src/main/java/com/streamvault/app/update/AppUpdateInstaller.kt
- app/src/main/java/com/streamvault/app/update/GitHubReleaseChecker.kt
- app/src/main/res/drawable-hdpi/app_banner.png
- app/src/main/res/drawable-hdpi/ic_launcher_vault_art.png
- app/src/main/res/drawable-mdpi/app_banner.png
- app/src/main/res/drawable-mdpi/ic_launcher_vault_art.png
- app/src/main/res/drawable-xhdpi/app_banner.png
- app/src/main/res/drawable-xhdpi/ic_launcher_vault_art.png
- app/src/main/res/drawable-xxhdpi/app_banner.png
- app/src/main/res/drawable-xxhdpi/ic_launcher_vault_art.png
- app/src/main/res/drawable-xxxhdpi/app_banner.png
- app/src/main/res/drawable-xxxhdpi/ic_launcher_vault_art.png
- app/src/main/res/drawable/app_banner.png
- app/src/main/res/mipmap-anydpi-v26/ic_launcher_vault.xml
- app/src/main/res/mipmap-hdpi/ic_launcher_vault.png
- app/src/main/res/mipmap-mdpi/ic_launcher_vault.png
- app/src/main/res/mipmap-xhdpi/ic_launcher_vault.png
- app/src/main/res/mipmap-xxhdpi/ic_launcher_vault.png
- app/src/main/res/mipmap-xxxhdpi/ic_launcher_vault.png
- data/src/main/java/com/streamvault/data/manager/recording/RecordingForegroundService.kt
- data/src/main/java/com/streamvault/data/preferences/PreferencesRepository.kt
- docs/CHANGELOG.md
- gradle/libs.versions.toml
- player/src/main/java/com/streamvault/player/Media3PlayerEngine.kt
- player/src/main/java/com/streamvault/player/PlayerEngine.kt
