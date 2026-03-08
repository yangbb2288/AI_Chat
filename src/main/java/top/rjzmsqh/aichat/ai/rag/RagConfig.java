package top.rjzmsqh.aichat.ai.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallzhv15q.BgeSmallZhV15QuantizedEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@Slf4j
public class RagConfig {

    private final EmbeddingModel embeddingModel=new BgeSmallZhV15QuantizedEmbeddingModel();//ollama自带文件转化向量模型

    @Autowired
    private EmbeddingStore<TextSegment> embeddingStore;

    @Bean
    public ContentRetriever contentRetriever() {
        try{
            // 加载文件
            List<Document> documents=FileSystemDocumentLoader.loadDocuments("src/main/resources/sakura");

            //按照段落进行分段
            DocumentByParagraphSplitter documentSplitter = new DocumentByParagraphSplitter(1000,200);

            //加载向量数据库
            EmbeddingStoreIngestor ingestor=EmbeddingStoreIngestor.builder()
                    .documentSplitter(documentSplitter)
                    // 将段落中的文件名作为元数据
                    .textSegmentTransformer(textSegment->
                            TextSegment.from(textSegment.metadata().getString("file_name")
                                    +"\n"+textSegment.text(),textSegment.metadata()))
                    // 将段落中的内容作为向量
                    .embeddingStore(embeddingStore)
                    .embeddingModel(embeddingModel)
                    .build();

            ingestor.ingest(documents);

            //最多返回5个结果
            //最小分数0.75
            return EmbeddingStoreContentRetriever.builder()
                    .embeddingStore(embeddingStore)
                    .embeddingModel(embeddingModel)
                    .maxResults(5)//最多返回5个结果
                    .minScore(0.75)//最小分数0.75
                    .build();
        }catch (Exception e){
            log.error("RagConfig error:{}",e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
