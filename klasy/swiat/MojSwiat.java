import javax.swing.JOptionPane;

public class MojSwiat {

	public static void main(String[] args)
	{
		int rozmiar_x=0, rozmiar_y=0;
        while (rozmiar_x <= 7 || rozmiar_y <= 7)
        {
            rozmiar_x = Integer.valueOf(JOptionPane.showInputDialog("Podaj rozmiar x>7: "));
            rozmiar_y = Integer.valueOf(JOptionPane.showInputDialog("Podaj rozmiar y>7: "));
            if(rozmiar_x <= 7 || rozmiar_y <= 7)
            	JOptionPane.showMessageDialog(null, "Podaj liczby wieksze niz 7 ","Jeszcze raz", JOptionPane.INFORMATION_MESSAGE);
        }
        Swiat swiat = new Swiat(rozmiar_x, rozmiar_y);
        swiat.zaludnijLosowo();
        OknoSwiata okno = new OknoSwiata(swiat);
        swiat.getZrodloZdarzen().dodajObserwatora(new KonsolaZdarzen());
        swiat.wykonajTure();
        swiat.aktualizujPlansze();
        //swiat.rysujSwiat();
        okno.odswiez();
        //swiat.wypiszOrganizmy(); //pierwsza tura potem na klikniecie strzalek kolejne sie wykonuja
    }
}
