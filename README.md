# Options Icon

A small Fabric mod for Minecraft 26.3 that tidies the title screen. The Options button moves into
the row of small icon buttons (next to Language and Accessibility) as a gear icon, and its place
next to Quit Game is taken by a **Restart Game** button, in the game's language. Handy after
changing mods, resource packs or settings that need a restart. The pause menu stays exactly as it
is.

*[Po polsku niżej.](#po-polsku)*

<p><img src="src/main/resources/assets/options-icon/icon.png" width="160" alt="Options Icon icon"></p>

![The title screen with the gear in the icon row and Restart Game next to Quit Game](screenshots/title.png)

Tested on a MacBook Air M5 with Minecraft 26.3, Fabric Loader 0.19.5, Fabric API and the Modrinth
App, December 2026; the screenshots are taken in the game (in Polish), with the
[Dark OreUI Recreation](https://modrinth.com/resourcepack/dark-oreui-recreation) and
[Monocraft Font](https://github.com/EnderNoch/Monocraft-Font) resource packs.

## Install

1. Have a Minecraft 26.3 profile with [Fabric Loader](https://fabricmc.net/use/) and
   [Fabric API](https://modrinth.com/mod/fabric-api) — in the Modrinth App or Prism Launcher,
   pick Fabric when creating the profile.
2. Download the `.jar` from [Releases](https://github.com/EnderNoch/Options-Icon/releases)
   and put it in the profile's `mods` folder.
3. Start the game. The gear icon and Restart Game are on the title screen right away.

## Settings

With [Mod Menu](https://modrinth.com/mod/modmenu) installed, open **Mods → Options Icon →
settings**. Three buttons, like Mod Menu's own button style settings:

- **Options Button** — *Icon* (the default): Options as an icon in the row and Restart Game in its
  place. *Classic*: the title screen stays as it is.
- **Icon Position** — where the gear goes in the row: *First*, *After Game Icons* (the default,
  right after Language and Accessibility, before icons added by other mods) or *Last*.
- **Restart Game Button** — *On* (the default) or *Off*: no Restart Game button, and Quit Game
  takes the whole width of its row.

![The settings screen with the three buttons](screenshots/settings.png)

![The title screen with Restart Game turned off: Quit Game takes the whole width](screenshots/title-no-restart.png)

The settings are saved in `config/options-icon.json`.

## Good to know

- **Only the title screen changes.** The pause menu keeps its normal Options button.
- **Restart Game keeps the launcher seeing the game as running**, with its log, play time and Stop
  button. The process the launcher started stays alive as a small waiting process (about 130 MB,
  off the Dock on macOS): once the game has closed the normal way, it starts the game again with
  the same Java settings, account, profile folder and mods, and passes its log through. Stop in the
  launcher closes the restarted game too.
- **Launchers:**

  | Launcher | Restart Game |
  | --- | --- |
  | Modrinth App | Tested: the app keeps showing Stop |
  | Official Minecraft Launcher | Should work (starts Fabric directly), not tested yet |
  | Prism Launcher | Should work (game libraries on the Java command line), not tested yet |
  | Lunar Client | Probably not: it starts the game its own way, and it is unclear whether it loads your own mods at all |

- **If the restarted game fails to start**, Minecraft itself turns off full screen and switches the
  graphics API to OpenGL on the next start, as it does after any failed start. Turn them back on in
  Video Settings.
- **It works with other mods' icons.** It runs after them (Mod Menu's icon among them) and centres
  the whole row again.
- **Client-side only.** Servers don't need it.

## Building

Gradle and Fabric Loom need JDK 25:

```
./gradlew build
```

The mod ends up in `build/libs/`. The gear sprite and the mod icon are drawn by
`tools/make_icons.py` (needs Pillow and the Minecraft client jar for the button texture).

## License

MIT, see [LICENSE](LICENSE).

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.

---

## Po polsku

Mały mod Fabric do Minecrafta 26.3, który porządkuje ekran główny. Przycisk Ustawienia przechodzi
do paska małych ikon (obok Języka i Dostępności) jako zębatka, a na jego miejscu obok Wyjdź z gry
pojawia się **Zrestartuj grę**, w języku gry. Przydaje się po zmianie modów, paczek zasobów albo
ustawień, które wymagają restartu. Menu pauzy zostaje bez zmian.

Instalacja: profil Minecraft 26.3 z [Fabric Loaderem](https://fabricmc.net/use/) i
[Fabric API](https://modrinth.com/mod/fabric-api), potem plik `.jar` z
[Releases](https://github.com/EnderNoch/Options-Icon/releases) do folderu `mods`. Ustawienia
z [Mod Menu](https://modrinth.com/mod/modmenu): **Mody → Options Icon → ustawienia** —
**Przycisk ustawień** (*Ikona*, domyślnie, albo *Klasyczny*, czyli ekran bez zmian) i **Miejsce
ikony** (*Na początku*, *Za ikonami gry*, domyślnie, albo *Na końcu*) i **Przycisk Zrestartuj grę**
(*Wł.* albo *Wył.*: wtedy nie ma restartu, a Wyjdź z gry zajmuje całą szerokość). Zapisują się w
`config/options-icon.json`.

- **Zmienia się tylko ekran główny** — menu pauzy ma dalej zwykły przycisk Ustawienia.
- **Po Zrestartuj grę launcher dalej widzi grę jako uruchomioną**, z logiem, czasem gry
  i przyciskiem Stop. Proces, który uruchomił launcher, zostaje jako mały czekający proces (ok.
  130 MB, na macOS bez ikony w Docku): po normalnym zamknięciu gry uruchamia ją od nowa z tymi
  samymi ustawieniami Javy, kontem, folderem profilu i modami i przekazuje jej log. Stop
  w launcherze zamyka też zrestartowaną grę.
- **Launchery:** Modrinth App sprawdzona (aplikacja dalej pokazuje Stop); oficjalny launcher
  i Prism Launcher powinny działać, jeszcze niesprawdzone; Lunar Client raczej nie (uruchamia grę
  po swojemu i nie wiadomo, czy w ogóle wczytuje własne mody).
- **Gdy zrestartowana gra się nie uruchomi**, Minecraft sam przy następnym starcie wyłącza pełny
  ekran i przełącza API graficzne na OpenGL, jak po każdym nieudanym starcie. Wystarczy włączyć je
  z powrotem w Ustawieniach grafiki.
- **Działa z ikonami innych modów** — uruchamia się po nich (także po ikonie Mod Menu) i centruje
  cały pasek od nowa.
- **Tylko po stronie klienta** — serwer go nie potrzebuje.

Licencja MIT. To nie jest oficjalny produkt Minecraft; nie jest zatwierdzony przez Mojang ani
Microsoft ani z nimi powiązany.
