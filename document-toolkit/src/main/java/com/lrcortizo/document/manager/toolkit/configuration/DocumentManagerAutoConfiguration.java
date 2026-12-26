package com.lrcortizo.document.manager.toolkit.configuration;

import com.lrcortizo.document.manager.toolkit.service.DocumentManagerService;
import com.lrcortizo.document.manager.toolkit.service.processor.DocumentProcessorResolver;
import com.lrcortizo.document.manager.toolkit.service.processor.DocumentProcessorService;
import com.lrcortizo.document.manager.toolkit.service.processor.pdf.PdfProcessorService;
import com.lrcortizo.document.manager.toolkit.service.processor.pdf.PdfReductionService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import java.util.List;

@AutoConfiguration
public class DocumentManagerAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public PdfReductionService pdfReductionService() {
        return new PdfReductionService();
    }

    @Bean
    @ConditionalOnMissingBean
    public PdfProcessorService pdfProcessorService(final PdfReductionService pdfReductionService) {
        return new PdfProcessorService(pdfReductionService);
    }

    @Bean
    @ConditionalOnMissingBean
    public DocumentProcessorResolver documentProcessorResolver(final List<DocumentProcessorService> processors) {
        return new DocumentProcessorResolver(processors);
    }

    @Bean
    @ConditionalOnMissingBean
    public DocumentManagerService documentManagerService(final DocumentProcessorResolver documentProcessorResolver) {
        return new DocumentManagerService(documentProcessorResolver);
    }
}
