package at.aclbug.demo.document;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class DocumentService {
    @PreAuthorize("hasPermission(#id, 'Document', 1)")
    public Document getDocument(Long id) {
        return new Document(id, "content");
    }

    @PreAuthorize("hasPermission(#id, 'Document', 5)")
    public Document getAndDeleteDocument(Long id) {
        return new Document(id, "content");
    }
}
