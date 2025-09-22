# RAG Document Summarizer

A simple web application that uses Retrieval-Augmented Generation (RAG) to summarize multiple documents.

## Features

- Upload multiple documents (PDF or text files)
- Automatic text extraction and chunking
- Vectorization using OpenAI embeddings
- FAISS for efficient similarity search
- Overall summary generation using GPT

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- OpenAI API key

## Setup

1. Clone or download the project.

2. Set your OpenAI API key as an environment variable:
   ```bash
   export OPENAI_API_KEY=your_api_key_here
   ```

3. Build the project:
   ```bash
   mvn clean install
   ```

4. Run the application:
   ```bash
   mvn spring-boot:run
   ```

5. Open your browser and go to `http://localhost:8080`

## Usage

1. On the upload page, drag and drop or select multiple document files.
2. Click "Summarize Documents".
3. View the generated overall summary.

## Architecture

- **Backend**: Spring Boot with LangChain4j for RAG implementation.
- **Frontend**: Thymeleaf templates with basic HTML/CSS/JS.
- **Vector Store**: FAISS for embedding storage and retrieval.
- **LLM**: OpenAI GPT-3.5-turbo for summary generation.

## Limitations

- Requires OpenAI API access and credits.
- Currently supports PDF and plain text files.
- Summaries are generated in-memory; no persistence.

## Future Improvements

- Support for more file formats (DOCX, etc.)
- Persistent vector storage
- User authentication
- Customizable summary parameters
