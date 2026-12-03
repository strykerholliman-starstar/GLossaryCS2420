package comprehensive;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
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
	
	private static final String[] POS = {"noun", "verb", "adj", "pron", "prep", "conj", "interj"};
			 
	

	private final TreeMap<String, Definitions> words = new TreeMap<>();

	private final Map<String, int[]> posCounts = new HashMap<>();

	private int definitionCount;
	
	private static final class Definitions {
		private Entry[] items = new Entry[2];
		
		private int size;
			
		boolean add(Entry e) {
			int i = Arrays.binarySearch(items, 0, size, e);
			if (i >= 0) {
				return false;
			}
			i = -i - 1;
			if (size == items.length) {
				items = Arrays.copyOf(items, size * 2);
			}
			System.arraycopy(items, i, items, i + 1, size - i);
			items[i] = e;
			size++;
			return true;
		}
		
		boolean remove(Entry e) {
			int i = Arrays.binarySearch(items, 0, size, e);
			if (i < 0) {
				return false;
			}
			System.arraycopy(items, i + 1, items, i, size - i - 1);
			items[--size] = null;
			return true;
		}
	}
	private static String partOfSpeech(String line, int from, int to) {
		int len = to - from;
		for (String p : POS) {
			if (p.length() == len && line.startsWith(p, from)) {
				return p;
			}
		}
		return line.substring(from, to).trim();
	}
	
	public static Glossary load(String path) throws IOException {
		Glossary g = new Glossary();
		
		HashMap<String, Definitions> table = new HashMap<>(1 << 16);
		try (BufferedReader in = new BufferedReader(new FileReader(path), 1 << 16)) {
			String line;
			while ((line = in.readLine()) != null) {
				int a = line.indexOf(Seperator);
				if (a < 0) {
					continue;
				}
				int b = line.indexOf(Seperator, a + 2);
				if (b < 0) {
					continue;
				}
				String pos = partOfSpeech(line, a + 2, b);
				Definitions d = table.computeIfAbsent(line.substring(0, a), k -> new Definitions());
				if (d.add(new Entry(pos, line.substring(b + 2)))) {
					g.countAdded(pos);
				}
			}
		}
		String[] keys = table.keySet().toArray(new String[0]);
		Arrays.sort(keys);
		for (String key : keys) {
			g.words.put(key, table.get(key));
		}
		return g;
	}
	
	
	private void countAdded(String pos) {
		definitionCount++;
		int[] count = posCounts.get(pos);
		if (count == null) {
			posCounts.put(pos, new int[] { 1 });
		} else {
			count[0]++;
		}
	}
	
	
	public void save(String path) throws IOException {
		try (BufferedWriter out = new BufferedWriter(new FileWriter(path), 1 << 16)) {
			for (Map.Entry<String, Definitions> me : words.entrySet()) {
				Definitions d = me.getValue();
				for(int i = 0; i < d.size; i++) {
					out.write(me.getKey());
					out.write(Seperator);
					out.write(d.items[i].getPartOfSpeech());
					out.write(Seperator);
					out.write(d.items[i].getDefinition());
					out.newLine();
				}
			}
		}
	}
	
	public boolean add(String word, String pos, String def) {
		Definitions d =  words.computeIfAbsent(word, k -> new Definitions());
		if (!d.add(new Entry(pos, def))) {
			return false;
		}
		countAdded(pos);
		return true;
	}
	
	
	
	public boolean remove(String word, Entry entry) {
		Definitions d = words.get(word);
		if (d == null || !d.remove(entry)) {
			return false;
		}
		definitionCount--;
		int[] count = posCounts.get(entry.getPartOfSpeech());
		if (--count[0] <= 0) {
			posCounts.remove(entry.getPartOfSpeech());
		}
		if (d.size == 0) {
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
		Definitions d = words.get(word);
		if (d == null) {
			return new ArrayList<>();
			
		}
		return new ArrayList<>(Arrays.asList(d.items).subList(0, d.size));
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
			return  new ArrayList<>();
			
		}
		return new ArrayList<>(words.subMap(from, true, to, true).keySet());
	}
	
	public String firstword() {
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

