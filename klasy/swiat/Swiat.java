import java.util.*;

public class Swiat
{
	private ArrayList<ArrayList<Character>> plansza = new ArrayList<>();
	private ArrayList<Organizm> organizmy = new ArrayList<>();
	private ZrodloZdarzen zrodloZdarzen = new ZrodloZdarzen();
	private int rozmiar_x;
	private int rozmiar_y;
	private String kierunek_czlowieka;
	private int cooldown_mocy;

	public Swiat(int x,int y)
	{
		kierunek_czlowieka="";
		cooldown_mocy=0;
		utworzPustaPlansze(x, y);
	}
	private void utworzPustaPlansze(int x, int y)
	{
		rozmiar_x=x;
		rozmiar_y=y;
		plansza.clear();
		for (int i = 0; i < rozmiar_y; i++)
		{
			plansza.add(new ArrayList<Character>());
		}
		for (int i = 0; i < rozmiar_y; i++)
		{
			for (int j = 0; j < rozmiar_x; j++)
			{
				plansza.get(i).add('.');
			}
		}
	}
	public void wyczysc(int x, int y, int cooldown)
	{
		organizmy.clear();
		utworzPustaPlansze(x, y);
		cooldown_mocy = cooldown;
	}
	public void zaludnijLosowo()
	{
		Random rand = new Random();
		ArrayList<Pair<Integer,Integer>>pozycje = new ArrayList<>();
		for (int i = 0; i < rozmiar_y; i++)
		{
			for (int j = 0; j < rozmiar_x; j++)
			{
				pozycje.add(new Pair<>(i, j)) ;
			}
		}
		int ileorg = rozmiar_x * rozmiar_y / 50;
		int indeks = rand.nextInt(pozycje.size());
		Pair<Integer,Integer> para = pozycje.get(indeks);
		pozycje.remove(indeks);
		organizmy.add(new Czlowiek(para.getSecond(), para.getFirst(), this));
		ArrayList<Pair<Integer,Integer>>wylosowane = new ArrayList<>();
		for (int i = 0; i < ileorg; i++)
		{
			for (int j = 0; j < 10; j++)
			{
				indeks = rand.nextInt(pozycje.size());
				wylosowane.add(pozycje.get(indeks));
				pozycje.remove(indeks);
			}
			organizmy.add(new Antylopa(wylosowane.get(0).getSecond(), wylosowane.get(0).getFirst(), this));
			organizmy.add(new BarszczSosnowskiego(wylosowane.get(1).getSecond(), wylosowane.get(1).getFirst(), this));
			organizmy.add(new Guarana(wylosowane.get(2).getSecond(), wylosowane.get(2).getFirst(), this));
			organizmy.add(new Lis(wylosowane.get(3).getSecond(), wylosowane.get(3).getFirst(), this));
			organizmy.add(new Mlecz(wylosowane.get(4).getSecond(), wylosowane.get(4).getFirst(), this));
			organizmy.add(new Owca(wylosowane.get(5).getSecond(), wylosowane.get(5).getFirst(), this));
			organizmy.add(new Trawa(wylosowane.get(6).getSecond(), wylosowane.get(6).getFirst(), this));
			organizmy.add(new WilczeJagody(wylosowane.get(7).getSecond(), wylosowane.get(7).getFirst(), this));
			organizmy.add(new Wilk(wylosowane.get(8).getSecond(), wylosowane.get(8).getFirst(), this));
			organizmy.add(new Zolw(wylosowane.get(9).getSecond(), wylosowane.get(9).getFirst(), this));
			wylosowane.clear();
		}
	}
	static final Comparator<Organizm> PORZADEK = new Comparator<Organizm>()
	{
		public int compare(Organizm org1, Organizm org2)
		{
			if(org1.getInicjatywa()<org2.getInicjatywa())
					return 1;
			else if(org1.getInicjatywa()==org2.getInicjatywa())
			{
				if(org1.getWiek()<org2.getWiek())
					return 1;
				else if (org1.getWiek() == org2.getWiek())
	                return 0;
				else return -1;
			}
			else return -1;
		}
	};
	public void wykonajTure()
	{
		Collections.sort(organizmy,PORZADEK);
		for (int i = 0; i<organizmy.size(); i++)
		{
			if (organizmy.get(i).getZyje() == true)//martwe nie beda wykonywac akcji, czekaj na usuniecie
				organizmy.get(i).akcja();
		}
		for (int i = organizmy.size() - 1; i >= 0; i--)
		{
			if (organizmy.get(i).getZyje()==false) //usun martwe
				organizmy.remove(i); // od konca nie bedzie kolizji
		}
	}
	public void aktualizujPlansze()
	{
		for (int i = 0; i < getRozmiar_y(); i++)
		{
			for (int j = 0; j < getRozmiar_x(); j++)
			{
				plansza.get(i).set(j,'.');
			}
		}
		for (int i = 0; i < organizmy.size(); i++)
		{
			dodajOrganizmNaPlansze(organizmy.get(i));
		}
	}
	Organizm coStoi(int x, int y)
	{
		if (plansza.get(y).get(x) == '.')
			return null;
		for (Organizm organizm : organizmy)
		{
			if (organizm.getPolozenie_y() == y && organizm.getPolozenie_x() == x && organizm.getZyje()==true)//organizm ma zyc a nie trup
				return organizm;
		}
		return null;
	}
	public void rysujSwiat()
	{
		System.out.println("Bartosz Lyskanowski s198051");
		for (int i = 0; i < getRozmiar_y(); i++)
		{
			for (int j = 0; j < getRozmiar_x(); j++)
			{
				System.out.print(plansza.get(i).get(j)); //konsolowe rysowanie
			}
			System.out.println();
		}
	}
	public void wypiszOrganizmy()
	{
		for (int i = 0; i < organizmy.size(); i++)
		{
			organizmy.get(i).wypiszOrganizm();
		}
	}
	public List<Organizm> getOrganizmy()
	{
		return Collections.unmodifiableList(organizmy);
	}
	public int getCooldownMoc()
	{
		return cooldown_mocy;
	}
	public void setCooldownMoc(int moc)
	{
		cooldown_mocy = moc;
	}
	public void usunOrganizm(Organizm org) //oznacza zycie=false
	{
		org.setZyje(false);
	}
	public void dodajOrganizm(Organizm org)
	{
		organizmy.add(org);
	}
	public void dodajOrganizmNaPlansze(Organizm org)
	{
		plansza.get(org.getPolozenie_y()).set(org.getPolozenie_x(),org.getOznacznie());
	}
	public int getRozmiar_x()
	{
		return rozmiar_x;
	}
	public int getRozmiar_y()
	{
		return rozmiar_y;
	}
	public String getKierunekCzlowieka()
	{
		return kierunek_czlowieka;
	}
	public void setKierunekCzlowieka(String ruch)
	{
		kierunek_czlowieka = ruch;
	}
	public char getOznaczenie(int x, int y)
	{
		return plansza.get(y).get(x);
	}
	public void ustawOznaczenie(int x, int y,char oznaczenie)
	{
		plansza.get(y).set(x,oznaczenie);
	}
	public void usunOznaczenie(int x, int y)
	{
		plansza.get(y).set(x,'.');
	}
	public ZrodloZdarzen getZrodloZdarzen()
	{
		return zrodloZdarzen;
	}
}
