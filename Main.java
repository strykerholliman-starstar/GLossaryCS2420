package comprehensive;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;

/**
 * The Console application, this is for exploring and also editing the glossary,
 * the glossary file path is a first commandline argument.
 * 
 * @author Lune Holliman
 * @version Decemeber 1st 2026
 */
public class Main {
	/**
	 * this is the parts of speech allowed
	 */
	private static final Set<String> Parts_Of_Speech = new HashSet<>(
			Arrays.asList("noun", "verb", "adj", "adv", "pron", "prep", "conj", "interj"));

	/**
	 * this prints a promot then makes sure to return the next line of the input,
	 * scanner is used
	 * 
	 * @param prompt - the prompt text
	 * @return - the line entered
	 */
	static String getConsoleInput(String prompt) {
		System.out.print(prompt + ": ");
		return new Scanner(System.in).nextLine();
	}

	/**
	 * This is the programs entry point, this makes it so it loads the glossary and
	 * runs the menu loop until the program quits, or if input ends.
	 * 
	 * @param args - args[0] is the glossary file path.
	 */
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

	/**
	 * this runs the menu loop, has inputs to be put in
	 * 
	 * @param g - the glossary to operate on
	 */

	private static void run(Glossary g) {
		while (true) {
			printMenu();
			String choice = getConsoleInput("Select an option").trim();
			switch (choice) {
			case "1":
				metadata(g);
				break;
			case "2":
				range(g);
				break;
			case "3":
				showWord(g, getConsoleInput("Enter word"));
				break;
			case "4":
				showFirstOrLast(g, g.firstword());
				break;
			case "5":
				showFirstOrLast(g, g.lastWord());
				break;
			case "6":
				partsOfSpeech(g);
				break;
			case "7":
				update(g);
				break;
			case "8":
				delete(g);
				break;
			case "9":
				add(g);
				break;
			case "10":
				save(g);
				break;
			case "11":
				return;
			default:
				System.out.println("Invalid option. Please enter a number from 1 to 11.");
			}
		}
	}

	/**
	 * this prints the menu
	 */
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

	/**
	 * this is option 1, prints the glossary statistics or metadata, one part each
	 * line
	 * 
	 * @param g - the glossary
	 */
	private static void metadata(Glossary g) {
		System.out.println("Total words: " + g.wordCount());
		System.out.println("Total definitions: " + g.definitionCount());
		System.out.println("Average definitions per word: " + String.format("%.3f", g.averageDefinitions()));
		System.out.println("Parts of speech used: " + g.partOfSpeechCount());
		System.out.println("First word: " + (g.firstword() == null ? "none" : g.firstword()));
		System.out.println("Last word: " + (g.lastWord() == null ? "none" : g.lastWord()));
	}

	/**
	 * Option 2: prints the words between a starting word, then a ending word.
	 * 
	 * @param g
	 */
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
		StringBuilder sb = new StringBuilder();
		for (String w : result) {
			sb.append(w).append(System.lineSeparator());
		}
		System.out.print(sb);
	}

	/**
	 * the option 3, shows all entries for a certain word
	 * 
	 * @param g    - the glossary
	 * @param word - the word to show and find
	 */
	private static void showWord(Glossary g, String word) {
		List<Entry> entries = g.getEntries(word);
		if (entries.isEmpty()) {
			System.out.println("Word not found: " + word);
			return;
		}
		StringBuilder sb = new StringBuilder();
		sb.append(word).append(System.lineSeparator());
		for (Entry e : entries) {
			sb.append(e).append(System.lineSeparator());
		}
		System.out.print(sb);
	}

	/**
	 * both option 4 and 5, prints the entries for the last and first word
	 * 
	 * @param g    - the glossary
	 * @param word - the first or last word
	 */
	private static void showFirstOrLast(Glossary g, String word) {
		if (word == null) {
			System.out.println("The glossary is emtpy");
		} else {
			showWord(g, word);
		}
	}

	/**
	 * this is option 6, this prints the parts of speech, for a word.
	 * 
	 * @param g - the glossary
	 */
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

	/**
	 * This lists a words definition numbered from 1, then it asks a user to pick
	 * one
	 * 
	 * @param g    - the glossary
	 * @param word - the word
	 * @return - the chosen entry, cna be null if choice is invalid or word is null.
	 */
	private static Entry choose(Glossary g, String word) {
		List<Entry> entries = g.getEntries(word);
		if (entries.isEmpty()) {
			System.out.println("word not found: " + word);
			return null;
		}
		for (int i = 0; i < entries.size(); i++) {
			System.out.println((i + 1) + ". " + entries.get(i));
		}
		while (true) {
			String s = getConsoleInput("Select a definition number").trim();
			try {
				int n = Integer.parseInt(s);
				if (n >= 1 && n <= entries.size()) {
					return entries.get(n - 1);
				}
			} catch (NumberFormatException e) {

			}
			System.out.println("Invalid selection");
		}
	}

	/**
	 * option 7, this updates the definition for a word
	 * 
	 * @param g - the glossary
	 */
	private static void update(Glossary g) {
		String word = getConsoleInput("Enter word");
		Entry old = choose(g, word);
		if (old == null) {
			return;
		}
		String def = getConsoleInput("Enter new definition");
		g.update(word, old, def);
		System.out.println("Definition updated");
	}

	/**
	 * option 8 deletes a selected defintion, the word is then removed, if nothing
	 * remains
	 * 
	 * @param g - the glossary
	 */
	private static void delete(Glossary g) {
		String word = getConsoleInput("Enter word");
		Entry old = choose(g, word);
		if (old == null) {
			return;

		}

		g.remove(word, old);
		System.out.println("Definiton deleted");
	}

	/**
	 * option 9, adds a new defintion for a word
	 * 
	 * @param g - the glossary
	 */
	private static void add(Glossary g) {
		String word = getConsoleInput("Enter word");
		String pos;
		while (true) {
			pos = getConsoleInput("Enter part of speech").trim().toLowerCase();
			if (Parts_Of_Speech.contains(pos)) {
				break;
			}

			System.out.println(
					"Invalid part of speech. Must be one of: noun, verb, adj, adv, " + "pron, prep, conj, interj");

		}

		String def = getConsoleInput("Enter definition");
		if (g.add(word, pos, def)) {
			System.out.println("definition added.");
		} else {
			System.out.println("That definition already exists for this word");
		}
	}

	/**
	 * option 10, this saves the glossary at the moment to a file
	 * 
	 * @param g - the glossary
	 */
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
