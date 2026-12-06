package il.ac.tau.cs.software1.bigram;

import java.io.Closeable;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!//
    ////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     * - a token with at least one English letter -> the token in lowercase
     * - a token made only of digits (an integer) -> SOME_NUM
     * - anything else is not a legal word -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * 
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    //////////////////////////////////////
    // Questions 1 - 5: implement these //
    //////////////////////////////////////

    /**
     * reads a text word by word or line by line, formats text into bigram format
     * BigramWordReader
     */
    private static class BigramReader implements Closeable {
        private BufferedReader reader;
        private String[] currentLine = null;
        private int currentIndex = 0;
        private static final String WORD_SEPARATOR = "\\s+";

        public BigramReader(Reader reader) {
            this.reader = new BufferedReader(reader);
        }

        @Override
        public void close() throws IOException {
            reader.close();
        }

        /**
         * reads the whole next line (formatted), invalid words are formatted as null
         * returns null upon end of stream
         * do not use in combination with readWord()
         * 
         * @throws IOException
         */
        public String[] readLine() throws IOException {
            currentLine = null;
            String line = reader.readLine();
            if (line == null)
                return null;
            String[] split = line.split(WORD_SEPARATOR);
            String[] returnValue = new String[split.length];
            for (int i = 0; i < split.length; i++) {
                returnValue[i] = normalizeWord(split[i]);
            }
            return returnValue;
        }

        private String readUnformatted() throws IOException {

            if (currentLine == null || currentIndex == currentLine.length) {
                String newLine = this.reader.readLine();
                if (newLine == null) {
                    return null;
                }
                currentLine = newLine.trim().split(WORD_SEPARATOR);
                currentIndex = 0;
            }
            String wordToReturn = (currentLine[currentIndex]);
            currentIndex++;
            return wordToReturn;
        }

        /**
         * reads the next word (formatted)
         * returns null upon end of stream
         * 
         * @throws IOException
         */
        public String readWord() throws IOException {
            while (true) {
                String word = readUnformatted();
                if (word == null) {
                    return null;
                }
                word = normalizeWord(word);
                if (word == null)
                    continue;
                return word;
            }
        }
    }

    private static boolean isWordInArray(String[] arr, String wordToSearch, int length) {
        for (int i = 0; i < length; i++) {
            String word = arr[i];
            if (wordToSearch.equals(word)) {
                return true;
            }
        }
        return false;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * 
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        String[] dictionary = new String[MAX_VOCABULARY_SIZE];
        int count = 0;
        // make dictionary
        try (BigramReader reader = new BigramReader(new FileReader(fileName))) {
            String word;
            while ((word = reader.readWord()) != null) {
                if (isWordInArray(dictionary, word, count))
                    continue;
                dictionary[count] = word;
                count++;
                if (count == dictionary.length) {
                    break;
                }
            }
        }
        // copy only required elements
        String[] returnValue = new String[count];
        for (int i = 0; i < count; i++) {
            returnValue[i] = dictionary[i];
        }
        return returnValue;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * 
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int[][] returnValue = new int[vocabulary.length][vocabulary.length];

        try (BigramReader reader = new BigramReader(new FileReader(fileName))) {
            String[] line;
            while ((line = reader.readLine()) != null) {
                for (int i = 0; i < line.length - 1; i++) {
                    String prevWord = line[i];
                    String nextWord = line[i + 1];
                    if (prevWord != null && nextWord != null) {
                        int index1 = findIndex(vocabulary, prevWord);
                        int index2 = findIndex(vocabulary, nextWord);
                        // can happen when there are more words in the text than the dictionary can
                        // handle
                        if (index1 != -1 && index2 != -1)
                            returnValue[index1][index2]++;
                    }
                }
            }
        }
        return returnValue;
    }

    private void saveVocabulary(String fileName) throws IOException {
        try (var writer = new BufferedWriter(new FileWriter(fileName + VOC_FILE_SUFFIX))) {
            writer.write(this.mVocabulary.length + " words");
            writer.newLine();
            for (int i = 0; i < mVocabulary.length; i++) {
                writer.write(i + "," + mVocabulary[i]);
                writer.newLine();
            }
        }
    }

    private void saveCounts(String filename) throws IOException {
        try (var writer = new BufferedWriter(new FileWriter(filename + COUNTS_FILE_SUFFIX))) {
            for (int i = 0; i < mBigramCounts.length; i++) {
                for (int j = 0; j < mBigramCounts[i].length; j++) {
                    int count = mBigramCounts[i][j];
                    if (count == 0)
                        continue;
                    writer.write(i + "," + j + ":" + count);
                    writer.newLine();
                }
            }
        }
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        saveVocabulary(fileName);
        saveCounts(fileName);
    }

    private void loadVocabulary(String fileName) throws IOException {
        try (var reader = new BufferedReader(new FileReader(fileName + VOC_FILE_SUFFIX))) {
            // parse first line
            String firstLine = reader.readLine();
            int size = Integer.parseInt(firstLine.split(" ")[0]);
            // parse the vocabulary
            String[] vocabulary = new String[size];
            String line;
            while ((line = reader.readLine()) != null) {
                String[] split = line.split(",");
                int index = Integer.parseInt(split[0]);
                String word = split[1];
                vocabulary[index] = word;
            }
            this.mVocabulary = vocabulary;
        }
    }

    /**
     * @pre: loadVocabulary was called
     */
    private void loadCounts(String filename) throws IOException {
        try (var reader = new BufferedReader(new FileReader(filename + COUNTS_FILE_SUFFIX))) {
            int[][] counts = new int[mVocabulary.length][mVocabulary.length];
            String line;
            while ((line = reader.readLine()) != null) {
                String[] split = line.split("[,:]");
                int i = Integer.parseInt(split[0]);
                int j = Integer.parseInt(split[1]);
                int count = Integer.parseInt(split[2]);
                counts[i][j] = count;
            }
            this.mBigramCounts = counts;
        }
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        loadVocabulary(fileName);
        loadCounts(fileName);
    }

    /*
     * @pre: sentence is in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @pre: each two words in the sentence are separated with a single space
     * 
     * @post: if sentence is probable, according to the model, $ret = true, else,
     * $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        try (BigramReader reader = new BigramReader(new StringReader(sentence))) {
            String[] line;
            while ((line = reader.readLine()) != null) {
                // if line is short, just make sure the word exists
                if (line.length == 1) {
                    if (getWordIndex(line[0]) == -1)
                        return false;
                    continue;
                }

                for (int i = 0; i < line.length - 1; i++) {
                    String prevWord = line[i];
                    String nextWord = line[i + 1];
                    if (prevWord != null && nextWord != null) {
                        int index1 = getWordIndex(prevWord);
                        int index2 = getWordIndex(nextWord);
                        if (index1 == -1 || index2 == -1 || mBigramCounts[index1][index2] == 0)
                            return false;
                    }
                }
            }
        } catch (IOException err) {
            // this cannot happen, as StringReader doesn't throw IOException
        }
        return true;
    }

    /////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you. //
    // They start working once Questions 1 - 2 are done.   //
    /////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of
     * word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words
     * does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = the word with the lowest vocabulary index that appears most
     * frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * 
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise
     * calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * 
     * @pre: the method initModel was called (the language model is initialized)
     * 
     * @post: $ret = w implies that w is the word with the largest
     * cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
