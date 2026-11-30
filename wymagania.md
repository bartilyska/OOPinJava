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

### 3.1. Naruszenie nr 1: Rozbicie abstrakcyjnej klasy Organizm na drobniejsze interfejsy 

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

### 3.2. Naruszenie nr 2: 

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

### 4.1. Refaktoryzacja nr 1: Użycie strategii zamiast powtarzać logikę w metodzie akcji

**Wzorzec:** Strategy
**Miejsce w kodzie:** Metody akcja u zwierząt zostaly zastapione przez podanie strategii ruchu i wykonanie tej logiki w wydzielonych klasach Ruchu.

**Problem.**  Cztery klasy miały własną metode akcja() z prawie identyczną pętlą. Gatunki różniły się tylko tym, jak wybierają pole docelowe o ile pól i w jaki sposób się poruszają. Sterowanie było nieczytelne, powielało tablice z ruchami, a przy nowym organizmie trzeba by było znowu mu implementować to zachowanie, a tak to zostało one wyodrębnione.

**Uzasadnienie wyboru.** Różnica dotyczy jedynie wyboru pola, a reszta zachowania jest wspólna, do tego zachowania najlepiej pasuje  Strategy. Rozważano template method, który też powinien usunąć duplikację , ale podklasy muszą implementować klasy abstrakcyjne i mógłby być problem z nadpisywaniem parametrów.
**Kod przed:**
```java
@Override
	public void akcja()
	{
		int ruch_x[] = { 2,-2,0,0,1,1,-1,-1 };
		int ruch_y[] = { 0,0,2,-2,1,-1,1,-1 };
		boolean wykonano = false;
		while (wykonano == false && wiek > 0)
		{
			Random rand = new Random();
			int losuj = rand.nextInt(8);
			int nowapoz_x = polozenie_x + ruch_x[losuj];
			int nowapoz_y = polozenie_y + ruch_y[losuj];
			if (nowapoz_x >= 0 && nowapoz_y >= 0 && nowapoz_x < swiat.getRozmiar_x() && nowapoz_y < swiat.getRozmiar_y())
			{
				Organizm przeciwnik = swiat.coStoi(nowapoz_x, nowapoz_y);
				if (przeciwnik == null) //nic nie stoi tam
				{
					swiat.usunOznaczenie(polozenie_x, polozenie_y);
					polozenie_x = nowapoz_x;
					polozenie_y = nowapoz_y;
					swiat.ustawOznaczenie(polozenie_x, polozenie_y, oznaczenie);
				}
				else
				{
					if (przeciwnik.getNazwa() == nazwa) //rozmnazanie 
					{
						if (przeciwnik.getWiek() != 0)
							rozmnazanie();
					}
					else // walka
					{
						kolizja(przeciwnik);
					}
				}
				wykonano = true;
			}
		}
			wiek++;
	}

@Override
	public void akcja()
	{
		int ruch_x[] = { 1,-1,0,0 };
		int ruch_y[] = { 0,0,-1,1 };
		boolean wykonano = false;
		int sprkierunki[] = {0,0,0,0}; // tu {0} nie zeruje tablicy tylko jednoelementowa by byla2
		while (wykonano == false && wiek > 0)
		{
			Random rand = new Random();
			int losuj = rand.nextInt(4);
			int nowapoz_x = polozenie_x + ruch_x[losuj];
			int nowapoz_y = polozenie_y + ruch_y[losuj];
			if (nowapoz_x >= 0 && nowapoz_y >= 0 && nowapoz_x < swiat.getRozmiar_x() && nowapoz_y < swiat.getRozmiar_y())
			{
				Organizm przeciwnik = swiat.coStoi(nowapoz_x, nowapoz_y);
				if (przeciwnik == null) //nic nie stoi tam
				{
					swiat.usunOznaczenie(polozenie_x, polozenie_y);
					polozenie_x = nowapoz_x;
					polozenie_y = nowapoz_y;
					swiat.ustawOznaczenie(polozenie_x, polozenie_y, oznaczenie);
				}
				else
				{
					if (przeciwnik.getNazwa() == nazwa) //rozmnazanie
					{
						if (przeciwnik.getWiek() != 0)
							rozmnazanie();
					}
					else if(sila >= przeciwnik.getSila())// walka
					{
						kolizja(przeciwnik);
					}
					else
					{
						sprkierunki[losuj] = 1;
						if (sprkierunki[0] == 1 && sprkierunki[1] == 1 && sprkierunki[2] == 1 && sprkierunki[3] == 1)
							break;
						continue;
					}
				}
				wykonano = true;
			}
			sprkierunki[losuj] = 1;
		}
		wiek++;

```

**Struktura rozwiązania.** [Opisz role wzorca w Twoim kodzie, np. „Context = `OrderService`, Strategy = `DiscountPolicy`, ConcreteStrategy = `StudentDiscount`, `VipDiscount`”. Dołącz diagram klas.]

- Strategy: interfejs StrategiaRuchu z metodą Pole wybierzCel(Zwierze, Swiat). Zwraca pole w granicach planszy albo null, gdy zwierze zostaje na miejscu. Dzięki dodaniu klasy Pole i metod sprawdzających czy się mieści wyodrębniono dodatkowo część logiki.
- ConcreteStrategy:
  - RuchLosowy – losuje z podanej listy przesunięć, dla Antylopy jest oddzielna lista 
  - RuchZolwia – z szansą na postój,
  - RuchOstrozny – wybiera tylko pola bezpieczne dla Lisa.
-  Zwierze – przechowuje strategię (domyślnie jest to ruch losowy, ale w konstruktorach Zolwia Lisa i Antylopy podane są ustawiane odpowiednie strategie specjalnych ruchów ), w akcja() jest od razu podane pole od strategii ruchu i dalej już jest zwykła obsługa czy coś stoi na tym polu itp.
- Lis, Zolw, Antylopa mają zamiast metody akcja() wybierają strategie poruszania, więc zamiast zamiast wielu linii jest tylko jedna.

```mermaid
classDiagram
    class Zwierze {
        <<abstract>>
        -strategiaRuchu : StrategiaRuchu
        +akcja()
        +setStrategiaRuchu(StrategiaRuchu)
        +wejdzNaPole(Pole)
    }
    class StrategiaRuchu {
        <<interface>>
        +wybierzCel(Zwierze, Swiat) Pole
    }
    class RuchLosowy {
        -przesuniecia : List~Pole~
        +naSasiedniePole()$ RuchLosowy
        +skokAntylopy()$ RuchLosowy
    }
    class RuchZolwia
    class RuchOstrozny
    Zwierze o--> StrategiaRuchu : strategiaRuchu
    StrategiaRuchu <|.. RuchLosowy
    StrategiaRuchu <|.. RuchZolwia
    StrategiaRuchu <|.. RuchOstrozny
    Zwierze <|-- Wilk
    Zwierze <|-- Owca
    Zwierze <|-- Antylopa
    Zwierze <|-- Zolw
    Zwierze <|-- Lis
    Wilk ..> RuchLosowy : naSasiedniePole
    Owca ..> RuchLosowy : naSasiedniePole
    Antylopa ..> RuchLosowy : skokAntylopy
    Zolw ..> RuchZolwia
    Lis ..> RuchOstrozny
```

**Kod po:**
```java
public interface StrategiaRuchu {
	Pole wybierzCel(Zwierze zwierze, Swiat swiat);
}
public class RuchOstrozny implements StrategiaRuchu {
    ...
	public Pole wybierzCel(Zwierze zwierze, Swiat swiat) {
		List<Pole> bezpieczne = new ArrayList<>();
		for (Pole przesuniecie : SASIEDNIE_POLA) {
			Pole cel = zwierze.getPolozenie().przesun(przesuniecie);
			if (cel.wGranicach(swiat) && bezpieczne(zwierze, swiat.coStoi(cel.x(), cel.y())))
				bezpieczne.add(cel);
		}
		return bezpieczne.isEmpty() ? null : bezpieczne.get(los.nextInt(bezpieczne.size()));
	}
    ...
}
public class RuchLosowy implements StrategiaRuchu {
	@Override
	public Pole wybierzCel(Zwierze zwierze, Swiat swiat) {
		while (true) {
			Pole cel = zwierze.getPolozenie().przesun(przesuniecia.get(los.nextInt(przesuniecia.size())));
			if (cel.wGranicach(swiat))
				return cel;
		}
	}
}

public class RuchZolwia implements StrategiaRuchu {
	@Override
	public Pole wybierzCel(Zwierze zwierze, Swiat swiat) {
		while (true) {
			Pole cel = zwierze.getPolozenie().przesun(SASIEDNIE_POLA.get(los.nextInt(SASIEDNIE_POLA.size())));
			if (los.nextInt(4) >= SZANSA_NA_RUCH_Z_4)
				return null;
			if (cel.wGranicach(swiat))
				return cel;
		}
	}
}

public Lis(int polx, int poly, int sila, int inicjatywa, char ozn, int wiek, String nazwa, Swiat swiat,boolean zyje) {
        super(polx, poly, sila, inicjatywa,ozn, wiek, nazwa, swiat,zyje);
    }
	{
		setStrategiaRuchu(new RuchOstrozny());
    }
}

@Override
	public void akcja() // WSPOLNA AKCJA DLA ZWIERZAT, strategia sama ustala ruch na podstawie juz ustawionej wartosci dla typu zwierzecia
	{
		if (wiek > 0)
		{
			Pole cel = strategiaRuchu.wybierzCel(this, swiat);
			if (cel != null)
				wejdzNaPole(cel);
		}
		wiek++;
	}
	private void wejdzNaPole(Pole cel)
	{
		Organizm przeciwnik = swiat.coStoi(cel.x(), cel.y());
		if (przeciwnik == null) //nic nie stoi tam (lub organizm trup)
		{
			swiat.usunOznaczenie(polozenie_x, polozenie_y);
			polozenie_x = cel.x();
			polozenie_y = cel.y();
			swiat.ustawOznaczenie(polozenie_x, polozenie_y, oznaczenie);
		}
		else if (przeciwnik.getNazwa() == nazwa) //rozmnazanie zawsze tam bedzie ten zyjacy
		{
			if (przeciwnik.getWiek() != 0)
				rozmnazanie();
		}
		else // walka
		{
			kolizja(przeciwnik);
		}
	}
```

**Ocena rezultatu.** 

- Znacznie mniej linii kodu w klasach poszczególnych zwierząt i wyodrębniona logika
- 3 nowe pliki, kazdy rodzaj ruchu to teraz oddzielna klasa, + 1 intefejs i pomocnicza logika dla osobnych pól w klasie Pole
- Zaczął się robić problem z organizacją plików, więc trzeba uporządkować je w odpowiednie foldery.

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
