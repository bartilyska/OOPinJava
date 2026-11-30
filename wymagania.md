# Refaktoryzacja projektu pod kątem SOLID i wzorców projektowych

**Przedmiot:** Projektowanie Skalowalnych Systemów Obiektowych
**Autor:** Bartosz Łyskanowski 198051
**Data:** 30.11.2026r.

> Instrukcja: usuń komentarze w nawiasach `[…]`. Powtórz sekcje 3 i 4 tyle razy, ile przypadków opisujesz (minimum 2 + 2). Fragmenty kodu wklejaj w blokach z oznaczeniem języka; pokazuj tylko istotne fragmenty.

---

## 1. Projekt wyjściowy

| Pole | Opis |
|------|------|
| Nazwa / cel projektu | Gra wirtualny świat - gracz porusza się Człowiekiem po mapie, a na planszy żyją inne organizmy.  |
| Kontekst (przedmiot, rok, zespół / indywidualny) | Programowanie Obiektowe Rok 1 indywidualny |
| Technologie i język | Java |
| Rozmiar (ok. liczba klas / linii) | ok 1500 linii 18 klas|
| Repozytorium / źródło kodu | https://github.com/bartilyska/OOPinJava |
| Twoja rola i wkład | Zrobienie całego projektu |
| Wersja kodu poddana analizie (commit / tag) | commit b0d5054 z 23 grudnia 2024 |

[Krótki opis projektu]

## 2. Przegląd zapachów kodu (opcjonalnie, krótko)

[Tabela znalezionych problemów, także tych, których nie naprawiasz. Pokazuje, że przeanalizowałeś(-aś) projekt szerzej.]

| # | Miejsce w kodzie (klasa / metoda) | Zapach / problem | Powiązana zasada lub wzorzec | Naprawiam? (tak / nie, dlaczego) |
|---|------------------------------------|------------------|-------------------------------|----------------------------------|
| 1 | klasa Swiat | Jest to god klasa, któa odpowiada za całą logikę symulacji, GUI, odbiór eventów z klawiatury, zapis i odczyt do pliku oraz wypisywanie logów na GUI oraz dodawanie organizów po kliknięciu | Single Responsilility Principle | Zdecydowanie trzeba naprawić, rozbijając na poszczególne klasy, zeby nie byla ta klasa tak duza i nie odpowiadała za tyle funkcjonalności|
| 2 | metody z klasy Swiat wczytZPliku, actionPerformed, dodajOrganizmNaWidocznaPlansze| Powtarzają liczbę gatunków i wykorzystują switch lub ify żeby wykonać dla nich odpowiednią akcję, więc pojawienie się nowego gatunku w aplikacji wymagało by wielu zmian w tych częściach kodu | Open Closed Principle  | Tak trzeba dodac odpowiedni rejestr gatunków żeby nie trzeba było w tak wielu miejscach tego zmieniać przy nowej funkcjonalności w aplikacji. |
| 3 | metoda akcja dla zwierząt jak lis zolw antylopa | Ten sam  kod jest zduplikowany w wielu miejscach oraz logika jak sprawdzanie granic planszy, a różnice w roznych klasa nie są wielkie | Strategy | Tak, bo ta sama logika powinna byc wyodrebniona, by nie była powtarzana w każdej dodawanej nowej klasie.|
| 4 | Konstruktory wczytujące do nawet 10 parametrów | Bardzo długa lista parametrów, że można się pomylić wpisującje w odpowiedniej kolejności | Builder | Tak, aby ułatwić tworzenie obiektów |
| 5 | Swiat.keyPressed kierunek == "gora" i inne,  | kierunek powinien nie być zapisywany jako string | Command lub zamiana na typ enum | Tak, bo od razu powinno zostać to tak zrobione|
| 6 | Organizm : czyMozeUciec, czyOdbilAtak, Ucieczka| Rośliny dziedziczą te metody które domyślnie zwracają false lub nic nie robią, a powinny nie być wcale dla nich dostępne| ISP - tylko że to akurat klasy abstrakcyjne, a nie interfejsy| Tak, ponieważ nie powinna być wymuszana zależność od metod które nie są używane |
| 7 | cały projekt| usunięcie zbędnych komentarzy, które służyły do pomocy przy poprawianiu kody z c++ na jave| - | Przy okazji warto się ich pozbyć|
| 8 | cały projekt| mieszanka nazewnictwa po polsku i angielsku, czasem używany snake case i camelCase |  - | Raczej nie, chyba ze przy okazji |
| 9 | cały projekt | używanie magicznych liczb zamiast stałych|  - | Może w niektórych miejscach |
| 10 | metody zwierząt np Zwierze lis zolw | (przeciwnik.getNazwa() == nazwa) porównywanie po stringach zamiast obiektach | -  | Przy okazji punktu 2 powinno to też zostać poprawione |
| 11 | metody organizmów i świata do logowania | logowanie powinno być we wspolnej logice za pomocą jakiegos wzorca projektowego a nie dla kazdego obiektu osobno | Observer  | Tak poniewaz to uspójni logowanie |

## 3. Naruszenia zasad SOLID (min. 2)

### 3.1. Naruszenie nr N: *krótki tytuł*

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

### 3.2. Naruszenie nr N: *krótki tytuł*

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

### 4.1. Refaktoryzacja nr N: *wzorzec – krótki tytuł*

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

### 4.2. Refaktoryzacja nr N: *wzorzec – krótki tytuł*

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
