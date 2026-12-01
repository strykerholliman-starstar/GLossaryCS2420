package comprehensive;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;

public class Main {
	
	private static final Set<String> Parts_Of_Speech = new HashSet<>( 
			Arrays.asList("noun", "verb", "adj", "adv", "pron", "prep", "conj", "interj"));
			
	static String getConsoleInput(String prompt) {
		System.out.print(prompt + ": ");
		return new Scanner(System.in).nextLine();
	}
	
	
	public static void main(String[] args) {
		if (args.length < 1) {
			System.out.println("Usuage: java comprehensive/Main <glossary file>");
			return;
		}
		Glossary glossary;
		try {
			glossary = Glossary.load(args[0]);
		} catch (IOException e) {
			System.out.println("Could not read glossary file: " + e.getMessage());
			return;
		}
		try {
			run(glossary);
		} catch (NoSuchElementException e) {
			
		}
	}
	
	
	
	private static void run(Glossary g) {
		while (true) {
			printMenu();
			String choice = getConsoleInput("Select an option").trim();
			switch (choice) {
				case "1": metadata(g); break;
				case "2": range(g); break;
				case "3": showWord(g, getConsoleInput("Enter word")); break;
				case "4": showFirstOrLast(g, g.firstWord()); break;
				case "5": showFirstOrLast(g, g.lastWord()); break;
				case "6": partsOfSpeech(g); break;
				case "7": update(g); break;
				case "8": delete(g); break;
				case "9": add(g); break;
				case "10": save(g); break;
				case "11": return;
				default: System.out.println("Invalid option. Please enter a number from 1 to 11.");
			}
		}
	}
	
	private static void printMenu() {
		System.out.println("\nMain menu");
		System.out.println("1. Get metadata");
		System.out.println("2. Get words in range");
		System.out.println("3. Get word");
		System.out.println("4. Get First word");
		System.out.println("5. Get last word");
		System.out.println("6. Get parts of speech");
		System.out.println("7. Update definition");
		System.out.println("8. Delete definition");
		System.out.println("9. Add new definition");
		System.out.println("10. Save dictionary");
		System.out.println("11. Quit");
		System.out.println();
	}
	
	
	private static void metadata(Glossary g) {
		System.out.println("Total words: " + g.wordCount());
		System.out.println("Total definitions: " + g.definitionCount());
		System.out.println("Average definitions per word: " + String.format("%.3f", g.averageDefinitions()));
		System.out.println("Parts of speech used: " + g.partOfSpeechCount());
		System.out.println("First word: " + (g.firstWord() == null ? "none" : g.firstWord()));
		System.out.println("Last word: " + (g.lastWord() == null ? "none" : g.lastWord()));
	}
	
	private static void range(Glossary g) {
		String from = getConsoleInput("Enter starting word");
		String to = getConsoleInput("Enter ending word");
		if (from.compareTo(to) > 0) {
			System.out.println("The starting word must not come after the ending word");
			return;
		}
		List<String> result = g.getWordsInRange(from, to);
		if (result.isEmpty()) {
			System.out.println("No Words in that range");
			return;
		}
		for (String w : result) {
			System.out.println(w);
		}
	}
	
	
	
	private static void showWord(Glossary g, String word) {
		List<Entry> entries = g.getEntries(word);
		if (entries.isEmpty()) {
			System.out.println("Word not found: " + word);
			return;
		}
		System.out.println(word);
		for (Entry e : entries) {
			System.out.println(e);
			
		}
	}
	
	private static void showFirstOrLast(Glossary g, String word) {
		if (word == null) {
			System.out.println("The glossary is emtpy");
		} else {
			showWord(g, word);
		}
	}
	
	
	private static void partsOfSpeech(Glossary g) {
		String word = getConsoleInput("Enter word");
		List<String> pos = g.getPartsOfSpeech(word);
		if (pos.isEmpty()) {
			System.out.println("Word not found: " + word);
			return;
		}
		for (String p : pos) {
			System.out.println(p);
		}
	}
	
	
	
	private static Entry choose(Glossary g, String word) {
		List<Entry> entries = g.getEntries(word);
		if (entries.isEmpty()) {
			System.out.println("word not found: " + word);
			return null;
		}
		for (int i = 0; i < entries.size(); i++) {
			System.out.println((i + 1) + ". " + entries.get(i));
		}
		String s = getConsoleInput("Select a definition number").trim();
		try {
			int n = Integer.parseInt(s);
			if (n >= 1 && n <= entries.size()) {
				return entries.get(n - 1);
			}
		} catch (NumberFormatException e) {
			
		}
		System.out.println("Invalid selection");
		return null;
	}
	
	private static void update(Glossary g) {
		String word = getConsoleInput("Enter word");
		Entry old  = choose(g, word);
		if (old == null) {
			return;
		}
		String def = getConsoleInput("Enter new definition");
		g.update(word, old, def);
		System.out.println("Definition updated");
	}
	
	private static void delete(Glossary g) {
		String word = getConsoleInput("Enter word");
		Entry old = choose(g, word);
		if (old == null) {
			return;
		}
		g.remove(word, old);
		System.out.println("Definition deleted");
	}
	
	
	
	private static void add(Glossary g) {
		String word = getConsoleInput("Enter word");
		String pos = getConsoleInput("Enter part of speech").trim();
		if (!Parts_Of_Speech.contains(pos)) {
			System.out.println("Invalid part of speech. Must be one of: noun, verb, adj, adv, " + "pron, prep, conj, interj");
			return;
		}
		String def = getConsoleInput("Enter definition");
		if (g.add(word, pos, def)) {
			System.out.println("definition added.");
		} else {
			System.out.println("That definition already exists for this word");
		}
	}
	
	
	
	
	private static void save(Glossary g) {
		String path = getConsoleInput("Enter file path and name");
		try {
			g.save(path);
			System.out.println("Dictionary saved");
		} catch (IOException e) {
			System.out.println("Could not save file: " + e.getMessage());
		}
	}
}
