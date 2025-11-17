package at.aclbug.demo;

import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "strategy=1")
class SuggestedTests extends OriginalDocumentServiceSecurityTests {
}