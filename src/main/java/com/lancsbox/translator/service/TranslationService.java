package com.lancsbox.translator.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.lancsbox.translator.config.AppConfig;
import com.lancsbox.translator.model.TranslationResult;
import okhttp3.*;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

// Send query to Ollama and get CQL in response
public class TranslationService {

    private final OkHttpClient httpClient;
    private final Gson gson;
    private final ValidationService validator;

    public TranslationService() {
        // HTTP with a long timeout
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(AppConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(AppConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build();

        this.gson = new Gson();
        this.validator = new ValidationService();
    }

    // Translates a natural language question into a CQL query.
    public TranslationResult translate(String userQuestion) throws IOException {
        String prompt = buildPrompt(userQuestion);
        String rawResponse = sendToOllama(prompt);
        return parseResponse(rawResponse);
    }

    // Builds the prompt for the model
    private String buildPrompt(String userQuestion) {
        return "You are a CQL (Corpus Query Language) expert for LancsBox X v6.0.0.\n"
             + "\n"
             + "Convert the user's question into a valid CQL query.\n"
             + "\n"
             + "CQL syntax reference:\n"
             + "- Word query: cup of tea\n"
             + "- Wildcard: big*, *tion, very *\n"
             + "- Smart query: NOUN, VERB, SPLIT_INFINITIVE, EMOTION\n"
             + "- Token query: [word=\"[aeiou].*\"] [hw=\"like\"] [pos=\"N.*\"]\n"
             + "- POS tags (CLAWS7): N.* = noun, V.* = verb, J.* = adjective, R.* = adverb\n"
             + "- Negation: [word!=\".*ing\"]\n"
             + "- Case-sensitive: [word==\"LaTeX\"]\n"
             + "- Multi-token: [pos=\"V.*\"] []{0,2} [pos=\"N.*\"]\n"
             + "- Quantifier: very{2} good\n"
             + "- Alternation: red | green | blue\n"
             + "- XML: <s/> {containing} yes\n"
             + "- Operators: {within} {!within} {containing} {!containing}\n"
             + "- Semantic tags (USAS): [sem=\"F1\"] = food\n"
             + "\n"
             + "IMPORTANT: Reply with EXACTLY these two lines, nothing else:\n"
             + "CQL: <the query>\n"
             + "EXPLANATION: <one sentence explanation in English>\n"
             + "\n"
             + "User question: " + userQuestion;
    }

    // Sends a POST request to Ollama
    private String sendToOllama(String prompt) throws IOException {
        JsonObject body = new JsonObject();
        body.addProperty("model", AppConfig.MODEL_NAME);
        body.addProperty("prompt", prompt);
        body.addProperty("stream", false); 

        RequestBody requestBody = RequestBody.create(
                gson.toJson(body),
                MediaType.get("application/json")
        );

        Request request = new Request.Builder()
                .url(AppConfig.OLLAMA_URL)
                .post(requestBody)
                .build();

        // Execute the request
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Ollama returned an error: HTTP " + response.code()
                        + "\nMake sure Ollama is running: ollama serve");
            }

            String responseBody = response.body().string();

            // Ollama returns JSON: { "response": "model text", ... }
            JsonObject json = gson.fromJson(responseBody, JsonObject.class);
            return json.get("response").getAsString();
        }
    }

    // Parses the models response into CQL and explanation
    private TranslationResult parseResponse(String rawResponse) {
        String cql = null;
        String explanation = null;

        // Look for lines "CQL: ..." and "EXPLANATION: ..."
        for (String line : rawResponse.split("\n")) {
            String trimmed = line.trim();

            if (trimmed.startsWith("CQL:") && cql == null) {
                cql = trimmed.substring(4).trim();
            } else if (trimmed.startsWith("EXPLANATION:") && explanation == null) {
                explanation = trimmed.substring(12).trim();
            }
        }

        // If the model did not respond in the expected format
        if (cql == null || cql.isEmpty()) {
            return new TranslationResult(
                    "",
                    "The model did not return CQL. Try rephrasing the question",
                    false
            );
        }

        if (explanation == null) {
            explanation = "Explanation not received.";
        }

        // Check the validity of the CQL
        boolean valid = validator.isValid(cql);

        return new TranslationResult(cql, explanation, valid);
    }
}
