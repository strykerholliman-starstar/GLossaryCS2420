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


public class Glossary {
	
	private static final String Seperator = "::";
	
	private final TreeMap<String, TreeSet<Entry>> words = new TreeMap<>();
	
	private final Map<String, Integer> posCounts = new HashMap<>();
	
	private int definitionCount;
	
	
	
	public static Glossary load(String path) throws IOException {
		Glossary g = new Glossary();
		try (BufferedReader in = new BufferedReader (new FileReader(path))) {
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
	
	
	
	public void save(String path) throws IOException {
		try (BufferedWriter  out = new BufferedWriter (new FileWriter(path))) {
			for (Map.Entry<String, TreeSet<Entry>> me : words.entrySet()) {
				for (Entry e : me.getValue()) {
					out.write(me.getKey() + Seperator + e.getPartOfSpeech() + Seperator + e.getDefinition());
					out.newLine();
				}
			}
		}
	}
	
	public boolean add(String word, String pos, String def) {
		TreeSet<Entry> set = words.computeIfAbsent(word, k -> new TreeSet<>());
		if (!set.add(new Entry(pos, def))) {
			return false;
		}
		definitionCount++;
		posCounts.merge(pos, 1, Integer::sum);
		return true;
	}
	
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
	
	
	public boolean update(String word, Entry old, String newDef) {
		if (!remove(word, old)) {
			return false;
		}
		add(word, old.getPartOfSpeech(), newDef);
		return true;
	}
	
	public List<Entry> getEntries(String word) {
		TreeSet<Entry> set = words.get(word);
		return set == null ? new ArrayList<>() : new ArrayList<>(set);
	}
	
	public List<String> getPartsOfSpeech(String word) {
		TreeSet<String> result = new TreeSet<>();
		for (Entry e : getEntries(word)) {
			result.add(e.getPartOfSpeech());
		}
		return new ArrayList<>(result);
	}
	
	
	public List<String> getWordsInRange(String from, String to) {
		if (from.compareTo(to) > 0) {
			return new ArrayList<>();
		}
		return new ArrayList<>(words.subMap(from, true, to, true).keySet());
	}
	
	public String firstWord() {
		return words.isEmpty() ? null : words.firstKey();
	}
	
	public String lastWord() {
		return words.isEmpty() ? null : words.lastKey();
	}
	
	public int wordCount() {
		return words.size();
	}
	
	public int definitionCount() {
		return definitionCount;
	}

	public int partOfSpeechCount() {
		return posCounts.size();
	}
	
	public double averageDefinitions() {
		return words.isEmpty() ? 0.0 : (double) definitionCount / words.size();
	}
	
	public Set<String> getWords() {
		return words.keySet();
	}
}
