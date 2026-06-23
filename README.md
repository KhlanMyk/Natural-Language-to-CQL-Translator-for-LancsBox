## Requirements

Java JDK 11
Maven
Ollama


## macOS
# Install Java and Maven
brew install --cask temurin@21
brew install maven

# Install Ollama
brew install ollama

# Download the LLM model
ollama pull llama3

## Linux
# Install Java and Maven
sudo apt update
sudo apt install openjdk-21-jdk maven

# Install Ollama
curl -fsSL [https://ollama.com/install.sh](https://ollama.com/install.sh) | sh

# Download the LLM model
ollama pull llama3