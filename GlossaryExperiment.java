package comprehensive;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import timing.TimingExperiment;

/**
 * Base class for the glossary timing experiments. It generates large synthetic glossary files
 * and keeps one loaded {@link Glossary} cached so that the (untimed) setup for each iteration
 * does not have to reload the file. Not part of the assignment submission.
 *
 * @author CS 2420 pair
 */
public abstract class GlossaryExperiment extends TimingExperiment {

	/** Folder for generated glossary files (created automatically in the system temp folder). */
	protected static final File DATA_DIR = new File(System.getProperty("java.io.tmpdir"), "glossary_timing");

	/** The three parts of speech given to every generated word. */
	private static final String[] POS = { "noun", "verb", "adj" };

	/** Number of words in the cached glossary, or -1 if none is cached. */
	private int cachedWords = -1;

	/** The cached glossary (loaded from a generated file with {@link #cachedWords} words). */
	protected Glossary glossary;

	/** Prevents the JIT compiler from discarding timed work whose result is otherwise unused. */
	protected long sink;

	/**
	 * Creates an experiment; arguments are as for {@link TimingExperiment}.
	 *
	 * @param description    description of the problem size
	 * @param min            smallest problem size
	 * @param count          number of problem sizes
	 * @param step           step between problem sizes
	 * @param iterationCount number of timed repetitions per problem size
	 */
	public GlossaryExperiment(String description, int min, int count, int step, int iterationCount) {
		super(description, min, count, step, iterationCount);
	}

	/**
	 * Generates (if not already present) a glossary file with the given number of words, each
	 * with three definitions (noun, verb, adj), so 3 * words lines, in random order. Word i is
	 * the decimal string of i. For example: 7::noun::7 77 777 noun.
	 *
	 * @param words the number of words
	 * @return the path of the file
	 */
	protected static String generateFile(int words) {
		DATA_DIR.mkdirs();
		File f = new File(DATA_DIR, "g" + words + ".txt");
		if (f.exists()) {
			return f.getPath();
		}
		List<String> lines = new ArrayList<>(words * 3);
		for (int w = 0; w < words; w++) {
			String s = Integer.toString(w);
			for (String pos : POS) {
				lines.add(s + "::" + pos + "::" + s + " " + s + s + " " + s + s + s + " " + pos);
			}
		}
		Collections.shuffle(lines, new Random(1));
		try (BufferedWriter out = new BufferedWriter(new FileWriter(f))) {
			for (String line : lines) {
				out.write(line);
				out.newLine();
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		return f.getPath();
	}

	/**
	 * Makes sure {@link #glossary} holds the generated glossary with the given number of words.
	 * Does nothing if it is already cached.
	 *
	 * @param words the number of words wanted
	 */
	protected void ensureGlossary(int words) {
		if (words == cachedWords) {
			return;
		}
		glossary = null; // let the old glossary be collected before loading a bigger one
		try {
			glossary = Glossary.load(generateFile(words));
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		cachedWords = words;
	}

	/**
	 * Picks random existing words.
	 *
	 * @param words number of words in the glossary (words are "0" .. "words-1")
	 * @param count how many to pick
	 * @return the picked words (fixed seed, so every run uses the same words)
	 */
	protected static String[] randomWords(int words, int count) {
		Random rnd = new Random(42);
		String[] result = new String[count];
		for (int i = 0; i < count; i++) {
			result[i] = Integer.toString(rnd.nextInt(words));
		}
		return result;
	}

	/**
	 * Makes new words that are not in the generated glossary and are spread randomly through
	 * the tree (for example "48213_7"), for the add, update, and delete experiments.
	 *
	 * @param words number of words in the glossary
	 * @param count how many new words to make
	 * @return the new, distinct words
	 */
	protected static String[] newWords(int words, int count) {
		Random rnd = new Random(7);
		String[] result = new String[count];
		for (int i = 0; i < count; i++) {
			result[i] = rnd.nextInt(words) + "_" + i;
		}
		return result;
	}
}
