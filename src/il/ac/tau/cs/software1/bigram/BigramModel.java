package il.ac.tau.cs.software1.bigram;

import java.io.IOException;
import java.util.Locale;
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
        String [] temp_vocab = new String [MAX_VOCABULARY_SIZE];
        int count_legal = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while (count_legal < MAX_VOCABULARY_SIZE && (line = br.readLine()) != null) {
                if (line.trim().isEmpty()){ continue; }
                String [] curr_line = line.trim().split("\\s+");
                for (int i = 0; i < curr_line.length; i++){
                    if (count_legal == MAX_VOCABULARY_SIZE){ break; }
                    String curr_w = normalizeWord(curr_line[i]);
                    if (curr_w != null){
                        if (findIndex(temp_vocab, curr_w) == ELEMENT_NOT_FOUND){
                            temp_vocab[count_legal] = curr_w;
                            count_legal++;
                        }
                    }
                }

    }

}       String [] res_vocab = new String[count_legal];
        for (int i = 0; i < count_legal; i++){
            res_vocab[i] = temp_vocab[i];
        }
        return res_vocab;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int [][] count_array = new int[vocabulary.length][vocabulary.length];
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null){
                if (line.trim().isEmpty()){ continue; }
                String [] curr_line = line.trim().split("\\s+");
                for (int i = 0; i < curr_line.length - 1; i++){
                    String w1 = normalizeWord(curr_line[i]), w2 = normalizeWord(curr_line[i+1]);
                    if (w1 != null && w2 != null){
                        if (findIndex(vocabulary, w1) == ELEMENT_NOT_FOUND || findIndex(vocabulary, w2) == ELEMENT_NOT_FOUND){
                            continue;
                        }
                        count_array[findIndex(vocabulary, w1)][findIndex(vocabulary, w2)]++;
                    }

                }
            }
        }  
        return count_array;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName + VOC_FILE_SUFFIX))){
            bw.write(mVocabulary.length + " words");
            bw.newLine();
            for (int i = 0; i < mVocabulary.length; i++){
                bw.write(i + "," + mVocabulary[i]);
                bw.newLine();
            }
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName + COUNTS_FILE_SUFFIX))){
            for (int i = 0; i < mVocabulary.length; i++){
                for (int j =0; j < mBigramCounts.length; j++){
                    if (mBigramCounts[i][j] > 0) {
                        bw.write(i + "," + j + ":" + mBigramCounts[i][j]);
                        bw.newLine();
                    }
                }
            }
        }
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        try (BufferedReader br = new BufferedReader(new FileReader(fileName + VOC_FILE_SUFFIX))){
            String firstLine = br.readLine();
            String [] header = firstLine.trim().split("\\s+");
            int vSize = Integer.parseInt(header[0]);
            this.mVocabulary = new String[vSize];
            this.mBigramCounts = new int[vSize][vSize];
            String line;
            while ((line = br.readLine()) != null){
                String temp = line.trim();
                if (temp.isEmpty()){
                    continue;
                }
                String[] curr_line = temp.split(",");
                int ind = Integer.parseInt(curr_line[0]);
                this.mVocabulary[ind] = curr_line[1];
            }
        }
        try (BufferedReader br = new BufferedReader(new FileReader((fileName + COUNTS_FILE_SUFFIX)))){
            String line;
            while ((line = br.readLine()) != null){
                String temp = line.trim();
                if (temp.isEmpty()){
                    continue;
                }
                String[] curr_line = temp.split(":");
                int count = Integer.parseInt(curr_line[1]);
                String[] parts = curr_line[0].split(",");
                int i = Integer.parseInt(parts[0]);
                int j = Integer.parseInt(parts[1]);
                this.mBigramCounts[i][j] = count;
            }
        }
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        String temp = sentence.trim();
        if (temp.isEmpty()){ return true; }
        String [] parts = temp.split("\\s+");
        if (parts.length == 1){
            String w = normalizeWord(parts[0]);
            return w != null && findIndex(this.mVocabulary, w) != ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < parts.length - 1; i++){
            String curr_w = normalizeWord(parts[i]);
            if (curr_w == null || findIndex(this.mVocabulary, curr_w) == ELEMENT_NOT_FOUND) { return false;}
            else {
                String next_w = normalizeWord(parts[i+1]);
                if (next_w!= null && findIndex(this.mVocabulary, next_w) != ELEMENT_NOT_FOUND){
                    if (this.mBigramCounts[findIndex(this.mVocabulary, curr_w)][findIndex(this.mVocabulary, next_w)] < 1){ return false;}
                    else { continue;}
                }
                else { return false; }
            }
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
