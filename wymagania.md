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
| 6 | Organizm : czyMozeUciec, czyOdbilAtak, Ucieczka| Rośliny i inne organizmy dziedziczą te metody które domyślnie zwracają false lub nic nie robią, a powinny nie być wcale dla nich dostępne| ISP - tylko że to akurat klasy abstrakcyjne, a nie interfejsy| Tak, ponieważ nie powinna być wymuszana zależność od metod które nie są używane |
| 7 | cały projekt| usunięcie zbędnych komentarzy, które służyły do pomocy przy poprawianiu kody z c++ na jave| - | Przy okazji warto się ich pozbyć|
| 8 | cały projekt| mieszanka nazewnictwa po polsku i angielsku, czasem używany snake case i camelCase |  - | Raczej nie, chyba ze przy okazji |
| 9 | cały projekt | używanie magicznych liczb zamiast stałych|  - | Może w niektórych miejscach |
| 10 | metody zwierząt np Zwierze lis zolw | (przeciwnik.getNazwa() == nazwa) porównywanie po stringach zamiast obiektach | -  | Przy okazji punktu 2 powinno to też zostać poprawione |
| 11 | metody organizmów i świata do logowania | logowanie powinno być we wspolnej logice za pomocą jakiegos wzorca projektowego a nie dla kazdego obiektu osobno | Observer  | Tak poniewaz to uspójni logowanie |
| 12 | struktura plikow | wszystkie klasy sa w jednym folderze a powinny byc odpowiednio wydzielone | -  | Tak  |

## 3. Naruszenia zasad SOLID (min. 2)

### 3.1. Naruszenie nr N: Rozbicie abstrakcyjnej klasy Organizm na drobniejsze interfejsy 

**Zasada:**  ISP 
**Miejsce w kodzie:** Organizm (metody kolizja, czyOdbilAtak, czyMozeUciec, ucieczka, efektPoZjedzeniu, rozmnazanie) zostaly usuniete na rzecz nowych interfejsow ktore implementują odpowiednie zwierzęta Antylopa, Barszcz, Guarana, Wilez Jagody i Zolw (EfektPoZjedzeniu, MozeUciec, OdbijaAtak), Roslina.kolizja, Zwierze.kolizja

**Opis problemu.** Klasa bazowa Organizm deklaruje metody z których korzystają tylko niektóre gatunki, a pozostałe dziedziczą je z pustymi implementacjami. Metody rozmnazanie i kolizja zostały przeniesione tylko do zwierząt, a na poszczególne dla wyżej wymienionych zwierząt stworzono interfejsy osobne i je w nich zaimplementowano.

**Kod przed:**
```java
abstract public class Organizm {
    ...
	abstract public void kolizja(Organizm broniacy);
	public boolean czyOdbilAtak(Organizm atakujacy)
	{
		return false;
	}
	public boolean czyMozeUciec()
	{
		return false;
	}
	public void efektPoZjedzeniu(Organizm atakujacy) {}
	public void rozmnazanie() {}
	public void ucieczka(Organizm  atakujacy) {}
    ...
}

	@Override
	public void kolizja(Organizm broniacy)
	{
		if (broniacy.czyOdbilAtak(this))
		{
			utworzLogOdbicie(broniacy);
		}
		else if (broniacy.czyMozeUciec())
		{
			broniacy.ucieczka(this);
		}
		else if (sila >= broniacy.getSila()) //atakujacy zajmie pozycje broniacego broniacy umiera (atakujacy to zawsze this)
		{
			utworzLogWalkaWygrana(broniacy);
			broniacy.efektPoZjedzeniu(this);//this to atakujacy ktoremu trzeba zwiekszyc sile jak to guarana
			swiat.usunOznaczenie(polozenie_x, polozenie_y);
			polozenie_x=broniacy.getPolozenie_x();
			polozenie_y=broniacy.getPolozenie_y();
			swiat.ustawOznaczenie(polozenie_x, polozenie_y, oznaczenie); //czyli broniacego zostanie nadpisane
			swiat.usunOrganizm(broniacy);
		}
		else //broniacy wygral broniacy zostaje na swoim
		{
			utworzLogWalkaPrzegrana(broniacy);
			broniacy.efektPoZjedzeniu(this); //zabicie sie jagod i barszczu
			swiat.usunOznaczenie(polozenie_x, polozenie_y);
			swiat.usunOrganizm(this);
		}
	}

```

**Refaktoryzacja.** [Jakie kroki wykonałeś(-aś): wydzielenie klasy / interfejsu, odwrócenie zależności itd. Jeśli stosowałeś(-aś) nazwane refaktoryzacje (Extract Class, Extract Interface, Replace Conditional with Polymorphism…), podaj je.]

1. Wydzielenie z klasy Organizm 3 malych interfejsow i ich odpowiednia implementacja 
2. Metody kolizja i rozmnazanie zostaly przeniesione by tylko zwierzeta je nadpisywaly a nie rosliny
3. Zmiana korzystajacej metody Zwierze kolizja by korzystala odpowiednio z nowych metod

**Kod po:**
```java
// W klasie Organizm nie ma juz tych metod 
public interface MozeUciec {
	boolean czyMozeUciec();

	void ucieczka(Organizm atakujacy); 
}
public interface EfektPoZjedzeniu {
	void efektPoZjedzeniu(Organizm atakujacy); 
}

public interface OdbijaAtak {
	boolean czyOdbilAtak(Organizm atakujacy); 
}

public class Zolw extends Zwierze implements OdbijaAtak { ... }
public class Antylopa extends Zwierze implements MozeUciec { ... }
public class Guarana extends Roslina implements EfektPoZjedzeniu { ... }

public void kolizja(Organizm broniacy)
	{
		if (broniacy instanceof OdbijaAtak obronca && obronca.czyOdbilAtak(this))
		{
			utworzLogOdbicie(broniacy);
		}
		else if (broniacy instanceof MozeUciec uciekinier && uciekinier.czyMozeUciec())
		{
			uciekinier.ucieczka(this);
		}
		else if (sila >= broniacy.getSila()) //atakujacy zajmie pozycje broniacego broniacy umiera (atakujacy to zawsze this)
		{
			utworzLogWalkaWygrana(broniacy);
			wywolajEfektPoZjedzeniu(broniacy);//this to atakujacy ktoremu trzeba zwiekszyc sile jak to guarana
			swiat.usunOznaczenie(polozenie_x, polozenie_y);
			polozenie_x=broniacy.getPolozenie_x();
			polozenie_y=broniacy.getPolozenie_y();
			swiat.ustawOznaczenie(polozenie_x, polozenie_y, oznaczenie); //czyli broniacego zostanie nadpisane
			swiat.usunOrganizm(broniacy);
		}
		else //broniacy wygral broniacy zostaje na swoim
		{
			utworzLogWalkaPrzegrana(broniacy);
			wywolajEfektPoZjedzeniu(broniacy); //zabicie sie jagod i barszczu
			swiat.usunOznaczenie(polozenie_x, polozenie_y);
			swiat.usunOrganizm(this);
		}
	}
	private void wywolajEfektPoZjedzeniu(Organizm zjadany)
	{
		if (zjadany instanceof EfektPoZjedzeniu efekt)
			efekt.efektPoZjedzeniu(this);
	}

```

**Diagram klas przed / po** *(UML lub szkic – polecane)*:
Zaimplementowano te nowe interfejsy do odpowiednich klas, zmniejszono liczbe metod w Organizm.
PRZED: 

  ```mermaid
classDiagram
    class Organizm {
        <<abstract>>
        +akcja()
        +kolizja(Organizm)
        +czyOdbilAtak(Organizm) bool
        +czyMozeUciec() bool
        +ucieczka(Organizm)
        +efektPoZjedzeniu(Organizm)
        +rozmnazanie()
        +wstawMlode(int, int, Swiat)
    }
    class Zwierze {
        <<abstract>>
        +kolizja(Organizm)
        +rozmnazanie()
    }
    class Roslina {
        <<abstract>>
        +kolizja(Organizm) puste
    }
    class Zolw {
        +czyOdbilAtak(Organizm) bool
    }
    class Antylopa {
        +czyMozeUciec() bool
        +ucieczka(Organizm)
    }
    class Guarana {
        +efektPoZjedzeniu(Organizm)
    }
    class WilczeJagody {
        +efektPoZjedzeniu(Organizm)
    }
    class BarszczSosnowskiego {
        +efektPoZjedzeniu(Organizm)
    }
    Organizm <|-- Zwierze
    Organizm <|-- Roslina
    Zwierze <|-- Zolw
    Zwierze <|-- Antylopa
    Roslina <|-- Guarana
    Roslina <|-- WilczeJagody
    Roslina <|-- BarszczSosnowskiego

  ```
  PO: 
```mermaid

classDiagram
    class Organizm {
        <<abstract>>
        +akcja()
        +wstawMlode(int, int, Swiat)
    }
    class Zwierze {
        <<abstract>>
        +kolizja(Organizm)
        +rozmnazanie()
    }
    class Roslina {
        <<abstract>>
    }
    class OdbijaAtak {
        <<interface>>
        +czyOdbilAtak(Organizm) bool
    }
    class MozeUciec {
        <<interface>>
        +czyMozeUciec() bool
        +ucieczka(Organizm)
    }
    class EfektPoZjedzeniu {
        <<interface>>
        +efektPoZjedzeniu(Organizm)
    }
    Organizm <|-- Zwierze
    Organizm <|-- Roslina
    Zwierze <|-- Zolw
    Zwierze <|-- Antylopa
    Roslina <|-- Guarana
    Roslina <|-- WilczeJagody
    Roslina <|-- BarszczSosnowskiego
    OdbijaAtak <|.. Zolw
    MozeUciec <|.. Antylopa
    EfektPoZjedzeniu <|.. Guarana
    EfektPoZjedzeniu <|.. WilczeJagody
    EfektPoZjedzeniu <|.. BarszczSosnowskiego
    Zwierze ..> OdbijaAtak : sprawdza
    Zwierze ..> MozeUciec : sprawdza
    Zwierze ..> EfektPoZjedzeniu : sprawdza

```


**Ocena rezultatu.** [Co się poprawiło? Jaki jest koszt (więcej klas, większa złożoność)? Czy pojawiły się nowe problemy?]

1. Klasa Organizm ma teraz tylko te metody ktore faktycznie sa wspolne dla wszystkich organizmow, a zdolnosci danego typu zwierzecia , czy rosliny widac juz dzięki implements.
2. Koszt to 3 no male interfejsy.
3. Zysk gdy pojawialo by sie wiecej organizmow o tych zdolnosciach bo bardzo latwo je teraz wykorzystac.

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
