package com.lancsbox.translator.config;

// Application configuration constants
public class AppConfig {

    // Address of the local Ollama server (by default it runs on this port)
    public static final String OLLAMA_URL = "http://localhost:11434/api/generate";

    // Name of the model in Ollama
    public static final String MODEL_NAME = "llama3";

    // Request timeout 
    public static final int TIMEOUT_SECONDS = 60;
}
