MOVE VISUALS - Minecraft 1.21.4 Fabric

BUDOWANIE (GitHub, nic nie trzeba instalować)
1. Utwórz nowe repozytorium na github.com.
2. Wgraj całą zawartość tego folderu, razem z folderem .github
   (najprościej przez GitHub Desktop).
3. Zakładka Actions -> build -> poczekaj na zielony znaczek.
4. Na dole strony pobierz "MoveVisuals" i rozpakuj.

BUDOWANIE NA PC (JDK 21 + Gradle 8.12)
   gradle build      -> plik w build/libs (ten bez "-sources")

INSTALACJA
Wrzuć move-visuals-1.0.0.jar oraz Fabric API (1.21.4) do folderu mods.

UŻYWANIE
Klawisz ` (nad Tab) otwiera menu. Zmienisz go w Opcje -> Sterowanie.
Kosmetyki widzisz w F5. Inni gracze ich nie widzą.

TEST
W menu kliknij "Test: postaw NPC", potem uderz go raz. Zniknie i zostawi hologram.
NPC widzisz tylko Ty, a uderzenie w niego nie jest wysyłane na serwer.
