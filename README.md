# Options Icon

A small Fabric mod for Minecraft 26.3 that tidies the title screen. The Options button moves into
the row of small icon buttons (next to Language and Accessibility) as a gear icon, and its place
next to Quit Game is taken by a **Restart Game** button, in the game's language. Handy after
changing mods, resource packs or settings that need a restart. The pause menu stays exactly as it
is.

*[Po polsku niżej.](#user-content-po-polsku)*

<p><img src="src/main/resources/assets/options-icon/icon.png" width="160" alt="Options Icon icon"></p>

![The title screen with the gear in the row of icon buttons and Restart Game next to Quit Game](screenshots/title.png)

Tested on a MacBook Air M5 with Minecraft 26.3, Fabric Loader 0.19.5, Fabric API and the Modrinth
App, December 2026. The screenshots are from a clean profile: only Fabric API and this mod, no
resource packs.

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

![The Options Icon settings: button style, icon position and Restart Game](screenshots/settings.png)

![Restart Game turned off: Quit Game takes the whole width](screenshots/title-no-restart.png)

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

*[In English above.](#user-content-options-icon)*

Mały mod Fabric do Minecrafta 26.3, który porządkuje ekran główny. Przycisk Ustawienia przechodzi
do rzędu małych ikon (obok Języka i Ułatwień dostępu) jako zębatka, a jego miejsce obok Wyjdź z
gry zajmuje przycisk **Zrestartuj grę**, w języku gry. Przydaje się po zmianie modów, paczek
zasobów albo ustawień, które wymagają restartu. Menu pauzy zostaje dokładnie takie, jak było.

<p><img src="src/main/resources/assets/options-icon/icon.png" width="160" alt="Ikona Options Icon"></p>

![Ekran główny z zębatką w rzędzie ikon i Zrestartuj grę obok Wyjdź z gry](screenshots/title-pl.png)

Sprawdzony na MacBooku Air M5 z Minecraftem 26.3, Fabric Loaderem 0.19.5, Fabric API i Modrinth
App, grudzień 2026. Zrzuty są z czystego profilu: tylko Fabric API i ten mod, bez paczek zasobów.

### Instalacja

1. Przygotuj profil Minecraft 26.3 z [Fabric Loaderem](https://fabricmc.net/use/) i
   [Fabric API](https://modrinth.com/mod/fabric-api): w Modrinth App albo Prism Launcherze wybierz
   Fabric przy tworzeniu profilu.
2. Pobierz plik `.jar` z [Releases](https://github.com/EnderNoch/Options-Icon/releases) i wrzuć go
   do folderu `mods` profilu.
3. Uruchom grę. Zębatka i Zrestartuj grę są na ekranie głównym od razu.

### Ustawienia

Z zainstalowanym [Mod Menu](https://modrinth.com/mod/modmenu) otwórz **Mody → Options Icon →
ustawienia**. Trzy przyciski, jak w ustawieniach stylu przycisków samego Mod Menu:

- **Przycisk ustawień**: *Ikona* (domyślnie): Ustawienia jako ikona w rzędzie, a na ich miejscu
  Zrestartuj grę. *Klasyczny*: ekran główny zostaje taki, jak był.
- **Miejsce ikony**: gdzie zębatka staje w rzędzie: *Na początku*, *Za ikonami gry* (domyślnie,
  zaraz za Językiem i Ułatwieniami dostępu, przed ikonami dodanymi przez inne mody) albo *Na końcu*.
- **Przycisk Zrestartuj grę**: *Wł.* (domyślnie) albo *Wył.*: nie ma przycisku Zrestartuj grę, a
  Wyjdź z gry zajmuje całą szerokość swojego rzędu.

![Ustawienia Options Icon: styl przycisku, miejsce ikony i Zrestartuj grę](screenshots/settings-pl.png)

![Wyłączone Zrestartuj grę: Wyjdź z gry na całą szerokość](screenshots/title-no-restart-pl.png)

Ustawienia zapisują się w `config/options-icon.json`.

### Dobrze wiedzieć

- **Zmienia się tylko ekran główny.** Menu pauzy ma dalej zwykły przycisk Ustawienia.
- **Po Zrestartuj grę launcher dalej widzi grę jako uruchomioną**, z logiem, czasem gry i
  przyciskiem Stop. Proces, który uruchomił launcher, zostaje jako mały czekający proces (ok.
  130 MB, na macOS bez ikony w Docku): gdy gra zamknie się w zwykły sposób, uruchamia ją od nowa z
  tymi samymi ustawieniami Javy, kontem, folderem profilu i modami i przekazuje dalej jej log. Stop
  w launcherze zamyka też zrestartowaną grę.
- **Launchery:**

  | Launcher | Zrestartuj grę |
  | --- | --- |
  | Modrinth App | Sprawdzone: aplikacja dalej pokazuje Stop |
  | Oficjalny Minecraft Launcher | Powinno działać (uruchamia Fabric bezpośrednio), jeszcze niesprawdzone |
  | Prism Launcher | Powinno działać (biblioteki gry w poleceniu Javy), jeszcze niesprawdzone |
  | Lunar Client | Raczej nie: uruchamia grę po swojemu i nie wiadomo, czy w ogóle wczytuje własne mody |

- **Gdy zrestartowana gra się nie uruchomi**, Minecraft sam przy następnym starcie wyłącza pełny
  ekran i przełącza API graficzne na OpenGL, jak po każdym nieudanym starcie. Włącz je z powrotem w
  Ustawieniach grafiki.
- **Działa z ikonami innych modów.** Uruchamia się po nich (także po ikonie Mod Menu) i centruje
  cały rząd od nowa.
- **Tylko po stronie klienta.** Serwery go nie potrzebują.

### Budowanie

Gradle i Fabric Loom potrzebują JDK 25:

```
./gradlew build
```

Mod ląduje w `build/libs/`. Zębatkę i ikonę moda rysuje `tools/make_icons.py` (potrzebuje Pillow
i pliku jar klienta Minecrafta do tekstury przycisku).

### Licencja

MIT, zobacz [LICENSE](LICENSE).

To nie jest oficjalny produkt Minecraft. Nie jest zatwierdzony przez Mojang ani Microsoft ani z
nimi powiązany.
