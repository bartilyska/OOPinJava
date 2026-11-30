# Refaktoryzacja projektu pod kątem SOLID i wzorców projektowych

**Przedmiot:** Projektowanie Skalowalnych Systemów Obiektowych
**Autor:** *imię i nazwisko, nr indeksu*
**Data:** *…*

> Instrukcja: usuń komentarze w nawiasach `[…]`. Powtórz sekcje 3 i 4 tyle razy, ile przypadków opisujesz (minimum 2 + 2). Fragmenty kodu wklejaj w blokach z oznaczeniem języka; pokazuj tylko istotne fragmenty.

---

## 1. Projekt wyjściowy

| Pole | Opis |
|------|------|
| Nazwa / cel projektu | |
| Kontekst (przedmiot, rok, zespół / indywidualny) | |
| Technologie i język | |
| Rozmiar (ok. liczba klas / linii) | |
| Repozytorium / źródło kodu | |
| Twoja rola i wkład | |
| Wersja kodu poddana analizie (commit / tag) | |

[Krótki opis projektu]

## 2. Przegląd zapachów kodu (opcjonalnie, krótko)

[Tabela znalezionych problemów, także tych, których nie naprawiasz. Pokazuje, że przeanalizowałeś(-aś) projekt szerzej.]

| # | Miejsce w kodzie (klasa / metoda) | Zapach / problem | Powiązana zasada lub wzorzec | Naprawiam? (tak / nie, dlaczego) |
|---|------------------------------------|------------------|-------------------------------|----------------------------------|
| 1 | | | | |
| 2 | | | | |

## 3. Naruszenia zasad SOLID (min. 2)

### 3.N. Naruszenie nr N: *krótki tytuł*

**Zasada:** *(SRP / OCP / LSP / ISP / DIP)*
**Miejsce w kodzie:** *plik, klasa, metody (ew. link do linii w repozytorium)*

**Opis problemu.** [Co dokładnie jest nie tak i dlaczego to łamie wskazaną zasadę. Jakie są konkretne skutki: np. „dodanie nowego typu zamówienia wymaga edycji metody `calculate()` w 4 miejscach”, „nie da się przetestować klasy bez prawdziwej bazy danych”.]

**Kod przed:**
```
[fragment]
```

**Refaktoryzacja.** [Jakie kroki wykonałeś(-aś): wydzielenie klasy / interfejsu, odwrócenie zależności itd. Jeśli stosowałeś(-aś) nazwane refaktoryzacje (Extract Class, Extract Interface, Replace Conditional with Polymorphism…), podaj je.]

**Kod po:**
```
[fragment]
```

**Diagram klas przed / po** *(UML lub szkic – polecane)*:
[obraz lub opis]

**Ocena rezultatu.** [Co się poprawiło? Jaki jest koszt (więcej klas, większa złożoność)? Czy pojawiły się nowe problemy?]

## 4. Refaktoryzacje ze wzorcami projektowymi (min. 2)

### 4.N. Refaktoryzacja nr N: *wzorzec – krótki tytuł*

**Wzorzec:** *(np. Strategy)*
**Miejsce w kodzie:** *plik, klasa, metody*

**Problem.** [Jaką trudność w kodzie rozwiązuje wzorzec? Powiąż z zapachem lub zasadą.]

**Uzasadnienie wyboru.** [Dlaczego ten wzorzec? Jakie alternatywy rozważałeś(-aś) (inny wzorzec, prostsze rozwiązanie bez wzorca) i dlaczego odrzuciłeś(-aś)?]

**Kod przed:**
```
[fragment]
```

**Struktura rozwiązania.** [Opisz role wzorca w Twoim kodzie, np. „Context = `OrderService`, Strategy = `DiscountPolicy`, ConcreteStrategy = `StudentDiscount`, `VipDiscount`”. Dołącz diagram klas.]

**Kod po:**
```
[fragment]
```

**Ocena rezultatu.** [Korzyści, koszty i ograniczenia. Czy wzorzec nie jest tu przerostem formy? Co by się musiało zmienić w wymaganiach, żeby się opłacał / przestał opłacać?]

## 5. Weryfikacja zachowania

[Jak wykazałeś(-aś), że refaktoryzacja nie zmieniła działania programu?]

| Przypadek | Sposób weryfikacji (testy jednostkowe, testy charakteryzujące, uruchomienie scenariusza, porównanie wyjścia) | Wynik |
|-----------|---------------------------------------------------------------------------------------------------------------|-------|
| 3.1 | | |
| 3.2 | | |
| 4.1 | | |
| 4.2 | | |

[Opcjonalnie: metryki przed/po (liczba linii metody, złożoność cyklomatyczna, liczba zależności itp.).]

## 6. Użycie narzędzi AI (jeśli dotyczy)

[Do czego użyto AI (np. wyszukiwanie zapachów, propozycje refaktoryzacji, generowanie testów), jak zweryfikowano wyniki, co zostało odrzucone lub poprawione i dlaczego. Jeśli nie używano, napisz „nie dotyczy”.]

## 7. Wnioski

- Czego nauczyła Cię ta refaktoryzacja?
- Które zmiany były najbardziej opłacalne, a które okazały się zbędne lub kosztowne?
- Czego świadomie nie zmieniasz i dlaczego?
- Co byś zrobił(-a) inaczej, projektując ten system od początku?
