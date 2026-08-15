package com.example.knowledgeassistant.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DocumentService {

    private final VectorStore vectorStore;
    private static final Logger logger = LoggerFactory.getLogger(DocumentService.class);

    public DocumentService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void processDocument(MultipartFile file) {

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();

            String text = stripper.getText(document);

            TokenTextSplitter splitter = TokenTextSplitter.builder()
                    .withChunkSize(300)
                    .withMinChunkSizeChars(200)
                    .build();

            Document sourceDocument = new Document(text);

            List<Document> documents = splitter.apply(
                    List.of(sourceDocument)
            );

            String documentName = file.getOriginalFilename();

            for (Document doc : documents) {

                Map<String, Object> metadata = new HashMap<>();

                metadata.put("fileName", documentName);
                metadata.put("contentType", file.getContentType());

                doc.getMetadata().putAll(metadata);
            }

            vectorStore.add(documents);

            logger.info(
                    "Stored {} chunks in pgvector for file: {}",
                    documents.size(),
                    documentName
            );

        } catch (IOException e) {
            throw new RuntimeException("Failed to process PDF", e);
        }
    }
}