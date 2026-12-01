# Boomerang Australia – omarbetad version

## Krav
- Java JDK 21 eller senare (testat med OpenJDK 21). Hämtas t.ex. från https://adoptium.net
  (Windows och macOS). Kontrollera med `java -version` och `javac -version`.
- Inga andra verktyg behövs. JUnit 4.13.2 och Hamcrest 1.3 ingår i mappen `lib/`.

## Bygga
| macOS/Linux | Windows |
|---|---|
| `./build.sh` | `build.bat` |

Programmet kompileras till `out/main`.

## Köra (samma syntax som originalet)
Starta servern först. Den väntar tills alla nätverksspelare har anslutit.

```
cd out/main
java BoomerangAustralia 2 0          # server: 2 nätverksspelare, 0 botar
java BoomerangAustralia 127.0.0.1    # klient: anslut till servern (en per spelare)
```

Totalt 2–4 spelare (nätverksspelare + botar). Till skillnad från originalet har
servern ingen egen lokal spelare: alla människor ansluter som klienter.
Exempel: `java BoomerangAustralia 1 1` startar en server för en människa och en
bot. Starta sedan en klient i ett annat terminalfönster.
Servern använder port 2048, precis som originalet.

Under spelet skriver man bokstaven för det kort man vill välja (t.ex. `K`). En
bokstav som inte finns på handen avvisas, och man får frågan igen. Om en klient
tappar anslutningen tar en bot över, och spelet slutförs.

## Grafiskt gränssnitt och webb-UI

Förutom Java-serialisering talar servern **v1 UI-protokollet**, samma protokoll
som C++-, Rust- och Python-implementationerna och som `code-gui` använder.
Starta servern som ovan och anslut sedan med `code-gui` till `127.0.0.1`:

```sh
python3 ../code-gui/desktop/gui.py 127.0.0.1
```

Servern känner automatiskt av om klienten är en Java-klient eller en
protokollv1-klient; gamla Java-klienter behöver ingen ändring. Protokollet
beskrivs i `../code-gui/protocol/PROTOCOL.md`.

## Köra enhetstesterna
| macOS/Linux | Windows |
|---|---|
| `./test.sh` | `test.bat` |

Skriptet bygger programmet och testerna och kör alla tester via
`boomerang.AllTests`. Utskriften slutar med `OK (n tests)` om alla tester
passerar, och annars med en lista över de tester som misslyckades.
Testerna tar några sekunder, eftersom `NetworkGameTest` spelar hela spel över
riktiga sockets på localhost (på en ledig port, inte 2048).

Testerna är namngivna efter kraven, t.ex. `requirement9_theFinalCardIsPassedToThePreviousPlayerAsTheCatchCard`.
Tester som börjar med `question1_` är buggarna från fråga 1 som nu är åtgärdade.

## Struktur
```
src/main/java/BoomerangAustralia.java   startklass (behåller originalets syntax)
src/main/java/boomerang/
  app/        argument och uppstart
  model/      kort, regioner, symboler, kortlek, spelarstatus, poängblad, resultat
  edition/    Edition-abstraktionen (krav 14), australia/ = Boomerang Australia
  scoring/    poängregler (Strategy, Template Method), bonusregler
  event/      typade spelhändelser (Observer)
  game/       spelflöde, passning (krav 13), vinnare
  player/     PlayerController och bot
  network/    server, klient, typade meddelanden
  ui/         ClientView och ConsoleView: utskrift och validerad inmatning för klienten
src/test/java/   enhetstester (JUnit 4)
```
