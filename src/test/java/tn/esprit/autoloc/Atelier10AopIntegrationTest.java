package tn.esprit.autoloc;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.aspect.ServiceLoggingAspect;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceRequestDTO;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(classes = AutoLocApplication.class)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:autoloc_aop_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false"
})
@Transactional
class Atelier10AopIntegrationTest {

    @Autowired
    private IAgenceService agenceService;

    private Logger aspectLogger;
    private ListAppender<ILoggingEvent> listAppender;

    @BeforeEach
    void attachLogAppender() {
        aspectLogger = (Logger) LoggerFactory.getLogger(ServiceLoggingAspect.class);
        listAppender = new ListAppender<>();
        listAppender.start();
        aspectLogger.addAppender(listAppender);
    }

    @AfterEach
    void detachLogAppender() {
        aspectLogger.detachAppender(listAppender);
        listAppender.stop();
    }

    @Test
    void advicesNominal_beforeAroundAfterReturningEtAfterSontExecutes() {
        agenceService.create(new AgenceRequestDTO("Agence AOP", "Tunis", "Rue du Lac", "71000010"));
        agenceService.findAll();

        List<String> messages = listAppender.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .toList();

        assertThat(messages).anyMatch(msg -> msg.contains("[AOP @Before]") && msg.contains("AgenceServiceImpl.findAll"));
        assertThat(messages).anyMatch(msg -> msg.contains("[AOP @AfterReturning]") && msg.contains("AgenceServiceImpl.findAll"));
        assertThat(messages).anyMatch(msg -> msg.contains("[AOP @After]") && msg.contains("AgenceServiceImpl.findAll"));
        assertThat(messages).anyMatch(msg -> msg.contains("[AOP @Around]") && msg.contains("AgenceServiceImpl.findAll") && msg.contains("ms"));
    }

    @Test
    void adviceException_afterThrowingEstExecuteLorsDuneErreurService() {
        assertThatThrownBy(() -> agenceService.findById(999_999L))
                .isInstanceOf(ResourceNotFoundException.class);

        List<String> messages = listAppender.list.stream()
                .map(ILoggingEvent::getFormattedMessage)
                .toList();

        assertThat(messages).anyMatch(msg -> msg.contains("[AOP @Before]") && msg.contains("AgenceServiceImpl.findById"));
        assertThat(messages).anyMatch(msg -> msg.contains("[AOP @AfterThrowing]") && msg.contains("ResourceNotFoundException"));
        assertThat(messages).anyMatch(msg -> msg.contains("[AOP @After]") && msg.contains("AgenceServiceImpl.findById"));
        assertThat(messages).anyMatch(msg -> msg.contains("[AOP @Around]") && msg.contains("AgenceServiceImpl.findById"));
    }
}
