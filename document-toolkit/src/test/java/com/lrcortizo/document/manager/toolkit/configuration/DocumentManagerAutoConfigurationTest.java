package com.lrcortizo.document.manager.toolkit.configuration;

import com.lrcortizo.document.manager.toolkit.service.DocumentManagerService;
import com.lrcortizo.document.manager.toolkit.service.processor.pdf.PdfReductionService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class DocumentManagerAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(DocumentManagerAutoConfiguration.class));

    @Test
    void should_be_registered_as_autoConfiguration() {
        assertThat(ImportCandidates.load(AutoConfiguration.class, this.getClass().getClassLoader()))
                .contains(DocumentManagerAutoConfiguration.class.getName());
    }

    @Test
    void should_create_documentManagerService() {
        this.contextRunner.run(context -> assertThat(context).hasSingleBean(DocumentManagerService.class));
    }

    @Test
    void given_custom_bean_should_not_create_default_one() {
        final PdfReductionService customService = mock(PdfReductionService.class);

        this.contextRunner
                .withBean(PdfReductionService.class, () -> customService)
                .run(context -> assertThat(context.getBean(PdfReductionService.class)).isSameAs(customService));
    }
}
