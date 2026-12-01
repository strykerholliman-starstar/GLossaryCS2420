package comprehensive;

public class Entry implements Comparable<Entry> {
	
	private final String partOfSpeech;
	
	private final String definition;
	
	public Entry(String partOfSpeech, String definition) {
		this.partOfSpeech = partOfSpeech;
		this.definition = definition;
	}
	
	
	public String getPartOfSpeech() {
		return partOfSpeech;
	}
	
	
	public String getDefinition() {
		return definition;
	}
	
	@Override
	public int compareTo(Entry other) {
		int c = partOfSpeech.compareTo(other.partOfSpeech);
		return c != 0 ? c : definition.compareTo(other.definition);
	}
	
	@Override
	public boolean equals(Object o) {
		return o instanceof Entry && compareTo((Entry) o) == 0;
	}
	
	@Override
	public int hashCode() {
		return 31 * partOfSpeech.hashCode() + definition.hashCode();
		
	}
	
	@Override
	public String toString() {
		return partOfSpeech + ": " + definition;
	}

}

	


