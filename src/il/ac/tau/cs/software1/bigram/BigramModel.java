package il.ac.tau.cs.software1.bigram;

import java.io.IOException;
import java.util.Locale;
import java.util.Arrays;
import java.io.File;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;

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

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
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

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        File srcFile = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(srcFile));

        String[] vocab = new String[MAX_VOCABULARY_SIZE];
        int i = 0;
        String line;
        while (i < MAX_VOCABULARY_SIZE && (line = bufferedReader.readLine()) != null) {
            String[] lineTokens = line.trim().split("\\s+");
            for (String token : lineTokens) {
                if (i == MAX_VOCABULARY_SIZE) break;
                
                String word = normalizeWord(token);
                if (word == null || findIndex(vocab, word) != ELEMENT_NOT_FOUND) {
                    continue;
                } else {
                    vocab[i++] = word;
                }
            }
        }

        bufferedReader.close();

        if (i == MAX_VOCABULARY_SIZE) {
            return vocab;
        }

        // i is exactly the amount of unique words
        String[] fullVocab = new String[i--];
        // filling fullVocab from end to start
        for (; i >= 0; i--) {
            fullVocab[i] = vocab[i];
        }
        return fullVocab;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        File srcFile = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(srcFile));
        int wordAmount = vocabulary.length;
        int[][] counts = new int[wordAmount][wordAmount];
        
        String line;
        while ((line = bufferedReader.readLine()) != null) {
            String[] lineTokens = line.trim().split("\\s+");
            for (int i = 0; i < lineTokens.length - 1; i++) {
                String current = normalizeWord(lineTokens[i]);
                if (current == null) continue;
                int currentIndex = findIndex(vocabulary, current);
                if (currentIndex == ELEMENT_NOT_FOUND) continue;

                String next = normalizeWord(lineTokens[i+1]);
                if (next == null) {
                    i++; // We can skip the next word
                    continue;
                }
                int nextIndex = findIndex(vocabulary, next);
                if (nextIndex == ELEMENT_NOT_FOUND) continue;
                counts[currentIndex][nextIndex]++;
            }
        }

        bufferedReader.close();
        return counts;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */

    private void saveVoc(String fileName) throws IOException {
        File dstFile = new File(fileName+VOC_FILE_SUFFIX);
        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(dstFile));
        int length = this.mVocabulary.length;

        bufferedWriter.write(String.valueOf(length)+" words"+ System.lineSeparator());
        for (int i = 0; i < length; i++) {
            bufferedWriter.write(String.valueOf(i)+"," + this.mVocabulary[i] + System.lineSeparator());
        }
        bufferedWriter.close();
    }

    private void saveCounts(String fileName) throws IOException {
        File dstFile = new File(fileName+COUNTS_FILE_SUFFIX);
        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(dstFile));
        int length = this.mVocabulary.length;

        for (int i = 0; i < length; i++) {
            for (int j = 0; j < length; j++) {
                if (this.mBigramCounts[i][j] == 0) continue;

                bufferedWriter.write(String.valueOf(i)+","+String.valueOf(j)+":" + this.mBigramCounts[i][j] + System.lineSeparator());
            }
        }
        bufferedWriter.close();
    }

    public void saveModel(String fileName) throws IOException { // Question 3
        saveVoc(fileName);
        saveCounts(fileName);
    }


    private int loadVocab(String fileName) throws IOException {
        File srcFile = new File(fileName+VOC_FILE_SUFFIX);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(srcFile));
        String firstLine = bufferedReader.readLine();
        int length = Integer.parseInt(firstLine.split("\\s+")[0]);
        this.mVocabulary = new String[length];

        if (length == 0) {
            bufferedReader.close();
            return 0;
        }

        String line = bufferedReader.readLine();
        for (int i = 0; i < length; i++, line=bufferedReader.readLine()) {
            this.mVocabulary[i] = line.trim().split(",")[1];
        }

        bufferedReader.close();
        return length;
    }

    private void loadCounts(String fileName, int length) throws IOException {
        this.mBigramCounts = new int[length][length];
        if (length == 0) return;

        File srcFile = new File(fileName+COUNTS_FILE_SUFFIX);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(srcFile));
        String line;
        String[] values;
        while ((line = bufferedReader.readLine()) != null) {
            values = line.trim().split("[:,]");
            this.mBigramCounts[Integer.parseInt(values[0])][Integer.parseInt(values[1])] = Integer.parseInt(values[2]);
        }

        bufferedReader.close();
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        int length = loadVocab(fileName);
        loadCounts(fileName, length);
    }

    private boolean isInVocab(String sentence) {
        return findIndex(this.mVocabulary, sentence) != ELEMENT_NOT_FOUND;
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence.length() == 0) return true;

        String[] words = sentence.split(" ");
        if (words.length == 1) return isInVocab(sentence);
        for (int i = 0; i < words.length - 1; i++) {
            if (!isInVocab(words[i]) || !isInVocab(words[i+1])) return false;
            int current = findIndex(this.mVocabulary, words[i]);
            int next = findIndex(this.mVocabulary, words[i+1]);
            if (this.mBigramCounts[current][next] == 0) return false;
        }

        return true;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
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
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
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
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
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
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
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
