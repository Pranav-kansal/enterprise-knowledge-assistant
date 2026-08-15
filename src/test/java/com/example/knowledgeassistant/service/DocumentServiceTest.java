package com.example.knowledgeassistant.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class DocumentServiceTest {

    @Test
    void shouldStoreProcessedDocumentChunks() throws Exception {

        VectorStore vectorStore = mock(VectorStore.class);

        DocumentService documentService =
                new DocumentService(vectorStore);

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        try (PDDocument pdf = new PDDocument()) {

            PDPage page = new PDPage();
            pdf.addPage(page);

            try (PDPageContentStream contentStream =
                         new PDPageContentStream(pdf, page)) {

                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                contentStream.newLineAtOffset(50, 700);
                contentStream.showText(
                        "This is a test document for the knowledge assistant."
                );
                contentStream.endText();
            }

            pdf.save(outputStream);
        }

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.pdf",
                "application/pdf",
                outputStream.toByteArray()
        );

        documentService.processDocument(file);

        verify(vectorStore, times(1))
                .add(anyList());
    }
}