package at.aclbug.demo;

import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "custom-strategy=2")
class CorrectTests extends OriginalDocumentServiceSecurityTests {
}