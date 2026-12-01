# Refaktoryzacja projektu pod kątem SOLID i wzorców projektowych

**Przedmiot:** Projektowanie Skalowalnych Systemów Obiektowych
**Autor:** Bartosz Łyskanowski 198051
**Data:** 30.11.2026r.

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

Na planszy przemieszczają się organizmy, co symuluje wirtualny świat. Rozgrywka gry ma przebieg turowy, w każdej turze gracz porusza się człowiekiem, a inne organizmy przemieszczają się wedle reguł z instrukcji z przedmiotu programowania obiektowego.

## 2. Przegląd zapachów kodu (opcjonalnie, krótko)

| # | Miejsce w kodzie (klasa / metoda) | Zapach / problem | Powiązana zasada lub wzorzec | Naprawiam? (tak / nie, dlaczego) |
|---|------------------------------------|------------------|-------------------------------|----------------------------------|
| 1 | klasa Swiat | Jest to god klasa, któa odpowiada za całą logikę symulacji, GUI, odbiór eventów z klawiatury, zapis i odczyt do pliku oraz wypisywanie logów na GUI oraz dodawanie organizów po kliknięciu | Single Responsilility Principle | Zdecydowanie trzeba naprawić, rozbijając na poszczególne klasy, zeby nie byla ta klasa tak duza i nie odpowiadała za tyle funkcjonalności|
| 2 | metody z klasy Swiat wczytZPliku, actionPerformed, dodajOrganizmNaWidocznaPlansze| Powtarzają liczbę gatunków i wykorzystują switch lub ify żeby wykonać dla nich odpowiednią akcję, więc pojawienie się nowego gatunku w aplikacji wymagało by wielu zmian w tych częściach kodu | Open Closed Principle  | Tak trzeba dodac odpowiedni rejestr gatunków żeby nie trzeba było w tak wielu miejscach tego zmieniać przy nowej funkcjonalności w aplikacji. |
| 3 | metoda akcja dla zwierząt jak lis zolw antylopa | Ten sam  kod jest zduplikowany w wielu miejscach oraz logika jak sprawdzanie granic planszy, a różnice w roznych klasa nie są wielkie | Strategy | Tak, bo ta sama logika powinna byc wyodrebniona, by nie była powtarzana w każdej dodawanej nowej klasie.|
| 4 | Konstruktory wczytujące do nawet 10 parametrów | Bardzo długa lista parametrów, że można się pomylić wpisującje w odpowiedniej kolejności | Builder | Tak, aby ułatwić tworzenie obiektów |
| 5 | Swiat.keyPressed kierunek == "gora" i inne,  | kierunek powinien nie być zapisywany jako string | Command lub zamiana na typ enum | Nie, ponieważ nie jest to tak ważne jak refaktor klasy świat i innych wybranych funkcjonalności|
| 6 | Organizm : czyMozeUciec, czyOdbilAtak, Ucieczka| Rośliny i inne organizmy dziedziczą te metody które domyślnie zwracają false lub nic nie robią, a powinny nie być wcale dla nich dostępne| ISP - tylko że to akurat klasy abstrakcyjne, a nie interfejsy| Tak, ponieważ nie powinna być wymuszana zależność od metod które nie są używane |
| 7 | cały projekt| usunięcie zbędnych komentarzy, które służyły do pomocy przy poprawianiu kody z c++ na jave| - | Przy okazji warto się ich pozbyć|
| 8 | cały projekt| mieszanka nazewnictwa po polsku i angielsku, czasem używany snake case i camelCase |  - | Raczej nie, chyba ze przy okazji |
| 9 | cały projekt | używanie magicznych liczb zamiast stałych|  - | Może w niektórych miejscach |
| 10 | metody zwierząt np Zwierze lis zolw | (przeciwnik.getNazwa() == nazwa) porównywanie po stringach zamiast obiektach | -  | Nie, to już są szczegóły które wymagały by wielu zmian, a zbytnio nic by nie zmieniły |
| 11 | metody organizmów i świata do logowania | logowanie powinno być we wspolnej logice za pomocą jakiegos wzorca projektowego a nie dla kazdego obiektu osobno | Observer  | Tak poniewaz to uspójni logowanie |
| 12 | struktura plikow | wszystkie klasy sa w jednym folderze a powinny byc odpowiednio wydzielone | -  | Tak, po utworzeniu większej liczby plików ciężko się odnaleźć  |
| 13 | formatowanie projektu  | wykorzystywany typ używania klamer np przy pętlach z dodatkowym endlinem   | -  | nie, ale nowy kod będzie używał już klasycznego formatowania  |

## 3. Naruszenia zasad SOLID (min. 2)

### 3.1. Naruszenie nr 1: Rozbicie abstrakcyjnej klasy Organizm na drobniejsze interfejsy 

**Zasada:**  ISP 
**Miejsce w kodzie:** Organizm (metody kolizja, czyOdbilAtak, czyMozeUciec, ucieczka, efektPoZjedzeniu, rozmnazanie) zostaly usuniete na rzecz nowych interfejsow ktore implementują odpowiednie zwierzęta i rośliny Antylopa, Barszcz, Guarana, Wilcze Jagody i Zolw (EfektPoZjedzeniu, MozeUciec, OdbijaAtak), Roslina.kolizja, Zwierze.kolizja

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

1. Wydzielenie z klasy Organizm 3 malych interfejsow i ich odpowiednia implementacja - Extract Interface
2. Metody kolizja i rozmnazanie zostaly przeniesione by tylko zwierzeta je nadpisywaly a nie rosliny - Push Down Method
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
4. Sprawdzanie typu zwierzęcia przez instanceof.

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
**Miejsce w kodzie:** Metody akcja u zwierząt Zwierze.akcja(), Lis/Zolw/Antylopa.akcja() zostaly zastapione przez podanie strategii ruchu i wykonanie tej logiki w wydzielonych klasach Ruchu.

**Problem.**  Cztery klasy miały własną metode akcja() z prawie identyczną pętlą. Gatunki różniły się tylko tym, jak wybierają pole docelowe o ile pól i w jaki sposób się poruszają. Sterowanie było nieczytelne, powielało tablice z ruchami, a przy nowym organizmie trzeba by było znowu mu implementować to zachowanie, a tak to zostało one wyodrębnione.

**Uzasadnienie wyboru.** Różnica dotyczy jedynie wyboru pola, a reszta zachowania jest wspólna, do tego zachowania najlepiej pasuje  Strategy. Rozważano template method, który też powinien usunąć duplikację , ale podklasy muszą implementować klasy abstrakcyjne i mógłby być problem z nadpisywaniem parametrów. Prosta tablica przesunięć bez wykorzystania żadnego wzorca, nie obsłużyła by sytuacji z Żółwiem i Lisem, które inaczej niż antylopa definiują ruch, więc nie rowiązała by w pełni problemu. Problemem tego rozwiązania jest to że klasa Człowiek dalej ma swoją osobną logikę, ponieważ człowiek sterowany jest za pomocą klawiatury.
**Kod przed:**
```java
@Override
	public void akcja() //ANTYLOPA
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
	public void akcja() //LIS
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
	}

```

**Struktura rozwiązania.** [Opisz role wzorca w Twoim kodzie, np. „Context = `OrderService`, Strategy = `DiscountPolicy`, ConcreteStrategy = `StudentDiscount`, `VipDiscount`”. Dołącz diagram klas.]

- Strategy: interfejs StrategiaRuchu z metodą Pole wybierzCel(Zwierze, Swiat). Zwraca pole w granicach planszy albo null, gdy zwierze zostaje na miejscu. Dzięki dodaniu klasy Pole i metod sprawdzających czy się mieści wyodrębniono dodatkowo część logiki.
- ConcreteStrategy:
  - RuchLosowy – losuje z podanej listy przesunięć, dla Antylopy jest oddzielna lista 
  - RuchZolwia – z szansą na postój,
  - RuchOstrozny – wybiera tylko pola bezpieczne dla Lisa.
-  Zwierze – przechowuje strategię (domyślnie jest to ruch losowy, ale w bloku inicjalizacyjnym Zolwia Lisa i Antylopy podane są ustawiane odpowiednie strategie specjalnych ruchów ), w akcja() jest od razu podane pole od strategii ruchu i dalej już jest zwykła obsługa czy coś stoi na tym polu itp.
- Lis, Zolw, Antylopa mają zamiast metody akcja() wybierają strategie poruszania, więc zamiast zamiast wielu linii jest tylko jedna.

```mermaid
classDiagram
    class Zwierze {
        <<abstract>>
        -strategiaRuchu : StrategiaRuchu
        +akcja()
        +setStrategiaRuchu(StrategiaRuchu)
        -wejdzNaPole(Pole)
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
		setStrategiaRuchu(new RuchOstrozny()); // Tyle wystarczy by podać odpowiednią strategie
    }
}

@Override
	public void akcja() // WSPOLNA AKCJA DLA ZWIERZAT, strategia sama ustala ruch na podstawie juz ustawionej wartosci dla typu zwierzecia
	{
		if (wiek > 0)
		{
			Pole cel = strategiaRuchu.wybierzCel(this, swiat); // uzycie strategii zamiast poprzedniej dlugiej logiki
			if (cel != null)
				wejdzNaPole(cel);
		}
		wiek++;
	}
	private void wejdzNaPole(Pole cel)
	{
		Organizm przeciwnik = swiat.coStoi(cel.x(), cel.y());
		if (przeciwnik == null) 
		{
			swiat.usunOznaczenie(polozenie_x, polozenie_y);
			polozenie_x = cel.x();
			polozenie_y = cel.y();
			swiat.ustawOznaczenie(polozenie_x, polozenie_y, oznaczenie);
		}
		else if (przeciwnik.getNazwa() == nazwa) 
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
- 5 nowych plikow, kazdy rodzaj ruchu to teraz oddzielna klasa, w tym intefejs i pomocnicza logika dla osobnych pól w klasie Pole
- Zaczął się robić problem z organizacją plików, więc trzeba uporządkować je w odpowiednie foldery.
- Raczej nie jest to przerost formy, sczególnie gdyby było więcej zwierząt z podobnymi zdolnościami.

### 4.2. Refaktoryzacja nr 2: Wykorzystanie observera zeby zgłaszać dane zdarzenie i odpowiednio je logować na ekranie.

**Wzorzec:** Observer
**Miejsce w kodzie:** Wywolania metod z tworzenia logów miedzy innymi Zwierze.utworzLog, Roslina.utworzLogAtak, Roslina.utworzLogRozsianie i w organizmach ktore wywolywaly te metody. Trzeba było się ich pozbyć i wyodbrebnic logike logowania do komponentu ze zdarzeniami, teraz za cały tekst logów jest jedynie klasie DziennikZdarzen i nigdzie indziej, a wyswietlany tekst zależy od zdarzenia, które zostało zgłoszone.

**Problem.** [Jaką trudność w kodzie rozwiązuje wzorzec? Powiąż z zapachem lub zasadą.]

- Wymieszanie odpowiedzialności metod, zarazem zachodziła jakaś akcja i w niej specyfikowano wywołanie konkretnego logu. 
- Tworzenie logu powtarzało się w wielu klasach i mogło prowadzić do nieścisłości, gdyż powtarzał się ten sam schemat sklejania tekstu logu.
- Kazdy log trafial do listy logi i dodanie nowego odbiorcy (np statystyki, zapis historii) wymagałoby zmian w klasie Swiat i poszczegolnych organizmach.

**Uzasadnienie wyboru.** [Dlaczego ten wzorzec? Jakie alternatywy rozważałeś(-aś) (inny wzorzec, prostsze rozwiązanie bez wzorca) i dlaczego odrzuciłeś(-aś)?]
- Organizmy nie powinny musiec wiedziec nic o logowaniu, tylko powinny zgłaszać zdarzenia jakie występują.
- Dzięki wzorcowi cała logika tworzenia logów jest w jednej klasie DziennikZdarzen w metodzie opisz. 

- Utworzenie Helper klasy do logowania i do niej wrzucenie tych metod logowania i wywołwanie odpowiedniej przez LogHelper.metodaLogowania() , co pozwoliło by pozbyć się duplikacji kodu, ale przy większej liczbie zdarzeń powstało by tam dużo metod logowania, trzeba było by pamiętać nazwy tych metod i za każdym razem szukać tej odpowiedniej, a w przypadku tego rozwiązania wystarczy podanie typu  zdarzenia i logika jest odpowiednio wykonywana. Nowy odbiorca dalej wymagałby zmian w kodzie organizmów i/lub helpera.

**Kod przed:**
```java 

public void utworzLogRozsianie(int nowapoz_x,int nowapoz_y)
	{
		String log= nazwa + " rozsiewa sie z (" + (polozenie_x + 1) + "," + (polozenie_y + 1) + ")"+ " na (" +
			(nowapoz_x + 1) + "," + (nowapoz_y + 1) + ")";
		swiat.dodajLog(log);
	}
	public void utworzLogAtak(Organizm przeciwnik)
	{
		String log= nazwa+" ("+(polozenie_x+1) + ","+ (polozenie_y + 1) + ") zabija " + przeciwnik.getNazwa() +
			" (" + (przeciwnik.getPolozenie_x()+1)+","+ (przeciwnik.getPolozenie_y()+1)+")";
		swiat.dodajLog(log);
	}
	public void utworzLogOdbicie(Organizm broniacy)
	{
		String log = broniacy.getNazwa() + " (" + (broniacy.getPolozenie_x() + 1) + "," +  (broniacy.getPolozenie_y() + 1) +
			") odbija atak " + nazwa +"(" + (polozenie_x + 1) + "," + (polozenie_y + 1) + ")";
		swiat.dodajLog(log);
	}
	public void utworzLogWalkaWygrana(Organizm broniacy)
	{
		String log = nazwa + " (" + (polozenie_x + 1) + "," + (polozenie_y + 1) + ") atakuje " + broniacy.getNazwa() +
			" (" + (broniacy.getPolozenie_x()+1) + "," + (broniacy.getPolozenie_y()+1) + ") i wygrywa";
		swiat.dodajLog(log);
	}
	public void  utworzLogWalkaPrzegrana(Organizm broniacy)
	{
		String log = nazwa + " (" + (polozenie_x + 1) + "," + (polozenie_y + 1) + ") atakuje " + broniacy.getNazwa() +
			" (" + (broniacy.getPolozenie_x()+1) + "," + (broniacy.getPolozenie_y()+1) + ") i od niego ginie";
		swiat.dodajLog(log);
	}
	public void  utworzLogRozmnozenie()
	{
		String log = nazwa + " (" + (polozenie_x + 1) + "," + (polozenie_y + 1) + ") rozmnozyl sie";
		swiat.dodajLog(log);
	}
	public void  utworzLogUcieczka(Organizm atakujacy)
	{
		String log = nazwa + " uciekla na (" + (polozenie_x + 1) + "," + (polozenie_y + 1) + ") przed " + atakujacy.getNazwa() +
			" z ("+(atakujacy.getPolozenie_x()+1)+","+(atakujacy.getPolozenie_y()+1)+")";
		swiat.dodajLog(log);
	}

public void akcja() //taka metoda w każdym organizmie z logowaniem
	{
	   // LOGIKA WYKONANIA AKCJI 
	   ...
		if (przeciwnik == null) 
		{
			utworzLogRozsianie(nowapoz_x, nowapoz_y); // wywoływanie nadpisywanych metod do logowania

			wstawMlode(nowapoz_x, nowapoz_y, swiat);
			swiat.ustawOznaczenie(nowapoz_x, nowapoz_y, oznaczenie);
			break;
		}
		//logika wykonania akcji
		...
	}
```

**Struktura rozwiązania.** [Opisz role wzorca w Twoim kodzie, np. „Context = `OrderService`, Strategy = `DiscountPolicy`, ConcreteStrategy = `StudentDiscount`, `VipDiscount`”. Dołącz diagram klas.]
- Subject - ZrodloZdarzen pozwalający na dodanie, usuniecie obserwatora i powiadomienie ich o zajsciu zdarzenia 
- Observer interfejs z metoda zaszloZdarzenie
- ConcreteObserver - DziennikZdarzen do wypisywania logów na GUI
- ConcreteObserver - KonsolaZdarzen do wypisywania logów do konsoli 
- Dane zdarzenia - rekord  Zdarzenia z typem zdarzenia
- Nadawcy - organizmy przez funkcje zglos

```mermaid
classDiagram
    class ZrodloZdarzen {
        -obserwatorzy : List~ObserwatorZdarzen~
        +dodajObserwatora(ObserwatorZdarzen)
        +usunObserwatora(ObserwatorZdarzen)
        +powiadom(Zdarzenie)
    }
    class ObserwatorZdarzen {
        <<interface>>
        +zaszloZdarzenie(Zdarzenie)
    }
    class DziennikZdarzen {
        -wpisy : List~String~
        +opisz(Zdarzenie)$ String
    }
    class KonsolaZdarzen {
        -wyjscie : PrintStream
    }
    class Zdarzenie {
        <<record>>
        typ : TypZdarzenia
        sprawca : String
        miejsceSprawcy : Pole
        cel : String
        miejsceCelu : Pole
    }
    class TypZdarzenia {
        <<enumeration>>
        ODBICIE_ATAKU
        WYGRANA_WALKA
        PRZEGRANA_WALKA
        ROZMNOZENIE
        UCIECZKA
        ROZSIANIE
        ZABICIE
    }
    ZrodloZdarzen o--> "*" ObserwatorZdarzen
    ObserwatorZdarzen <|.. DziennikZdarzen
    ObserwatorZdarzen <|.. KonsolaZdarzen
    ZrodloZdarzen ..> Zdarzenie : przekazuje
    Zdarzenie --> TypZdarzenia
```

Przebieg dla jednej walki:

```mermaid
sequenceDiagram
    participant W as Wilk (Zwierze)
    participant Z as ZrodloZdarzen
    participant D as DziennikZdarzen
    participant K as KonsolaZdarzen
    W->>W: kolizja(owca) - wygrywa
    W->>Z: powiadom(Zdarzenie WYGRANA_WALKA)
    Z->>D: zaszloZdarzenie(z)
    D->>D: logi.add("Wilk (4,4) atakuje Owca (5,4) i wygrywa")
    Z->>K: zaszloZdarzenie(z)
    K->>K: println("[WYGRANA_WALKA] ...")
```

**Kod po:**
```java

public enum TypZdarzenia {
	ODBICIE_ATAKU,
	WYGRANA_WALKA,
	PRZEGRANA_WALKA,
	ROZMNOZENIE,
	UCIECZKA,
	ROZSIANIE,
	ZABICIE
}

zrodloZdarzen.dodajObserwatora(new DziennikZdarzen(logi)); // dodanie Obserwatora w klasie swiat
swiat.getZrodloZdarzen().dodajObserwatora(new KonsolaZdarzen()); // dodanie drugiego obserwatora do logowania w konsoli

// Organizmy powiadamiają zajście zdarzeń 
protected void zglos(Zdarzenie zdarzenie) {
	swiat.getZrodloZdarzen().powiadom(zdarzenie);
}

// Rozesłanie zdarzeń 
public void powiadom(Zdarzenie zdarzenie) {
	for (ObserwatorZdarzen obserwator : List.copyOf(obserwatorzy))
		obserwator.zaszloZdarzenie(zdarzenie);
}

// Nowa logika logowania w jednym miejscu opisująca tekst logów
public class DziennikZdarzen implements ObserwatorZdarzen {

	@Override
	public void zaszloZdarzenie(Zdarzenie zdarzenie) {
		wpisy.add(opisz(zdarzenie));
	}

	public static String opisz(Zdarzenie z) {
		String sprawca = z.sprawca();
		String gdzieSprawca = wspolrzedne(z.miejsceSprawcy());
		String cel = z.cel();
		String gdzieCel = wspolrzedne(z.miejsceCelu());
		return switch (z.typ()) {
			case ODBICIE_ATAKU -> cel + " (" + gdzieCel + ") odbija atak " + sprawca + "(" + gdzieSprawca + ")";
			case WYGRANA_WALKA -> sprawca + " (" + gdzieSprawca + ") atakuje " + cel + " (" + gdzieCel + ") i wygrywa";
			case PRZEGRANA_WALKA -> sprawca + " (" + gdzieSprawca + ") atakuje " + cel + " (" + gdzieCel + ") i od niego ginie";
			case ROZMNOZENIE -> sprawca + " (" + gdzieSprawca + ") rozmnozyl sie";
			case UCIECZKA -> sprawca + " uciekla na (" + gdzieSprawca + ") przed " + cel + " z (" + gdzieCel + ")";
			case ROZSIANIE -> sprawca + " rozsiewa sie z (" + gdzieSprawca + ") na (" + gdzieCel + ")";
			case ZABICIE -> sprawca + " (" + gdzieSprawca + ") zabija " + cel + " (" + gdzieCel + ")";
		};
	}
}

public void akcja()  {
	...
	zglos(Zdarzenie.naPole(TypZdarzenia.ROZSIANIE, this, new Pole(nowapoz_x, nowapoz_y))); // NOWE WYWOŁANIE W METODZIE AKCJA U ORGANIZMÓW
	...
}

```

**Ocena rezultatu.** [Korzyści, koszty i ograniczenia. Czy wzorzec nie jest tu przerostem formy? Co by się musiało zmienić w wymaganiach, żeby się opłacał / przestał opłacać?]
- Logika symulacji gry nie zajmuje się już logiką logowania.
- Logi są teraz dodatkowo wypisywane na konsole, co we wcześniejszej wersji zostało zakomentowane na potrzeby oddawania projektu.
- Cały format logów w jednej metodzie. 
- Troche przerost formy nad treścią, ale gdyby było jeszcze np. wypisywanie statystyk i potrzeba by była rejestracji większej liczby obserwatorów znacząco by to odchudziło logikę w klasach organizmów. - Dodatkowe 6 małych plików

### 4.3. Refaktoryzacja nr 3: Builder do tworzenia organizmow przy wczytaniu z pliku 

**Wzorzec:** Builder
**Miejsce w kodzie:** dodatkowe konstruktory w organizmach do wczytu z pliku, zamiast tego klasa BudowniczyOrganizmu i interfejs FabrykaOrganizmu

**Problem.** 
- Długa lista parametrów przy tworzeniu obiektów az do 10 parametrów, gdy przez przypadek zamieni się ich kolejność to może dojść do trudnych do znalezienia bugów, bo w wywołaniu nie widać dokładnie, czy odpowiedni parametr jest wstawiony w odpowiednie miejsce.
- Duplikacja tego samego konstruktora dla każdego z organizmów.

**Uzasadnienie wyboru.** [Dlaczego ten wzorzec? Jakie alternatywy rozważałeś(-aś) (inny wzorzec, prostsze rozwiązanie bez wzorca) i dlaczego odrzuciłeś(-aś)?]

- Builder pozwala zastąpić tą długą listę parametrów podawaniem ich z nazwanymi krokami np. .sila(12).wiek(3), więc ciężko o pomyłkę kolejności.
- Przy tej implementacji builder korzysta z zwykłego konstruktorem gatunku np. Wilk::new, więc stałe zawsze są poprawne (jak np. nazwa oznaczenie na planszy). A faktycznie ustawiane są dane które się zmieniły przy ostatnim zapisie gry, jak położenie, wiek, siła.
- BudowniczyOrganizmu obsługuje wszystkie gatunki, a kazdy z nich ma metode budowniczy().

Alternatywy:
- Osobne Buildery w każdej klasie organizmu - znowu duplikacja kodu, a tak to musiał jedynie dla człowieka powstać jeden osobny ponieważ ma dodatkowy parametr przy tworzeniu z pliku.
- Ustawianie publicznymi setterami - dużo linii kodu zajęło by ustawienie tylu parametrów setteramii i można je by było nadużywać nie tylko przy tworzeniu obiektu.

**Kod przed:**
```java 
// i tak dla 11 gatunków
public Wilk(int polx, int poly, int sila, int inicjatywa, char ozn, int wiek, String nazwa, Swiat swiat, boolean zyje) {
	super(polx, poly, sila, inicjatywa, ozn, wiek, nazwa, swiat, zyje);
}

//wywołanie kontruktorów przy tworzeniu 
if (nazwa.equals("Czlowiek")) { 
	int ile_jeszcze_mocy = Integer.parseInt(dane[7]);
	organizmy.add(new Czlowiek(x, y, sila, inicjatywa, oznaczenie, wiek, nazwa, this, true, ile_jeszcze_mocy));
}
else if (nazwa.equals("Wilk"))
	organizmy.add(new Wilk(x, y, sila, inicjatywa, oznaczenie, wiek, nazwa, this, true));
else if (nazwa.equals("Owca"))
	organizmy.add(new Owca(x, y, sila, inicjatywa, oznaczenie, wiek, nazwa, this, true));
...
```

**Struktura rozwiązania.** [Opisz role wzorca w Twoim kodzie, np. „Context = `OrderService`, Strategy = `DiscountPolicy`, ConcreteStrategy = `StudentDiscount`, `VipDiscount`”. Dołącz diagram klas.]
- Na diagramie przedstawiono tylko ikilka organizmow, ale wszystkie ogólnie korzystają z metody budowniczego
- Builder - BudowniczyOrganizmu  z metodami ustawiającymi odpowiednie pola 
- ConcreteBuilder - dla człowieka dodatkowo ponieważ ustawia jeszcze parametr związany z mocą człowieka. 
- Wykorzystywany w - Swiat.wczytZPliku

```mermaid
classDiagram
    class BudowniczyOrganizmu~T~ {
        -fabryka : FabrykaOrganizmu~T~
        -x, y : int
        -swiat : Swiat
        -sila, inicjatywa, wiek : Integer
        -zyje : boolean
        +polozenie(int, int) BudowniczyOrganizmu~T~
        +swiat(Swiat) BudowniczyOrganizmu~T~
        +sila(int) BudowniczyOrganizmu~T~
        +inicjatywa(int) BudowniczyOrganizmu~T~
        +wiek(int) BudowniczyOrganizmu~T~
        +zyje(boolean) BudowniczyOrganizmu~T~
        +zbuduj() T
    }
    class FabrykaOrganizmu~T~ {
        <<interface>>
        +utworz(int, int, Swiat) T
    }
    class Wilk {
        +budowniczy()$ BudowniczyOrganizmu~Wilk~
    }
    class Owca {
        +budowniczy()$ BudowniczyOrganizmu~Owca~
    }
    class Trawa {
        +budowniczy()$ BudowniczyOrganizmu~Trawa~
    }
    class Guarana {
        +budowniczy()$ BudowniczyOrganizmu~Guarana~
    }
    class Swiat {
        +wczytZPliku()
    }
    BudowniczyOrganizmu --> FabrykaOrganizmu : fabryka
    Wilk ..> BudowniczyOrganizmu : tworzy
    Owca ..> BudowniczyOrganizmu : tworzy
    Trawa ..> BudowniczyOrganizmu : tworzy
    Guarana ..> BudowniczyOrganizmu : tworzy
    Swiat ..> BudowniczyOrganizmu : uzywa
```

**Kod po:**
```java 
public interface FabrykaOrganizmu<T extends Organizm> {
	T utworz(int x, int y, Swiat swiat);
}

public class BudowniczyOrganizmu<T extends Organizm> {
	private final FabrykaOrganizmu<T> fabryka;
	private int x;
	private int y;
	private Swiat swiat;
	private Integer sila;
	private Integer inicjatywa;
	private Integer wiek;
	private boolean zyje = true;

	public BudowniczyOrganizmu(FabrykaOrganizmu<T> fabryka) {
		this.fabryka = fabryka;
	}

	public BudowniczyOrganizmu<T> polozenie(int x, int y) {
		this.x = x;
		this.y = y;
		return this;
	}

	public BudowniczyOrganizmu<T> swiat(Swiat swiat) {
		this.swiat = swiat;
		return this;
	}

	public BudowniczyOrganizmu<T> sila(int sila) {
		this.sila = sila;
		return this;
	}

	public BudowniczyOrganizmu<T> inicjatywa(int inicjatywa) {
		this.inicjatywa = inicjatywa;
		return this;
	}

	public BudowniczyOrganizmu<T> wiek(int wiek) {
		this.wiek = wiek;
		return this;
	}

	public BudowniczyOrganizmu<T> zyje(boolean zyje) {
		this.zyje = zyje;
		return this;
	}

	public T zbuduj() {
		T organizm = fabryka.utworz(x, y, swiat);
		if (sila != null)
			organizm.sila = sila;
		if (inicjatywa != null)
			organizm.inicjatywa = inicjatywa;
		if (wiek != null)
			organizm.wiek = wiek;
		organizm.zyje = zyje;
		uzupelnij(organizm);
		return organizm;
	}

	protected void uzupelnij(T organizm) {
	}
}

// konkretny builder dla czlowieka 
public static class Budowniczy extends BudowniczyOrganizmu<Czlowiek> {
	private int ileJeszczeMocy;
	public Budowniczy ileJeszczeMocy(int ileJeszczeMocy) { this.ileJeszczeMocy = ileJeszczeMocy; return this; }
	@Override
	protected void uzupelnij(Czlowiek czlowiek) { czlowiek.ile_jeszcze_mocy = ileJeszczeMocy; }
}


//budowniczy w klasach gatunków, jedynie dla człowieka musi być dodany jeszcze jeden parametr przy budowaniu
public static BudowniczyOrganizmu<Wilk> budowniczy() {
	return new BudowniczyOrganizmu<>(Wilk::new);
}

//stworzenie obiektu z odpowiednim budowniczym
BudowniczyOrganizmu<? extends Organizm> budowniczy;
if (nazwa.equals("Czlowiek"))
	budowniczy = Czlowiek.budowniczy().ileJeszczeMocy(Integer.parseInt(dane[7]));
else if (nazwa.equals("Wilk"))
	budowniczy = Wilk.budowniczy();
// ...
else
	continue;
organizmy.add(budowniczy.polozenie(x, y).swiat(this).wiek(wiek).sila(sila).inicjatywa(inicjatywa).zbuduj());

```

**Ocena rezultatu.** [Korzyści, koszty i ograniczenia. Czy wzorzec nie jest tu przerostem formy? Co by się musiało zmienić w wymaganiach, żeby się opłacał / przestał opłacać?]


## 5. Weryfikacja zachowania

[Jak wykazałeś(-aś), że refaktoryzacja nie zmieniła działania programu?]
- Puszczanie testow jednostkowych po wykonaniu kazdego z punktów 3.1, 3.2 itp.
- Uruchomienie aplikacji i przeklikanie powiązanych przypadkow testowych i wizualne sprawdzenie + sprawdzenie w logach ktore wyrzuca aplikacja.

| Przypadek | Sposób weryfikacji (testy jednostkowe, testy charakteryzujące, uruchomienie scenariusza, porównanie wyjścia) | Wynik |
|-----------|---------------------------------------------------------------------------------------------------------------|-------|
| 3.1 | Stworzone przez AI testu jednostkowe ktore zostaly zweryfikowane, wszystkie przechodzą. Uruchamiana była symulacja gry i sprawdzane było poszczególne zachowanie organizmów oraz czy logi odpowiadając tym zdarzeniom.  | testy przechodzą brak zmian wizualnych  |
| 3.2 | | |
| 4.1 | Stworzone przez AI testu jednostkowe ktore zostaly zweryfikowane, wszystkie przechodzą. Uruchamiana była symulacja gry i sprawdzane było poszczególne zachowanie organizmów oraz czy logi odpowiadając tym zdarzeniom. | testy przechodzą brak zmian wizualnych |
| 4.2 | Stworzone przez AI testu jednostkowe ktore zostaly zweryfikowane, wszystkie przechodzą. Uruchamiana była symulacja gry i sprawdzane było poszczególne zachowanie organizmów oraz czy logi odpowiadając tym zdarzeniom. | testy przechodzą, logi w konsoli odpowiadają wyświetlanym w aplikacji|
| 4.3 | Stworzone przez AI testu jednostkowe ktore zostaly zweryfikowane, wszystkie przechodzą. Uruchamiana była symulacja gry i sprawdzane było poszczególne zachowanie organizmów oraz czy logi odpowiadając tym zdarzeniom. | testy przechodzą, obiekty są odpowiednio tworzone przy wczytaniu z plików |

[Opcjonalnie: metryki przed/po (liczba linii metody, złożoność cyklomatyczna, liczba zależności itp.).]

## 6. Użycie narzędzi AI (jeśli dotyczy)

[Do czego użyto AI (np. wyszukiwanie zapachów, propozycje refaktoryzacji, generowanie testów), jak zweryfikowano wyniki, co zostało odrzucone lub poprawione i dlaczego. Jeśli nie używano, napisz „nie dotyczy”.]

- Wyszukano przykladowe code smelle, a potem wybrałem odpowiednie, jakie faktycznie uznałem za problematyczne. 
- Generowanie testów jednostkowych, reorganizacja plików, które wcześniej były w jednym folderze, dodanie mavena. - części które nie były przedmiotem projektu, ale umożliwiły jego testowanie automatyczne do punktu 5. i polepszyły strukturę. Należało sprawdzić, czy faktycznie testy są ok i zmiana w strukturze nic nie popsuła.
- Pomoc w generowaniu wykresów marmaid, aby uwidocznić zmiany, jakie zostały wprowadzone przez zmiany w kodzie, ale musiały zostać poprawione i zmienione, gdy nie odpowiadały faktycznemu stanowiw kodzie.

## 7. Wnioski

- Czego nauczyła Cię ta refaktoryzacja?
- Które zmiany były najbardziej opłacalne, a które okazały się zbędne lub kosztowne?
- Czego świadomie nie zmieniasz i dlaczego?
- Co byś zrobił(-a) inaczej, projektując ten system od początku?
