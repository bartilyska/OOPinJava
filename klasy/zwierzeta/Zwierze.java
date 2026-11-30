
abstract public class Zwierze extends Organizm{
	private StrategiaRuchu strategiaRuchu = RuchLosowy.naSasiedniePole();

	public Zwierze(int polX, int polY, Swiat swiat) {
        super(polX, polY, swiat);
    }

	public Zwierze(int polx, int poly, int sila, int inicjatywa, char ozn, int wiek, String nazwa, Swiat swiat,boolean zyje) {
        super(polx, poly, sila, inicjatywa,ozn, wiek, nazwa, swiat,zyje);
    }
	public StrategiaRuchu getStrategiaRuchu()
	{
		return strategiaRuchu;
	}
	public void setStrategiaRuchu(StrategiaRuchu strategiaRuchu)
	{
		this.strategiaRuchu = strategiaRuchu;
	}
	public Pole getPolozenie()
	{
		return new Pole(polozenie_x, polozenie_y);
	}
	@Override
	public void akcja()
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
	public void rozmnazanie()
	{
		int kierunekx[] = { 1,-1,0,0,1,-1,-1,1 };
		int kieruneky[] = { 0,0,1,-1,-1,1,-1,1 }; //mozliwe miejsca by wstawic
		boolean czy_rozmnozono = false;
		for (int i = 0; i < 8; i++)
		{
			int dziecko_x = polozenie_x + kierunekx[i];
			int dziecko_y = polozenie_y + kieruneky[i];
			if (dziecko_x >= 0 && dziecko_y >= 0 && dziecko_x < swiat.getRozmiar_x() && dziecko_y < swiat.getRozmiar_y()
				&& swiat.coStoi(dziecko_x, dziecko_y)==null) //mozna wtedy postawic
			{
				wstawMlode(dziecko_x, dziecko_y,swiat);
				swiat.ustawOznaczenie(dziecko_x, dziecko_y, oznaczenie);
				czy_rozmnozono = true;
				utworzLogRozmnozenie();
				break;
			}
		}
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
}
