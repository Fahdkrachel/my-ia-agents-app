package com.krachel.fahd.transactionservice.config;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.Tokenizer;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
public class IaConfig {
    @Bean
    ChatMemoryProvider chatMemoryProvider(Tokenizer tokenizer) {
        return chatId -> MessageWindowChatMemory
                .withMaxMessages(10);
    }
    @Bean
    EmbeddingModel embeddingModel() {
        return new AllMiniLmL6V2EmbeddingModel();
    }
    @Bean
    EmbeddingStore<TextSegment> embeddingStore(EmbeddingModel embeddingModel){
        return new InMemoryEmbeddingStore<>();
    }
    @Bean
    ApplicationRunner loadDocumentToVectorStore(

            EmbeddingModel embeddingModel,
            EmbeddingStore<TextSegment> embeddingStore,
            Tokenizer tokenizer,
            @Value("classpath:/docs/Knowledge_Base.pdf") Resource pdfResource){
        return args -> {
            // lire le pdf mais comme .txt car il ne contient pas parseur PDF
            var doc = FileSystemDocumentLoader.loadDocument(pdfResource.getFile().toPath());

            var ingestor = EmbeddingStoreIngestor.builder()
                    .documentSplitter(DocumentSplitters.recursive(1000,100, tokenizer))
                    .embeddingModel(embeddingModel)
                    .embeddingStore(embeddingStore)
                    .build();
            // declaration du parseur PDF de LangChain4j. Il s'appuie sur la bibliothèque Apache PDFBox
            DocumentParser parser = new ApachePdfBoxDocumentParser();
            Document document = parser.parse(pdfResource.getInputStream());

            ingestor.ingest(document);

        };


    }

    @Bean
    ContentRetriever contentRetriever(
            EmbeddingModel embeddingModel, // Modèle qui transforme la question de l'utilisateur en embedding
            EmbeddingStore<TextSegment> embeddingStore) { // Vector Store contenant les embeddings des chunks

        return EmbeddingStoreContentRetriever.builder() // Crée un Retriever pour rechercher les chunks pertinents
                .embeddingModel(embeddingModel) // Définit le modèle utilisé pour vectoriser la question
                .embeddingStore(embeddingStore) // Définit le Vector Store dans lequel effectuer la recherche
                .maxResults(2) // Retourne au maximum les 2 chunks les plus pertinents
                .minScore(0.6) // Ignore les chunks dont le score de similarité est inférieur à 0.6
                .build(); // Construit et retourne le Retriever configuré
    }


}
