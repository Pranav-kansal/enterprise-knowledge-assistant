package com.example.knowledgeassistant.service;

import org.apache.pdfbox.Loader;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.ai.vectorstore.VectorStore;
import java.io.IOException;
import org.springframework.ai.document.Document;
import java.util.*;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;

@Service
public class DocumentService {
	private final VectorStore vectorStore;

	public DocumentService(VectorStore vectorStore) {
	    this.vectorStore = vectorStore;
	}

    public void processDocument(MultipartFile file) {

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();

            String text = stripper.getText(document);

            System.out.println("========== Extracted Text ==========");
            TokenTextSplitter splitter = TokenTextSplitter.builder()
                    .withChunkSize(300)
                    .withMinChunkSizeChars(200)
                    .build();

            List<Document> documents = splitter.apply(
                    List.of(new Document(text))
            );

            for (Document doc : documents) {
                System.out.println("========== CHUNK ==========");
                System.out.println(doc.getText());
            }

            vectorStore.add(documents);

            System.out.println("Stored " + documents.size() + " chunks in pgvector.");
            vectorStore.add(documents);

            System.out.println("Stored " + documents.size() + " chunks in pgvector.");
            System.out.println("====================================");

        } catch (IOException e) {
            throw new RuntimeException("Failed to process PDF", e);
        }

    }
}