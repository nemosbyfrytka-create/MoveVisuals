# MoveVisuals

Projekt źródłowy moda Fabric dla Minecraft 1.21.4.

## Wersja
Repozytorium i artefakt są oznaczone jako `1.0.0`. Numer ten jest nazwą wersji przyjętą przez autora projektu; nie służy do ustalania, który plik powstał później.

## Wymagania
- Java JDK 21
- Minecraft 1.21.4
- Fabric Loader i Fabric API zgodne z `build.gradle`

## Budowanie
Windows:
```powershell
.\gradlew.bat build
```

Linux/macOS:
```bash
./gradlew build
```

Gotowy plik JAR powinien znaleźć się w `build/libs/`.

## Uruchomienie klienta testowego
Windows:
```powershell
.\gradlew.bat runClient
```

Linux/macOS:
```bash
./gradlew runClient
```

## Struktura
- `src/main/java` — kod moda
- `src/main/resources` — zasoby, tekstury i konfiguracje
- `mappings` — mapowania używane przez projekt

## Stan projektu
Dołączona notatka informuje, że kod pochodzi z dekompilacji i nie był jeszcze kompilowany. Dlatego przed publikacją wydania należy uruchomić build i rozwiązać ewentualne błędy kompilacji.

## Licencja
Zachowaj dołączony `LICENSE.txt` oraz informacje o autorach oryginalnego projektu.
