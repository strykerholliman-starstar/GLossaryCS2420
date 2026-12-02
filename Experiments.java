package comprehensive;

/**
 * The timing experiments for the glossary application (Assignment 11, analysis Question 3), as
 * subclasses of {@link timing.TimingExperiment}, plus a main method that runs them all. Every
 * experiment calls the Glossary methods behind the menu options directly, so no console I/O
 * is timed. Times printed are the median total nanoseconds for the operation count named in
 * each description; divide by that count for the time per operation. Not part of the
 * assignment submission.
 *
 * @author CS 2420 pair
 */
public class Experiments {

	/** Lookups per timed run (experiment 2). */
	static final int LOOKUPS = 100_000;
	/** Small-range queries per timed run (experiment 3b). */
	static final int SMALL_RANGES = 10_000;
	/** Added, updated, or deleted words per timed run (experiment 4). */
	static final int MODIFICATIONS = 50_000;
	/** Calls of the metadata statistics per timed run (experiment 5). */
	static final int METADATA_CALLS = 1_000_000;

	/**
	 * Experiment 1: loading the glossary file (once, at startup). The problem size N is the
	 * number of lines in the file; the file has N / 3 words with three definitions each.
	 */
	static class LoadExperiment extends GlossaryExperiment {
		private String path;

		LoadExperiment(int min, int count, int step, int iterations) {
			super("N = number of lines in file (one Glossary.load call)", min, count, step, iterations);
		}

		@Override
		protected void setupExperiment(int problemSize) {
			glossary = null; // free the previous glossary before loading another
			System.gc();
			path = generateFile(problemSize / 3);
		}

		@Override
		protected void runComputation() {
			try {
				sink += Glossary.load(path).wordCount();
			} catch (java.io.IOException e) {
				throw new RuntimeException(e);
			}
		}
	}

	/** Experiment 2: looking up random words (menu options 3 and 6). N = number of words. */
	static class LookupExperiment extends GlossaryExperiment {
		private String[] probes;

		LookupExperiment(int min, int count, int step, int iterations) {
			super("N = number of words (" + LOOKUPS + " lookups)", min, count, step, iterations);
		}

		@Override
		protected void setupExperiment(int problemSize) {
			ensureGlossary(problemSize);
			probes = randomWords(problemSize, LOOKUPS);
		}

		@Override
		protected void runComputation() {
			for (String p : probes) {
				sink += glossary.getEntries(p).size();
			}
		}
	}

	/** Experiment 3a: one range query covering every word (option 2). N = number of words. */
	static class FullRangeExperiment extends GlossaryExperiment {
		FullRangeExperiment(int min, int count, int step, int iterations) {
			super("N = number of words (range = whole glossary)", min, count, step, iterations);
		}

		@Override
		protected void setupExperiment(int problemSize) {
			ensureGlossary(problemSize);
		}

		@Override
		protected void runComputation() {
			sink += glossary.getWordsInRange(glossary.firstWord(), glossary.lastWord()).size();
		}
	}

	/**
	 * Experiment 3b: small range queries (option 2), each returning a word and the words that
	 * start with it. N = number of words.
	 */
	static class SmallRangeExperiment extends GlossaryExperiment {
		private String[] probes;

		SmallRangeExperiment(int min, int count, int step, int iterations) {
			super("N = number of words (" + SMALL_RANGES + " small range queries)", min, count, step,
					iterations);
		}

		@Override
		protected void setupExperiment(int problemSize) {
			ensureGlossary(problemSize);
			probes = randomWords(problemSize, SMALL_RANGES);
		}

		@Override
		protected void runComputation() {
			for (String a : probes) {
				sink += glossary.getWordsInRange(a, a + "~").size();
			}
		}
	}

	/** Experiment 4a: adding new words (option 9). N = number of words already present. */
	static class AddExperiment extends GlossaryExperiment {
		private String[] fresh;

		AddExperiment(int min, int count, int step, int iterations) {
			super("N = number of words (" + MODIFICATIONS + " adds)", min, count, step, iterations);
		}

		@Override
		protected void setupExperiment(int problemSize) {
			ensureGlossary(problemSize);
			fresh = newWords(problemSize, MODIFICATIONS);
			// Undo anything earlier iterations or experiments left behind (untimed).
			for (int j = 0; j < fresh.length; j++) {
				glossary.remove(fresh[j], new Entry("noun", "d" + j));
				glossary.remove(fresh[j], new Entry("noun", "e" + j));
			}
		}

		@Override
		protected void runComputation() {
			for (int j = 0; j < fresh.length; j++) {
				glossary.add(fresh[j], "noun", "d" + j);
			}
		}
	}

	/** Experiment 4b: updating definitions (option 7). N = number of words. */
	static class UpdateExperiment extends GlossaryExperiment {
		private String[] fresh;

		UpdateExperiment(int min, int count, int step, int iterations) {
			super("N = number of words (" + MODIFICATIONS + " updates)", min, count, step, iterations);
		}

		@Override
		protected void setupExperiment(int problemSize) {
			ensureGlossary(problemSize);
			fresh = newWords(problemSize, MODIFICATIONS);
			// Make sure each new word has exactly its "d" definition (untimed).
			for (int j = 0; j < fresh.length; j++) {
				glossary.remove(fresh[j], new Entry("noun", "e" + j));
				glossary.add(fresh[j], "noun", "d" + j);
			}
		}

		@Override
		protected void runComputation() {
			for (int j = 0; j < fresh.length; j++) {
				glossary.update(fresh[j], new Entry("noun", "d" + j), "e" + j);
			}
		}
	}

	/** Experiment 4c: deleting definitions (option 8). N = number of words. */
	static class DeleteExperiment extends GlossaryExperiment {
		private String[] fresh;

		DeleteExperiment(int min, int count, int step, int iterations) {
			super("N = number of words (" + MODIFICATIONS + " deletes)", min, count, step, iterations);
		}

		@Override
		protected void setupExperiment(int problemSize) {
			ensureGlossary(problemSize);
			fresh = newWords(problemSize, MODIFICATIONS);
			// Make sure each new word has exactly its "e" definition (untimed).
			for (int j = 0; j < fresh.length; j++) {
				glossary.remove(fresh[j], new Entry("noun", "d" + j));
				glossary.add(fresh[j], "noun", "e" + j);
			}
		}

		@Override
		protected void runComputation() {
			for (int j = 0; j < fresh.length; j++) {
				glossary.remove(fresh[j], new Entry("noun", "e" + j));
			}
		}
	}

	/** Experiment 5: the option 1 statistics plus first and last word. N = number of words. */
	static class MetadataExperiment extends GlossaryExperiment {
		MetadataExperiment(int min, int count, int step, int iterations) {
			super("N = number of words (" + METADATA_CALLS + " metadata calls)", min, count, step,
					iterations);
		}

		@Override
		protected void setupExperiment(int problemSize) {
			ensureGlossary(problemSize);
		}

		@Override
		protected void runComputation() {
			for (int i = 0; i < METADATA_CALLS; i++) {
				sink += glossary.wordCount() + glossary.definitionCount()
						+ (long) (glossary.averageDefinitions() * 1000) + glossary.partOfSpeechCount()
						+ glossary.firstWord().length() + glossary.lastWord().length();
			}
		}
	}

	/**
	 * Prints the heap in use (MB) with a loaded glossary of each size, for the space analysis
	 * (Question 5). Heap use is approximate because it depends on garbage collection.
	 *
	 * @param min   smallest number of lines
	 * @param count number of sizes
	 * @param step  step between sizes (a multiple of 3)
	 */
	static void printMemory(int min, int count, int step) throws java.io.IOException {
		System.out.println("N = number of lines in file\theap in use (MB)");
		Runtime rt = Runtime.getRuntime();
		int lines = min;
		for (int i = 0; i < count; i++) {
			Glossary g = Glossary.load(GlossaryExperiment.generateFile(lines / 3));
			System.gc();
			System.gc();
			System.out.println(lines + "\t\t" + (rt.totalMemory() - rt.freeMemory()) / 1048576.0
					+ "   (words: " + g.wordCount() + ")");
			g = null;
			lines += step;
		}
	}

	/**
	 * Runs every experiment. Optional arguments: smallest number of words, number of problem
	 * sizes, step in words, and iterations per size. Defaults: 100000, 8, 100000, 5, which needs
	 * a heap of about 2 GB (run with -Xmx2g); use smaller numbers if memory is short.
	 *
	 * @param args optional: min count step iterations
	 * @throws java.io.IOException if a glossary file cannot be written or read
	 */
	public static void main(String[] args) throws java.io.IOException {
		int min = args.length > 0 ? Integer.parseInt(args[0]) : 100_000;
		int count = args.length > 1 ? Integer.parseInt(args[1]) : 8;
		int step = args.length > 2 ? Integer.parseInt(args[2]) : 100_000;
		int iterations = args.length > 3 ? Integer.parseInt(args[3]) : 5;

		System.out.println("== Experiment 1: load ==");
		new LoadExperiment(min * 3, count, step * 3, iterations).printResults();
		System.out.println("\n== Memory ==");
		printMemory(min * 3, count, step * 3);
		System.out.println("\n== Experiment 2: lookup ==");
		new LookupExperiment(min, count, step, iterations).printResults();
		System.out.println("\n== Experiment 3a: range of whole glossary ==");
		new FullRangeExperiment(min, count, step, iterations).printResults();
		System.out.println("\n== Experiment 3b: small range ==");
		new SmallRangeExperiment(min, count, step, iterations).printResults();
		System.out.println("\n== Experiment 4a: add ==");
		new AddExperiment(min, count, step, iterations).printResults();
		System.out.println("\n== Experiment 4b: update ==");
		new UpdateExperiment(min, count, step, iterations).printResults();
		System.out.println("\n== Experiment 4c: delete ==");
		new DeleteExperiment(min, count, step, iterations).printResults();
		System.out.println("\n== Experiment 5: metadata ==");
		new MetadataExperiment(min, count, step, iterations).printResults();
	}
}
