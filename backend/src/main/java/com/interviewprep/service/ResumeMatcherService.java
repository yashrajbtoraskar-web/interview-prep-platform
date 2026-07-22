package com.interviewprep.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Hand-written TF-IDF + cosine similarity engine — no external NLP/ML library.
 * This is the "you coded the algorithm yourself" piece for the resume story.
 *
 * Approach:
 *  1. Tokenize + lowercase + strip stopwords from resume and job description
 *  2. Build TF (term frequency) vectors for each document
 *  3. Build IDF using the 2-document corpus {resume, jobDescription}
 *  4. Multiply TF * IDF -> weighted vectors
 *  5. Cosine similarity between the two vectors -> match score (0-100)
 *  6. Missing keywords = high-IDF terms present in JD but absent (or rare) in resume
 */
@Service
public class ResumeMatcherService {

    private static final Set<String> STOPWORDS = Set.of(
            "a","an","the","and","or","but","if","then","of","to","in","on","for","with",
            "is","are","was","were","be","been","being","this","that","these","those","as",
            "it","its","at","by","from","we","you","your","our","will","have","has","had",
            "not","also","into","who","which","their","they","he","she","i","us"
    );

    private static final Pattern TOKEN_PATTERN = Pattern.compile("[a-zA-Z][a-zA-Z0-9+#.]{1,}");

    public static class MatchResult {
        public double matchScore;             // 0-100
        public List<String> missingKeywords;  // terms in JD, weak/absent in resume
        public List<String> matchedKeywords;  // strong overlap terms

        public MatchResult(double matchScore, List<String> missingKeywords, List<String> matchedKeywords) {
            this.matchScore = matchScore;
            this.missingKeywords = missingKeywords;
            this.matchedKeywords = matchedKeywords;
        }
    }

    public MatchResult match(String resumeText, String jobDescription) {
        List<String> resumeTokens = tokenize(resumeText);
        List<String> jdTokens = tokenize(jobDescription);

        Map<String, Double> resumeTf = termFrequency(resumeTokens);
        Map<String, Double> jdTf = termFrequency(jdTokens);

        // IDF over the 2-document corpus
        Set<String> vocabulary = new HashSet<>();
        vocabulary.addAll(resumeTf.keySet());
        vocabulary.addAll(jdTf.keySet());

        Map<String, Double> idf = new HashMap<>();
        for (String term : vocabulary) {
            int docsContaining = 0;
            if (resumeTf.containsKey(term)) docsContaining++;
            if (jdTf.containsKey(term)) docsContaining++;
            // +1 smoothing to avoid divide-by-zero / log(0)
            double val = Math.log((2.0 + 1) / (docsContaining + 1.0)) + 1.0;
            idf.put(term, val);
        }

        Map<String, Double> resumeVec = weightedVector(resumeTf, idf, vocabulary);
        Map<String, Double> jdVec = weightedVector(jdTf, idf, vocabulary);

        double score = cosineSimilarity(resumeVec, jdVec, vocabulary) * 100.0;
        score = Math.round(score * 10.0) / 10.0;

        // Missing keywords: terms with meaningful JD weight but near-zero resume weight
        List<String> missing = vocabulary.stream()
                .filter(t -> jdTf.containsKey(t))
                .filter(t -> !resumeTf.containsKey(t))
                .sorted((a, b) -> Double.compare(
                        jdVec.getOrDefault(b, 0.0), jdVec.getOrDefault(a, 0.0)))
                .limit(12)
                .collect(Collectors.toList());

        List<String> matched = vocabulary.stream()
                .filter(t -> jdTf.containsKey(t) && resumeTf.containsKey(t))
                .sorted((a, b) -> Double.compare(
                        jdVec.getOrDefault(b, 0.0), jdVec.getOrDefault(a, 0.0)))
                .limit(12)
                .collect(Collectors.toList());

        return new MatchResult(score, missing, matched);
    }

    private List<String> tokenize(String text) {
        if (text == null) return List.of();
        List<String> tokens = new ArrayList<>();
        var matcher = TOKEN_PATTERN.matcher(text.toLowerCase());
        while (matcher.find()) {
            String token = matcher.group();
            if (!STOPWORDS.contains(token) && token.length() > 1) {
                tokens.add(token);
            }
        }
        return tokens;
    }

    private Map<String, Double> termFrequency(List<String> tokens) {
        if (tokens.isEmpty()) return Map.of();
        Map<String, Double> counts = new HashMap<>();
        for (String t : tokens) counts.merge(t, 1.0, Double::sum);
        double total = tokens.size();
        Map<String, Double> tf = new HashMap<>();
        counts.forEach((term, count) -> tf.put(term, count / total));
        return tf;
    }

    private Map<String, Double> weightedVector(Map<String, Double> tf, Map<String, Double> idf, Set<String> vocab) {
        Map<String, Double> vec = new HashMap<>();
        for (String term : vocab) {
            double tfVal = tf.getOrDefault(term, 0.0);
            double idfVal = idf.getOrDefault(term, 0.0);
            vec.put(term, tfVal * idfVal);
        }
        return vec;
    }

    private double cosineSimilarity(Map<String, Double> a, Map<String, Double> b, Set<String> vocab) {
        double dot = 0.0, normA = 0.0, normB = 0.0;
        for (String term : vocab) {
            double av = a.getOrDefault(term, 0.0);
            double bv = b.getOrDefault(term, 0.0);
            dot += av * bv;
            normA += av * av;
            normB += bv * bv;
        }
        if (normA == 0 || normB == 0) return 0.0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
