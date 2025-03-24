# CapNetwork

A Java application for career networking and job search assistance with AI-powered features.

## Setup

1. Clone the repository
```bash
git clone https://github.com/tylerhughes/CapNetwork.git
cd CapNetwork
```

2. Set up API keys
   - Copy `OpenRouterAPI.example.txt` to `OpenRouterAPI.txt`
   - Copy `GoogleSearchAPI.example.txt` to `GoogleSearchAPI.txt`
   - Replace the placeholder values with your actual API keys

```bash
cp OpenRouterAPI.example.txt OpenRouterAPI.txt
cp GoogleSearchAPI.example.txt GoogleSearchAPI.txt
```

3. Edit the API key files:
   - In `OpenRouterAPI.txt`, replace `your_openrouter_api_key_here` with your OpenRouter API key
   - In `GoogleSearchAPI.txt`, replace both placeholder values with your Google Search API credentials

4. Build and run
```bash
mvn clean install
mvn exec:java -Dexec.mainClass="com.capnetwork.CapNetworkGUI"
```

## Features

- AI-powered Q&A assistant for career advice
- Resume analysis and parsing
- Job search integration with Google Search API
- Modern JavaFX user interface

## Development

- Built with Java and JavaFX
- Uses Maven for dependency management
- Integrates with OpenRouter AI and Google Search APIs

## Security Note

The `.gitignore` file is configured to exclude all API key files and personal information. Never commit your actual API keys or sensitive data to the repository. 