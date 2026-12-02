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
| Technologie i język | Java Swing |
| Rozmiar (ok. liczba klas / linii) | ok 1500 linii 17 klas|
| Repozytorium / źródło kodu | https://github.com/bartilyska/OOPinJava |
| Twoja rola i wkład | Zrobienie całego projektu |
| Wersja kodu poddana analizie (commit / tag) | commit b0d5054 z 23 grudnia 2024 |

Na planszy przemieszczają się organizmy, co symuluje wirtualny świat. Rozgrywka gry ma przebieg turowy, w każdej turze gracz porusza się człowiekiem, a inne organizmy przemieszczają się wedle reguł z instrukcji z przedmiotu programowania obiektowego.

## 2. Przegląd zapachów kodu (opcjonalnie, krótko)

| # | Miejsce w kodzie (klasa / metoda) | Zapach / problem | Powiązana zasada lub wzorzec | Naprawiam? (tak / nie, dlaczego) |
|---|------------------------------------|------------------|-------------------------------|----------------------------------|
| 1 | klasa Swiat | Jest to god klasa, która odpowiada za całą logikę symulacji, GUI, odbiór eventów z klawiatury, zapis i odczyt do pliku oraz wypisywanie logów na GUI oraz dodawanie organizmów po kliknięciu | Single Responsibility Principle | Zdecydowanie trzeba naprawić, rozbijając na poszczególne klasy, zeby nie byla ta klasa tak duza i nie odpowiadała za tyle funkcjonalności|
| 2 | metody z klasy Swiat wczytZPliku, actionPerformed, dodajOrganizmNaWidocznaPlansze| Powtarzają liczbę gatunków i wykorzystują switch lub ify żeby wykonać dla nich odpowiednią akcję, więc pojawienie się nowego gatunku w aplikacji wymagałoby wielu zmian w tych częściach kodu | Open Closed Principle  | Nie - wybrane zostałe inne zasady SOLID do refactoryzacji (patrząc po zrobieniu projektu to przy okazji realizacji SRP częsciowo metody te zostały zrefactorowane przy przeniesieniu do innych klas) |
| 3 | metoda akcja dla zwierząt jak lis zolw antylopa | Ten sam  kod jest zduplikowany w wielu miejscach oraz logika jak sprawdzanie granic planszy, a różnice w roznych klasa nie są wielkie | Strategy | Tak, bo ta sama logika powinna byc wyodrebniona, by nie była powtarzana w każdej dodawanej nowej klasie.|
| 4 | Konstruktory wczytujące do nawet 10 parametrów | Bardzo długa lista parametrów, że można się pomylić wpisując je w odpowiedniej kolejności | Builder | Tak, aby ułatwić tworzenie obiektów |
| 5 | Swiat.keyPressed kierunek == "gora" i inne,  | kierunek powinien nie być zapisywany jako string | Command lub zamiana na typ enum | Nie, ponieważ nie jest to tak ważne jak refaktor klasy świat i innych wybranych funkcjonalności|
| 6 | Organizm : czyMozeUciec, czyOdbilAtak, Ucieczka| Rośliny i inne organizmy dziedziczą te metody które domyślnie zwracają false lub nic nie robią, a powinny nie być wcale dla nich dostępne| ISP - tylko że to akurat klasy abstrakcyjne, a nie interfejsy| Tak, ponieważ nie powinna być wymuszana zależność od metod które nie są używane |
| 7 | cały projekt| usunięcie zbędnych komentarzy, które służyły do pomocy przy poprawianiu kodu z c++ na jave| - | Przy okazji warto będzie się ich pozbyć (ale te tłumaczące logikę zostaną) |
| 8 | cały projekt| mieszanka nazewnictwa po polsku i angielsku, czasem używany snake case i camelCase |  - | Raczej nie, chyba ze przy okazji |
| 9 | cały projekt | używanie magicznych liczb zamiast stałych|  - | Może w niektórych miejscach |
| 10 | metody organizmów i świata do logowania | logowanie powinno być we wspolnej logice za pomocą jakiegos wzorca projektowego a nie dla kazdego obiektu osobno | Observer  | Tak poniewaz to uspójni logowanie |
| 11 | struktura plikow | wszystkie klasy sa w jednym folderze a powinny byc odpowiednio wydzielone | -  | Tak, po utworzeniu większej liczby plików ciężko się odnaleźć  |
| 12 | formatowanie projektu  | wykorzystywany typ używania klamer np przy pętlach z dodatkowym endlinem   | -  | nie, aczkolwiek niektóre miejsca przy refaktoryzacji zostaną poprawione  |

- Ze względu że raport był tworzony w kolejności 3.1, 4.1, 4.2, 4.3, 3.2 niektóre fragmenty kodu mogły zostać w raporcie z poprzedniej zmiany, a potem kolejny punkt zmienił też częściowo ten fragment kodu.
## 3. Naruszenia zasad SOLID (min. 2)

### 3.1. Naruszenie nr 1: Rozbicie abstrakcyjnej klasy Organizm na drobniejsze interfejsy 

**Zasada:**  ISP 
**Miejsce w kodzie:** Organizm (metody kolizja, czyOdbilAtak, czyMozeUciec, ucieczka, efektPoZjedzeniu, rozmnazanie) zostaly usuniete na rzecz nowych interfejsow ktore implementują odpowiednie zwierzęta i rośliny Antylopa, Barszcz, Guarana, Wilcze Jagody i Zolw (EfektPoZjedzeniu, MozeUciec, OdbijaAtak), Roslina.kolizja, Zwierze.kolizja

**Opis problemu.** Klasa bazowa Organizm deklaruje metody z których korzystają tylko niektóre gatunki, a pozostałe dziedziczą je z pustymi implementacjami. Brakuje interfejsów , które przy okazji opiszą zdolności poszczególnych organizmów. Metody rozmnazanie i kolizja zostały przeniesione tylko do zwierząt, a na poszczególne dla wyżej wymienionych zwierząt stworzono interfejsy osobne i je w nich zaimplementowano.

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
2. Koszt to 3 male interfejsy.
3. Zysk gdy pojawialo by sie wiecej organizmow o tych zdolnosciach bo bardzo latwo je teraz wykorzystac.
4. Sprawdzanie typu zwierzęcia przez instanceof.

### 3.2. Naruszenie nr 2: SRP - podział klasy Swiat na drobniejsze

**Zasada:** SRP
**Miejsce w kodzie:** Klasa Swiat ( ok. 620 linii na początku), dodano dodatkowe 3 klasy wyodrębniające logike: OknoSwiata -GUI, SterowanieSwiata- obsluga klawiatury i kliknięć myszką na pola, PlikSwiata - zapis i odczyt z pliku stanu gry

**Opis problemu.** 
Klasa Swiat to był God Class i obslugiwał funkcjonalności, które powinny być rozdzielone na więcej klas: 
- obsługa GUI - tworzenie Framea i jego stylowanie
- obsluga myszki i klawiatury
- symulacja rund
- wczyt z i do pliku
Dodatkowo odbywala się w nim logika tworząca plansze, losująca organizmy startowe i to jeszcze w konstruktorze ( co nalezalo wyodrebnic do osobnej metody), a organizmy dostawaly referencje do calej klasy swiat razem z zawartym w niej GUI.

**Kod przed:**
```java
//tak na prawde cala klasa Swiat z wszystkimi metodami

public class Swiat implements ActionListener, KeyListener {
	private ArrayList<ArrayList<Character>> plansza;   // symulacja
	private ArrayList<Organizm> organizmy;
	private ArrayList<String> logi;                    
	private JFrame frame = new JFrame(...);             // GUI
	private JButton[][] pola;
	...
	public Swiat(int x, int y) { //losowanie organizmow tworzenie mapy (konstruktor na 100 linii)
	}
	public void wykonajTure() { ... }                   // symulacja
	public void aktualizujFrame() { ... }               // GUI
	public void zapiszDoPliku() {                       // zapis do pliku
	}
	public void wczytZPliku() { ... }                   // odczyt z pliku
	public void keyPressed(KeyEvent e) { ... }          // sterowanie przez klawiature
	public void actionPerformed(ActionEvent e) { ... }  // sterowanie po kliknieciu myszka
}
```

**Refaktoryzacja.** [Jakie kroki wykonałeś(-aś): wydzielenie klasy / interfejsu, odwrócenie zależności itd. Jeśli stosowałeś(-aś) nazwane refaktoryzacje (Extract Class, Extract Interface, Replace Conditional with Polymorphism…), podaj je.]
- Wydzielenie 3 nowych klas według podziału do zmian (Jeśli zmieni się coś w danym aspekcie projektu wystarczy edytować daną klasę): OknoSwiata - GUI SterowanieSwiata - obsluga dzialan uzytkownika PlikSwiata - obsluga wpisu i odczytu z pliku, a w klasie Swiat pozostawienie logiki do obslugi tur (Extract Class)
- Extract Method - pozbycie sie 100 liniowego konstruktora klasy Swiat przez wyodrebnienie metody na tworzenie planszy i losowanie organizmow.
- Przyciski otrzymały lambdy wywołujące konkretne metody sterowania, przez co zniknęła podwójna pętla szukająca który przycisk został wciśnięty.
- Niektóre fragmenty kodu, które były przenoszone do oddzielnych klas w trakcie naprawy SRP były już wcześniej edytowane (np. przez Observera przy liście logów, czy Buildera), w tamtych punktach zmieniało się działanie, a w tym punkcie fragmenty są przenoszone do osobnych klas.

**Kod po:**

```java 

// wywolanie z main
Swiat swiat = new Swiat(rozmiar_x, rozmiar_y);
swiat.zaludnijLosowo(); // juz przeniesiono z konstruktora swiata
OknoSwiata okno = new OknoSwiata(swiat); // osobna klasa z GUI
swiat.wykonajTure(); // dalej logika tur...
swiat.aktualizujPlansze();
okno.odswiez();

public class OknoSwiata // klasa z GUI
{
	private final Swiat swiat;
	private final SterowanieSwiata sterowanie;
	private ArrayList<String> logi = new ArrayList<>();

	private JFrame frame = new JFrame("Bartosz Lyskanowski 198051");
	private JPanel mapa = new JPanel();
	private JPanel zdarzenia = new JPanel();
	private JTextArea logi_plansza = new JTextArea();
	private JPanel panel_na_sterowanie = new JPanel();
	private JButton[][] pola;
	private JButton[] guziki_sterowania;

	...// tworzenie frame'a odpowiednie dzialanie guzików, miejsca na logi, ustawianie kolorów i layoutu strony itp. (Nie warto było dalej rozbijać lepiej żeby niewielkie GUI było razem w jednej klasie niż rozbite na tą skale projektu.)
}

public class SterowanieSwiata implements KeyListener
{
	private final Swiat swiat;
	private final OknoSwiata okno;

	public SterowanieSwiata(Swiat swiat, OknoSwiata okno)
	{
		this.swiat = swiat;
		this.okno = okno;
	}
	@Override
	public void keyTyped(KeyEvent e)
	{
	}
	@Override
	public void keyPressed(KeyEvent e)  // obsluga klawiatury
	{
	...
	}
	@Override
	public void keyReleased(KeyEvent e)
	{
	}
	public void uzyjMocy() //sterowanie mocą 
	{
		if(swiat.getCooldownMoc()==0)
		{
			swiat.setCooldownMoc(10);
			okno.aktualizujPrzyciskMocy();
		}
	}
	public void zapiszDoPliku() //zlec zapis
	{ ...
	}
	public void wczytZPliku() //zlec wczyt 
	{...
	}
	public void kliknietoPole(int x, int y) // obsluga logiki po kliknieciu guzika
	{
	    ....
		String[] wybor = {"Wilk", "Owca", "Lis", "Zolw", "Antylopa", "Trawa", "Mlecz", "Guarana", "WilczeJagody", "BarszczSosnowskiego"};
		int opcja = JOptionPane.showOptionDialog (null, "Co wstawic", "Dodaj organizm:",
				JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, wybor, wybor[0]);
		...
		switch(opcja)
		{
			...
		}
		...
	}
}

public final class PlikSwiata // logika wczytu i zapisu do pliku 
{
	private PlikSwiata()
	{
	}
	public static void zapisz(Swiat swiat, PrintWriter zapis)
	{
		zapis.println(swiat.getRozmiar_x()+" "+swiat.getRozmiar_y()+" "+swiat.getCooldownMoc());
		for (Organizm org : swiat.getOrganizmy())
		{
			String linia = org.getNazwa() + " " + org.getPolozenie_x() + " " + org.getPolozenie_y() + " " +
					org.getWiek() + " " + org.getSila() + " " + org.getInicjatywa() + " " + org.getOznacznie();
			if (org instanceof Czlowiek czlowiek)
				linia += " " + czlowiek.getIleJeszczeMocy();
			zapis.println(linia);
		}
	}
	public static void wczytaj(Swiat swiat, BufferedReader wczyt) throws IOException
	{
		String[] rozbicie = wczyt.readLine().split(" ");
		int rozmiar_x = Integer.parseInt(rozbicie[0]);
		int rozmiar_y = Integer.parseInt(rozbicie[1]);
		int cooldown_mocy = Integer.parseInt(rozbicie[2]);
		swiat.wyczysc(rozmiar_x, rozmiar_y, cooldown_mocy);
		String linia;
		while ((linia = wczyt.readLine()) != null)
		{
		  ...
		}
		swiat.aktualizujPlansze();
	}
}

// Klasa Swiat odpowiada teraz za obsluge przygotowanie obiektow i logiki tur
```

**Diagram klas przed / po** *(UML lub szkic – polecane)*:

Szkic po zmianie, wczesniej wszystko bylo w klasie Swiat. Poglądowy diagram nie zawiera wszystkich metod getterow/setterów mniej waznych itp.

```mermaid
classDiagram
    class Swiat {
        -plansza
        -organizmy : List~Organizm~
        -zrodloZdarzen : ZrodloZdarzen
        +zaludnijLosowo()
        +wyczysc(int, int, int)
        +wykonajTure()
        +aktualizujPlansze()
        +getOrganizmy() List~Organizm~
        +getOznaczenie(int, int) char
    }
    class OknoSwiata {
        -swiat : Swiat
        -logi : List~String~
        -frame : JFrame
        -pola : JButton[][]
        +odswiez()
        +poWczytaniu()
        +dodajOrganizmNaWidocznaPlansze(Organizm)
        +aktualizujPrzyciskMocy()
        +dodajLog(String)
    }
    class SterowanieSwiata {
        -swiat : Swiat
        -okno : OknoSwiata
        +keyPressed(KeyEvent)
        +uzyjMocy()
        +zapiszDoPliku()
        +wczytZPliku()
        +kliknietoPole(int, int)
    }
    class KeyListener {
        <<interface>>
    }
    class PlikSwiata {
        +zapisz(Swiat, PrintWriter)$
        +wczytaj(Swiat, BufferedReader)$
    }
    class MojSwiat {
        +main(String[])$
    }
    OknoSwiata --> Swiat : wyswietla
    OknoSwiata --> SterowanieSwiata : przekazuje zdarzenia
    SterowanieSwiata ..|> KeyListener
    SterowanieSwiata --> Swiat : wysyła akcje uzytkownika
    SterowanieSwiata --> OknoSwiata : przerysowuje po ruchu
    SterowanieSwiata ..> PlikSwiata : zapis / odczyt
    PlikSwiata ..> Swiat : przesyla odczytane dane
    MojSwiat ..> Swiat : tworzy
    MojSwiat ..> OknoSwiata : tworzy
```

**Ocena rezultatu.** [Co się poprawiło? Jaki jest koszt (więcej klas, większa złożoność)? Czy pojawiły się nowe problemy?]

- Klasa Swiat zmalała o 400 linii i nie importuje juz elementów graficznych ze Swinga (została głównie obsluga tur, gettery, settery)
- Swiat nie jest juz zalezny od okna z GUI.
- 3 nowe klasy, na pewno latwiej jednak jest sie w nich odnalezc niz wielkim pliku z wszystkim
- Dodano kilka metod publicznych do Swiat zeby pozostale klasy mogly pobierac odpowiednie dane z logiki swiata.
- Mozliwe by było jeszcze większe rozbicie na osobne klasy, lecz przy tej skali projektu byłby to przerost formy, a raczej wystarczy ze klasa ma miec powod do zmiany przy zmianie faktycznie danej funkcjonalnosci (w tym przypadku zmiany np ogólnie GUI), nie ma sensu raczej rozbijać całego gui na jeszcze mniejsze komponenty z drobniejszych klas.

## 4. Refaktoryzacje ze wzorcami projektowymi (min. 2)

### 4.1. Refaktoryzacja nr 1: Użycie strategii zamiast powtarzać logikę w metodzie akcji

**Wzorzec:** Strategy
**Miejsce w kodzie:** Metody akcja u zwierząt Zwierze.akcja(), Lis/Zolw/Antylopa.akcja() zostaly zastapione przez podanie strategii ruchu i wykonanie tej logiki w wydzielonych klasach Ruchu.

**Problem.**  Cztery klasy miały własną metode akcja() z prawie identyczną pętlą. Gatunki różniły się tylko tym, jak wybierają pole docelowe o ile pól i w jaki sposób się poruszają. Sterowanie było nieczytelne, powielało tablice z ruchami, a przy nowym organizmie trzeba by było znowu mu implementować to zachowanie, a tak to zostało one wyodrębnione.

**Uzasadnienie wyboru.** Różnica dotyczy jedynie wyboru pola, a reszta zachowania jest wspólna, do tego zachowania najlepiej pasuje  Strategy. Rozważano template method, który też powinien usunąć duplikację , ale podklasy muszą implementować metody abstrakcyjne i mógłby być problem z nadpisywaniem parametrów. Prosta tablica przesunięć bez wykorzystania żadnego wzorca, nie obsłużyłaby sytuacji z Żółwiem i Lisem, które inaczej niż antylopa definiują ruch, więc nie rozwiązałaby w pełni problemu. Problemem tego rozwiązania jest to że klasa Człowiek dalej ma swoją osobną logikę, ponieważ człowiek sterowany jest za pomocą klawiatury.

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
-  Zwierze – przechowuje strategię (domyślnie jest to ruch losowy, ale w bloku inicjalizacyjnym Zolwia Lisa i Antylopy są ustawiane odpowiednie strategie specjalnych ruchów ), w akcja() jest od razu podane pole od strategii ruchu i dalej już jest zwykła obsługa czy coś stoi na tym polu itp.
- Lis, Zolw, Antylopa  zamiast metody akcja() wybierają strategie poruszania, więc zamiast wielu linii jest tylko jedna.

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

public Lis(int polx, int poly, int sila, int inicjatywa, char ozn, int wiek, String nazwa, Swiat swiat,boolean zyje) { // fragment  z dużą liczbą parametrów w konstruktorze potem naprawił builder dodatkowo
        super(polx, poly, sila, inicjatywa,ozn, wiek, nazwa, swiat,zyje);
    }
	{
		setStrategiaRuchu(new RuchOstrozny()); // Tyle wystarczy by podać odpowiednią strategie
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
- 5 nowych plikow, kazdy rodzaj ruchu to teraz oddzielna klasa, w tym interfejs i pomocnicza logika dla osobnych pól w klasie Pole
- Zaczął się robić problem z organizacją plików, więc trzeba uporządkować je w odpowiednie foldery.
- Raczej nie jest to przerost formy, szczególnie gdyby było więcej zwierząt z podobnymi zdolnościami.

### 4.2. Refaktoryzacja nr 2: Wykorzystanie observera zeby zgłaszać dane zdarzenie i odpowiednio je logować na ekranie.

**Wzorzec:** Observer
**Miejsce w kodzie:** Wywolania metod z tworzenia logów miedzy innymi Zwierze.utworzLog, Roslina.utworzLogAtak, Roslina.utworzLogRozsianie i w organizmach ktore wywolywaly te metody. Trzeba było się ich pozbyć i wyodbrębnić logike logowania do komponentu ze zdarzeniami, teraz za cały tekst logów odpowiada jedynie klasie DziennikZdarzen i nigdzie indziej, a wyswietlany tekst zależy od zdarzenia, które zostało zgłoszone.

**Problem.** [Jaką trudność w kodzie rozwiązuje wzorzec? Powiąż z zapachem lub zasadą.]

- Wymieszanie odpowiedzialności metod, zarazem zachodziła jakaś akcja i w niej specyfikowano wywołanie konkretnego logu. 
- Tworzenie logu powtarzało się w wielu klasach i mogło prowadzić do nieścisłości, gdyż powtarzał się ten sam schemat sklejania tekstu logu.
- Kazdy log trafial do listy logi i dodanie nowego odbiorcy (np statystyki, zapis historii) wymagałoby zmian w klasie Swiat i poszczegolnych organizmach.

**Uzasadnienie wyboru.** [Dlaczego ten wzorzec? Jakie alternatywy rozważałeś(-aś) (inny wzorzec, prostsze rozwiązanie bez wzorca) i dlaczego odrzuciłeś(-aś)?]
- Organizmy nie powinny musiec wiedziec nic o logowaniu, tylko powinny zgłaszać zdarzenia jakie występują.
- Dzięki wzorcowi cała logika tworzenia logów jest w jednej klasie DziennikZdarzen w metodzie opisz. 

- Alternatywa: Utworzenie Helper klasy do logowania i do niej wrzucenie tych metod logowania i wywołanie odpowiedniej przez LogHelper.metodaLogowania() , co pozwoliło by pozbyć się duplikacji kodu, ale przy większej liczbie zdarzeń powstałoby tam dużo metod logowania, trzeba byłoby pamiętać nazwy tych metod i za każdym razem szukać tej odpowiedniej, a w przypadku tego rozwiązania wystarczy podanie typu  zdarzenia i logika jest odpowiednio wykonywana. Nowy odbiorca dalej wymagałby zmian w kodzie organizmów i/lub helpera.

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
- Observer - interfejs ObserwatorZdarzen z metoda zaszloZdarzenie
- ConcreteObserver - DziennikZdarzen do wypisywania logów na GUI
- ConcreteObserver - KonsolaZdarzen do wypisywania logów do konsoli 
- Dane zdarzenia - rekord  Zdarzenie z typem zdarzenia
- Nadawcy - organizmy przez metode zglos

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

zrodloZdarzen.dodajObserwatora(new DziennikZdarzen(logi)); // dodanie Obserwatora do GUI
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
- Troche przerost formy nad treścią, ale gdyby było jeszcze np. wypisywanie statystyk i potrzeba by była rejestracji większej liczby obserwatorów znacząco by to odchudziło logikę w klasach organizmów. 
- Dodatkowe 6 niewielkich plików

### 4.3. Refaktoryzacja nr 3: Builder do tworzenia organizmow przy wczytaniu z pliku 

**Wzorzec:** Builder
**Miejsce w kodzie:** dodatkowe konstruktory w organizmach do wczytu z pliku, zamiast tego klasa BudowniczyOrganizmu i interfejs FabrykaOrganizmu

**Problem.** 
- Długa lista parametrów przy tworzeniu obiektów az do 10 parametrów, gdy przez przypadek zamieni się ich kolejność to może dojść do trudnych do znalezienia bugów, bo w wywołaniu nie widać dokładnie, czy odpowiedni parametr jest wstawiony w odpowiednie miejsce.
- Duplikacja tego samego konstruktora dla każdego z organizmów.

**Uzasadnienie wyboru.** [Dlaczego ten wzorzec? Jakie alternatywy rozważałeś(-aś) (inny wzorzec, prostsze rozwiązanie bez wzorca) i dlaczego odrzuciłeś(-aś)?]

- Builder pozwala zastąpić tą długą listę parametrów podawaniem ich z nazwanymi krokami np. .sila(12).wiek(3), więc ciężko o pomyłkę kolejności.
- Przy tej implementacji builder korzysta ze zwykłego konstruktora gatunku np. Wilk::new, więc stałe zawsze są poprawne (jak np. nazwa oznaczenie na planszy). A faktycznie ustawiane są dane które się zmieniły przy ostatnim zapisie gry, jak położenie, wiek, siła.
- BudowniczyOrganizmu obsługuje wszystkie gatunki, a kazdy z nich ma metode budowniczy().

Alternatywy:
- Osobne Buildery w każdej klasie organizmu - znowu duplikacja kodu, a tak to musiał jedynie dla człowieka powstać jeden osobny ponieważ ma dodatkowy parametr przy tworzeniu z pliku.
- Ustawianie publicznymi setterami - dużo linii kodu zajęło by ustawienie tylu parametrów setterami i można je by było nadużywać nie tylko przy tworzeniu obiektu.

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
- Na diagramie przedstawiono tylko kilka organizmow, ale wszystkie ogólnie korzystają z metody budowniczego
- Builder - BudowniczyOrganizmu  z metodami ustawiającymi odpowiednie pola 
- ConcreteBuilder - dla człowieka dodatkowo ponieważ ustawia jeszcze parametr związany z mocą człowieka. 
- Wykorzystywany w - Swiat.wczytZPliku

Schemat jest nieco nieaktualny, ponieważ późniejszy refaktor 3.2 rozbił klasę świat na drobniejsze, ale logika buildera jest zachowana na tym schemacie.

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
	public Budowniczy()
		{
			super(Czlowiek::new);
		}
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

**Ocena rezultatu.** 
- Zniknęło kilkanaście długich konstruktorów w zamian za logikę budowania
- Teraz dzięki wykorzystaniu zwykłego konstruktora przekazanego jako np. Wilk::new z którego korzysta budowniczy zmniejszono również potencjał na błędy przy inicjalizacji parametrów i dodatkowo widać czy dokładnie jest ustawiany dany parametr, który chcemy.
- 2 nowe pliki i konkretny builder dla człowieka ze względu że ma jeden parametr więcej do ustawienia
- Dla tak wielu ustawianych parametrów jest to przydatne rozwiązanie i na pewno ułatwiałby tworzenie tych obiektów w innych miejscach kodu, jakby nastąpiła potrzeba.
- Ograniczeniem jest tworzenie konkretnych budowniczych w przypadku gdyby pojawiło się więcej organizmów z niestandardową listą parametrów, wtedy trzeba dołożyć dodatkowo więcej na utrzymanie tego wzorca. (bez wzorca i tak nie obejdzie się wtedy bez nowego konstruktora)

## 5. Weryfikacja zachowania

[Jak wykazałeś(-aś), że refaktoryzacja nie zmieniła działania programu?]
- Puszczanie testow jednostkowych po wykonaniu kazdego z punktów 3.1, 3.2 itp.
- Uruchomienie aplikacji i przeklikanie powiązanych przypadkow testowych i wizualne sprawdzenie + sprawdzenie w logach ktore wyrzuca aplikacja.


| Przypadek | Sposób weryfikacji (testy jednostkowe, testy charakteryzujące, uruchomienie scenariusza, porównanie wyjścia) | Wynik |
|-----------|---------------------------------------------------------------------------------------------------------------|-------|
| 3.1 | Stworzone przez AI testy jednostkowe ktore zostaly zweryfikowane, wszystkie przechodzą. Uruchamiana była symulacja gry i sprawdzane było poszczególne zachowanie organizmów oraz czy logi odpowiadają tym zdarzeniom.  | testy przechodzą brak zmian wizualnych  |
| 3.2 | Dodano dodatkowo testy odczytu i zapisu z pliku. Uruchamiana była symulacja gry i sprawdzane było poszczególne zachowanie organizmów oraz czy logi odpowiadają tym zdarzeniom. | testy przechodzą - szczególne skupienie na poprawnej obsłudze klawiatury, wczytu i zapisu do pliku|
| 4.1 | Stworzone przez AI testy jednostkowe ktore zostaly zweryfikowane, wszystkie przechodzą. Uruchamiana była symulacja gry i sprawdzane było poszczególne zachowanie organizmów oraz czy logi odpowiadają tym zdarzeniom. | testy przechodzą brak zmian wizualnych |
| 4.2 | Stworzone przez AI testy jednostkowe ktore zostaly zweryfikowane, wszystkie przechodzą. Uruchamiana była symulacja gry i sprawdzane było poszczególne zachowanie organizmów oraz czy logi odpowiadają tym zdarzeniom. | testy przechodzą, logi w konsoli odpowiadają wyświetlanym w aplikacji|
| 4.3 | Dodano dodatkowo testy dla Buildera przy pomocy AI. Uruchamiana była symulacja gry i sprawdzane było poszczególne zachowanie organizmów oraz czy logi odpowiadają tym zdarzeniom. | testy przechodzą, obiekty są odpowiednio tworzone przy wczytaniu z plików |

[Opcjonalnie: metryki przed/po (liczba linii metody, złożoność cyklomatyczna, liczba zależności itp.).]

Liczba testów wyniosła 153 z czego wszystkie przechodzą po całym refactorze.
``` 

[INFO] Results:
[INFO] 
[INFO] Tests run: 153, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS

```

Liczba linii w klasie Swiat zmniejszyla sie z 615 -> 211.
Liczba klas wzrosła z 17 do 28, do tego 6 nowych interfejsów, 2 rekordy i 1 enum. -> refactor znacząco zwiększył liczbę plików.
Liczba linii kodu wynosi 1650 (policzone przez AI). -> liczba linii kodu zbytnio się nie zwiększyła w porównaniu z liczbą klas.
Doszło do projektu też 16 plików z testami, lecz one nie są liczone do tych statystyk, bo zostały stworzone tylko do weryfikacji działania kodu po refactorze.



## 6. Użycie narzędzi AI (jeśli dotyczy)

[Do czego użyto AI (np. wyszukiwanie zapachów, propozycje refaktoryzacji, generowanie testów), jak zweryfikowano wyniki, co zostało odrzucone lub poprawione i dlaczego. Jeśli nie używano, napisz „nie dotyczy”.]

- Wyszukano przykladowe code smelle, a potem wybrałem odpowiednie, jakie faktycznie uznałem za problematyczne. 
- Generowanie testów jednostkowych, reorganizacja plików, które wcześniej były w jednym folderze, dodanie mavena. - części które nie były przedmiotem projektu, ale umożliwiły jego testowanie automatyczne do punktu 5. i polepszyły strukturę. Należało sprawdzić, czy faktycznie testy są ok i zmiana w strukturze nic nie popsuła.
- Pomoc w generowaniu wykresów mermaid, aby uwidocznić zmiany, jakie zostały wprowadzone przez zmiany w kodzie, ale musiały zostać poprawione i zmienione, gdy nie odpowiadały faktycznemu stanowi w kodzie.
- Przejrzenie błędów w napisanym raporcie i pytania o metryki do punktu 5.

## 7. Wnioski

- Czego nauczyła Cię ta refaktoryzacja?

Zdecydowanie lepiej byłoby wcześniej dobrze zaprojektować system niż bawić się w refactor, w szczególności bardzo dużych klas ( w tym przypadku 600 ale mogłoby być więcej w większym projekcie). Drobne refactory są proste, ale duże są o wiele bardziej czasochlonne.

- Które zmiany były najbardziej opłacalne, a które okazały się zbędne lub kosztowne?

Wydaje się że najbardziej przydała się zmiana 3.2 zeby rozbić największą klase Swiat na kilka mniejszych, lecz była raczej najbardziej kosztowna i można byłoby ją jeszcze bardziej próbować refaktorować, w szczególności na poziomie metod w tych mniejszych klasach. Dodanie Buildera nie zmieniło raczej dużo, gdyż wykorzystywanie tych długich konstruktorów było i tak w jednej funkcji skupione, więc było by nie aż tak ciężko zlokalizować ten błąd. Zmiana taka jak w 3.1 polegająca na wprowadzeniu drobnych interfejsów na pewno znacząco wpływa na czytelność kodu kilku jego miejscach (chociaż może nie najważniejszych dla całości projektu), chociaż trzeba przy większych projektach pamiętać o istnieniu takich interfejsów

- Czego świadomie nie zmieniasz i dlaczego?

 Z czystości kodu to zostały pozostałości po sposobie pisania na 1 roku: długie klamry zamiast np od razu po pętli for, wiele magicznych liczb i używanie w niektórych miejscach stringów zamiast np. enumów. Dokładając nowy kod, lub przy okazji zmian warto jest to poprawiać, lecz w większej skali projektu osobne zmienianie takich rzeczy to może być troche strata czasu, a poza tym łatwo jest coś popsuć przy takich niepozornych zmianach lub coś przeoczyć, i zamiast odpowiedniego refaktoru mamy wtedy buga w kodzie. 

- Co byś zrobił(-a) inaczej, projektując ten system od początku?

Zdecydowanie dodanie mavena, podziału na package odpowiedniego i folderu z testami. Wcześniej tego nie było a to jednak ułatwia prace, gdy przybywa plików ( w trakcie tego refaktoru już wiele przybyło ) + testy zawsze zapewniają, że coś działa bez odpalania aplikacji za każdym razem. Jeśli chodzi o sam projekt klas to wydzielenie logiki z klasy Swiat, Organizmy jeszcze były całkiem nieźle wydzielone, jedynie logika wymagałaby używania takich jak użyte wzorce do pomocy w logowaniu, czy strategii, aby nie powtarzać dla każdego organizmu tych samych linii kodu. Warto chyba też zacząć prace od tworzenia/obmyślenia klas abstrakcyjnych i interfejsów, a potem ich wykorzystywanie, ponieważ sam diagram klas bez interfejsów kończy się bez takiej segregacji odpowiedniej.
