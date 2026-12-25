package pl.realisticseasons.block;

import net.minecraft.util.StringIdentifiable;

public enum LeafShade implements StringIdentifiable {
	YELLOW("yellow"), ORANGE("orange"), RED("red"), BROWN("brown");

	private final String name;

	LeafShade(String name) {
		this.name = name;
	}

	@Override
	public String asString() {
		return name;
	}
}
