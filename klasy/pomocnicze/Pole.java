public record Pole(int x, int y) {
	public Pole przesun(Pole wektor) {
		return new Pole(x + wektor.x, y + wektor.y);
	}

	public boolean wGranicach(Swiat swiat) {
		return x >= 0 && y >= 0 && x < swiat.getRozmiar_x() && y < swiat.getRozmiar_y();
	}
}
