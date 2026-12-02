package comprehensive;

/**
 * One definition of a glossary word: one part of speech that is paired with
 * definition, then the entires are natrally ordered by a part of speech, then
 * it goes by definition, the display order is required for a word
 * 
 * @author Lune Holliman
 * @version December 1st 2026
 */

public class Entry implements Comparable<Entry> {

	/**
	 * this is the string part of speech
	 */
	private final String partOfSpeech;
	/**
	 * this is the text of the definition
	 */
	private final String definition;

	/**
	 * this creates a entry
	 * 
	 * @param partOfSpeech - the part of speech
	 * @param definition   - the defintiion
	 */
	public Entry(String partOfSpeech, String definition) {
		this.partOfSpeech = partOfSpeech;
		this.definition = definition;
	}

	/**
	 * gets the part of speech
	 * 
	 * @return - returns the part of speech
	 */
	public String getPartOfSpeech() {
		return partOfSpeech;
	}

	/**
	 * gets the definition
	 * 
	 * @return the definition text
	 */
	public String getDefinition() {
		return definition;
	}

	/**
	 * this orders the entries by part of speech first, then its by defintion
	 */
	@Override
	public int compareTo(Entry other) {
		int c = partOfSpeech.compareTo(other.partOfSpeech);
		return c != 0 ? c : definition.compareTo(other.definition);
	}

	/**
	 * then this checks to see if two entries are equal when part of pseech and
	 * definition match.
	 */
	@Override
	public boolean equals(Object o) {
		return o instanceof Entry && compareTo((Entry) o) == 0;
	}

	/**
	 * hash code consitent
	 * 
	 * @return the hash code
	 */
	@Override
	public int hashCode() {
		return 31 * partOfSpeech.hashCode() + definition.hashCode();

	}

	/**
	 * this formats a entry on a single line
	 */
	@Override
	public String toString() {
		return partOfSpeech + ": " + definition;
	}

}
	


