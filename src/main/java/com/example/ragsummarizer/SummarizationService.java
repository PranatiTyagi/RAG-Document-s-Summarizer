package com.example.ragsummarizer;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.faiss.FaissEmbeddingStore;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SummarizationService {

    private final OpenAiEmbeddingModel embeddingModel;
    private final OpenAiChatModel chatModel;

    public SummarizationService() {
        this.embeddingModel = OpenAiEmbeddingModel.builder()
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .modelName("text-embedding-ada-002")
                .build();
        this.chatModel = OpenAiChatModel.builder()
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .modelName("gpt-3.5-turbo")
                .build();
    }

    public String summarizeDocuments(List<MultipartFile> files) throws IOException {
        // Save files temporarily
        List<Path> tempFiles = files.stream().map(this::saveTempFile).collect(Collectors.toList());

        // Load documents
        List<Document> documents = tempFiles.stream()
                .map(path -> FileSystemDocumentLoader.loadDocument(path, new TextDocumentParser()))
                .collect(Collectors.toList());

        // Split documents
        List<TextSegment> segments = DocumentSplitters.recursive(1000, 200)
                .splitAll(documents);

        // Create embeddings and store
        EmbeddingStore<TextSegment> embeddingStore = FaissEmbeddingStore.builder()
                .dimension(1536) // for ada-002
                .build();
        embeddingStore.addAll(embeddingModel.embedAll(segments).content(), segments);

        // Create retriever
        ContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(10) // retrieve top 10
                .build();

        // Retrieve relevant content
        String query = "Provide an overall summary of the documents.";
        List<dev.langchain4j.rag.content.Content> contents = contentRetriever.retrieve(query);

        // Concatenate retrieved text
        String context = contents.stream()
                .map(content -> content.textSegment().text())
                .collect(Collectors.joining("\n"));

        // Generate summary
        String prompt = "Summarize the following text in a concise manner:\n" + context;
        return chatModel.generate(prompt);
    }

    private Path saveTempFile(MultipartFile file) {
        try {
            Path tempFile = Files.createTempFile("doc", file.getOriginalFilename());
            Files.write(tempFile, file.getBytes());
            return tempFile;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
