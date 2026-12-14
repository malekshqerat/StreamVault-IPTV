# beOUT app settings file

The app reads its settings at every start, in this order (the first answer wins):

1. The beOUT website's admin panel, section "TV app" (Player group). It saves the public setting `tvApp`
   in `panel_settings`; the app reads it with the site's public key from
   `/rest/v1/panel_settings?key=eq.tvApp&select=value`.
2. The file `beout/app-config.json` in this repository (branch `master`). Editing it on GitHub changes the
   app on its next start, without a new release.
3. The last copy saved on the device.
4. The defaults built into the app.

Missing or unknown values keep the defaults. The file must contain `"version"`.

| Key | What it does |
| --- | --- |
| `nav.order` | Order of the side rail buttons: `search`, `home`, `live`, `movies`, `series`, `sports`, `mylist`, `guide`, `settings`. |
| `nav.<id>` | `false` hides that button. `settings` is always shown. |
| `tmdb.proxy` | The site's TMDB function (`panel-tmdb`). The app uses it when the user typed no TMDB key, so TMDB works with the key saved in the site's admin panel. |
| `tmdb.key` | Optional TMDB key sent to every app (the proxy is better: the key stays on the server). |
| `sports.url` | Matches source (the site's `football-matches` function, same as the web player). |
| `sports.channels` | Per competition code (`CL`, `PL`, `PD`, `SA`, `BL1`, `FL1`, `WC`, `EC`, …), channel names the app looks for in the subscription when the user presses Watch. Team names are tried after them. |
| `home.hidden` | Home rows to hide: `top_country`, `sports_today` (today's matches), `my_list`, `new_episodes`, `new_week`, `top_movies_today`, `top_series_today`, `because`, `top_rated_movies`, `top_rated_tv`, `now_playing`, genre rows. |
| `home.heroSlides` | Number of hero slides (1 to 12). |
| `contact.whatsapp`, `contact.website`, `contact.telegram` | Links shown in Settings > About (must start with `https://`). |
| `notice` | A message shown once over the app: `enabled`, `id` (change it to show a new message), `title`, `text`. |
| `features.sports`, `features.pickForMe`, `features.tmdb`, `features.platforms`, `features.screensaver` | Switch these features off for every app. |
| `features.screensaverMinutes` | Minutes without a key press before the screensaver (1 to 60). |
| `defaults.channelSize` | Channel row size on a new install: `small`, `medium` or `large`. |
| `defaults.language` | Language on a new install: `auto` (device), `en` or `ar`. |
| `platformLogos` | Platform id (`netflix`, `peacock`, …) to an https link of its logo, shown on the platform tiles and pages instead of the logo in the app. |
| `update.minVersionCode` | Apps older than this versionCode show only an "Update required" screen with a download button. 0 = off. |

## The panel

The panel section lives in the website repository: `src/components/admin/sections/TvApp.tsx` and the type
`src/lib/tvApp.ts`. It stores the whole object, so every value above is set there.
