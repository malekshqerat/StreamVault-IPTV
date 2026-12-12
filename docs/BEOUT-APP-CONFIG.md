# beOUT app settings file

The app reads its settings at every start, in this order (the first answer wins):

1. The beOUT website's function `app-config` (to be added with the admin panel):
   `https://c--16083894-581f-45d8-93ee-35979e76e216-prod.lovable.cloud/functions/v1/app-config`.
   It may answer with the settings object itself or with `{"config": {...}}`.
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
| `home.hidden` | Home rows to hide: `top_country`, `my_list`, `new_week`, `top_movies_today`, `top_series_today`, `because`, `top_rated_movies`, `top_rated_tv`, `now_playing`, genre rows. |
| `home.heroSlides` | Number of hero slides (1 to 12). |
| `contact.whatsapp`, `contact.website`, `contact.telegram` | Links shown in Settings > About (must start with `https://`). |
| `notice` | A message shown once over the app: `enabled`, `id` (change it to show a new message), `title`, `text`. |
| `update.minVersionCode` | Reserved for a forced update. |

## For the admin panel (later)

The panel can store the same object in `panel_settings` (key `app`) and a small function `app-config` can return
it with CORS open and the public key accepted, like `football-matches` does. Nothing else in the app has to change.
