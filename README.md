# Neon Karambits (Fabric 1.21.11)

Projekt startowy moda klienckiego Fabric dla Minecraft 1.21.11.

## Co zawiera ta wersja
- Menu wyboru stylu otwierane klawiszem **K**.
- Cztery warianty kolorystyczne: fioletowy, zielony, czerwony i żółty.
- GitHub Actions budujące plik JAR po pushu lub ręcznym uruchomieniu workflow.

## Wymagania
- Java 21
- GitHub (do automatycznego builda)
- Fabric Loader i Fabric API zgodne z Minecraft 1.21.11

## Budowanie lokalnie
W katalogu projektu uruchom:
```bash
gradle build
```
Gotowy plik znajdziesz w `build/libs/`.

## Budowanie na GitHubie
1. Utwórz puste repozytorium.
2. Wgraj zawartość tego folderu do repozytorium.
3. Otwórz zakładkę **Actions**.
4. Uruchom workflow **Build Fabric mod** lub wykonaj commit.
5. Pobierz artefakt `neon-karambits` z zakończonego uruchomienia.

## Ważne
To jest działający szkielet menu i wyboru kosmetycznego stylu, a nie kompletne modele 3D. Renderowanie karambita w ręce gracza, modele, tekstury i animacje należy dodać w kolejnym etapie.
