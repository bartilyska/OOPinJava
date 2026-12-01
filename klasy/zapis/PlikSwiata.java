import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public final class PlikSwiata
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
			String[] dane = linia.split(" ");
			String nazwa = dane[0];
			int x = Integer.parseInt(dane[1]);
			int y = Integer.parseInt(dane[2]);
			int wiek = Integer.parseInt(dane[3]);
			int sila = Integer.parseInt(dane[4]);
			int inicjatywa = Integer.parseInt(dane[5]);
			BudowniczyOrganizmu<? extends Organizm> budowniczy;
			if(nazwa.equals("Czlowiek"))
				budowniczy = Czlowiek.budowniczy().ileJeszczeMocy(Integer.parseInt(dane[7]));
			else if(nazwa.equals("Wilk"))
				budowniczy = Wilk.budowniczy();
			else if(nazwa.equals("Owca"))
				budowniczy = Owca.budowniczy();
			else if(nazwa.equals("Zolw"))
				budowniczy = Zolw.budowniczy();
			else if(nazwa.equals("Lis"))
				budowniczy = Lis.budowniczy();
			else if(nazwa.equals("Antylopa"))
				budowniczy = Antylopa.budowniczy();
			else if(nazwa.equals("Trawa"))
				budowniczy = Trawa.budowniczy();
			else if(nazwa.equals("Mlecz"))
				budowniczy = Mlecz.budowniczy();
			else if(nazwa.equals("Guarana"))
				budowniczy = Guarana.budowniczy();
			else if(nazwa.equals("WilczeJagody"))
				budowniczy = WilczeJagody.budowniczy();
			else if(nazwa.equals("BarszczSosnowskiego"))
				budowniczy = BarszczSosnowskiego.budowniczy();
			else
				continue;
			swiat.dodajOrganizm(budowniczy.polozenie(x, y).swiat(swiat).wiek(wiek).sila(sila).inicjatywa(inicjatywa).zbuduj());
		}
		swiat.aktualizujPlansze();
	}
}
