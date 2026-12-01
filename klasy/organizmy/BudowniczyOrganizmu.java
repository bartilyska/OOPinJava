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
