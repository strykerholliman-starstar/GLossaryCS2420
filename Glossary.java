package comprehensive;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * This is the glossary of words, each one of these have more than one entries,
 * either with part of speech or defintion These words are kept in a tree map,
 * this gives a logn lookup, and all other things, then the words entries are in
 * a tree set
 * 
 * @author Luna Holliman & Juncheag Zhou
 * @version December 1st 2026
 */
public class Glossary {

	private static final String Seperator = "::";

	private final TreeMap<String, TreeSet<Entry>> words = new TreeMap<>();

	private final Map<String, Integer> posCounts = new HashMap<>();

	private int definitionCount;

	/**
	 * Loads a glossary from a file, reading the file exactly once, then each line
	 * is word::partOfSpeech::definition
	 * 
	 * @param path the file path to glossary
	 * @return returns the laoded glossary
	 * @throws IOException throws if file cant be read.
	 */
	public static Glossary load(String path) throws IOException {
		Glossary g = new Glossary();
		try (BufferedReader in = new BufferedReader(new FileReader(path))) {
			String line;
			while ((line = in.readLine()) != null) {
				String[] parts = line.split(Seperator, 3);
				if (parts.length < 3) {
					continue;
				}
				g.add(parts[0], parts[1].trim(), parts[2]);
			}
		}
		return g;
	}

	/**
	 * saves the glossary file to the same format as it was loaded in as,
	 * 
	 * @param path the file path that is the destination
	 * @throws IOException if the file cant be written
	 */
	public void save(String path) throws IOException {
		try (BufferedWriter out = new BufferedWriter(new FileWriter(path))) {
			for (Map.Entry<String, TreeSet<Entry>> me : words.entrySet()) {
				for (Entry e : me.getValue()) {
					out.write(me.getKey() + Seperator + e.getPartOfSpeech() + Seperator + e.getDefinition());
					out.newLine();
				}
			}
		}
	}

	/**
	 * adds a definiton for a word, can make a word if need
	 * 
	 * @param word - the word
	 * @param pos  - the part of speech
	 * @param def  - the defintiion
	 * @return true, if it is added, false if a indeitcal entry is there already.
	 */
	public boolean add(String word, String pos, String def) {
		TreeSet<Entry> set = words.computeIfAbsent(word, k -> new TreeSet<>());
		if (!set.add(new Entry(pos, def))) {
			return false;
		}
		definitionCount++;
		posCounts.merge(pos, 1, Integer::sum);
		return true;
	}

	/**
	 * this method removes a entry from a word, or it jsut removes the word if no
	 * entries are there for it
	 * 
	 * @param word  - the word
	 * @param entry - the entry to remove
	 * 
	 * @return - true if entry was removed.
	 */
	public boolean remove(String word, Entry entry) {
		TreeSet<Entry> set = words.get(word);
		if (set == null || !set.remove(entry)) {
			return false;
		}
		definitionCount--;
		posCounts.merge(entry.getPartOfSpeech(), -1, Integer::sum);
		if (posCounts.get(entry.getPartOfSpeech()) <= 0) {
			posCounts.remove(entry.getPartOfSpeech());
		}
		if (set.isEmpty()) {
			words.remove(word);
		}
		return true;
	}

	/**
	 * replaces a defintiion of a entry, then it keeps its part of speech
	 * 
	 * @oaram word - the word
	 * @param old    - the entry being updated
	 * @param newDef the new definition
	 * @return - returns true if entry did exist, and was updated
	 */
	public boolean update(String word, Entry old, String newDef) {
		if (!remove(word, old)) {
			return false;
		}
		add(word, old.getPartOfSpeech(), newDef);
		return true;
	}

	/**
	 * this gets the entires of a word in display order
	 * 
	 * @param word - the word
	 * @return a new list of entires, then its empty if nothing is in it.
	 */
	public List<Entry> getEntries(String word) {
		TreeSet<Entry> set = words.get(word);
		return set == null ? new ArrayList<>() : new ArrayList<>(set);
	}

	/**
	 * gets the distinct part sof speech used by a word in order
	 * 
	 * @param word the word
	 * @return returns the ordered list of parts of speech
	 */
	public List<String> getPartsOfSpeech(String word) {
		TreeSet<String> result = new TreeSet<>();
		for (Entry e : getEntries(word)) {
			result.add(e.getPartOfSpeech());
		}
		return new ArrayList<>(result);
	}

	/**
	 * gets the words, between two words
	 * 
	 * @param from - the starting word
	 * @param to   the ending word
	 * @return the words in range
	 */
	public List<String> getWordsInRange(String from, String to) {
		if (from.compareTo(to) > 0) {
			return new ArrayList<>();
		}
		return new ArrayList<>(words.subMap(from, true, to, true).keySet());
	}

	/**
	 * gets the first word
	 * 
	 * @return returns furst word
	 */
	public String firstWord() {
		return words.isEmpty() ? null : words.firstKey();
	}

	/**
	 * gets the last word
	 * 
	 * @return returns the last word
	 */
	public String lastWord() {
		return words.isEmpty() ? null : words.lastKey();
	}

	/**
	 * gets the number of words
	 * 
	 * @return returns size
	 */
	public int wordCount() {
		return words.size();
	}

	/**
	 * returns the number of definitions
	 * 
	 * @return returns defitinion count
	 */
	public int definitionCount() {
		return definitionCount;
	}

	/**
	 * gets the number of parts of speech that are in use
	 * 
	 * @return - returns part of speech count
	 */
	public int partOfSpeechCount() {
		return posCounts.size();
	}

	/**
	 * gets the average number of defintions per word
	 * 
	 * @return - the average defintions
	 */
	public double averageDefinitions() {
		return words.isEmpty() ? 0.0 : (double) definitionCount / words.size();
	}

	/**
	 * gets a set of all words
	 * 
	 * @return - returns the words
	 */
	public Set<String> getWords() {
		return words.keySet();
	}
}
