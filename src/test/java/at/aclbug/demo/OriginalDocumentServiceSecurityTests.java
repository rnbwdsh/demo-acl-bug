package at.aclbug.demo;

import at.aclbug.demo.document.Document;
import at.aclbug.demo.document.DocumentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.acls.domain.DefaultPermissionFactory;
import org.springframework.security.acls.domain.ObjectIdentityImpl;
import org.springframework.security.acls.domain.PrincipalSid;
import org.springframework.security.acls.jdbc.JdbcMutableAclService;
import org.springframework.security.acls.model.MutableAcl;
import org.springframework.security.acls.model.NotFoundException;
import org.springframework.security.acls.model.ObjectIdentity;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.acls.model.Sid;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = "custom-strategy=0")
@Transactional
class OriginalDocumentServiceSecurityTests {
    private static final DefaultPermissionFactory dpf = new DefaultPermissionFactory();

    @Autowired
    JdbcMutableAclService aclService;

    @Autowired
    DocumentService documentService;

    public void grantPermission(Long documentId, String username, Permission permission) {
        ObjectIdentity oi = new ObjectIdentityImpl("Document", documentId);
        MutableAcl acl;
        try {
            acl = (MutableAcl) aclService.readAclById(oi);
        } catch (NotFoundException nfe) {
            acl = aclService.createAcl(oi);
        }
        Sid sid = new PrincipalSid(username);
        acl.insertAce(0, permission, sid, true);
        aclService.updateAcl(acl);
    }

    @Test
    @WithMockUser(username = "read", roles = "USER")
    void shouldAllowReadUserWhenHasReadPermission() {
        grantPermission(2L, "read", dpf.buildFromMask(1));
        Document document = documentService.getDocument(2L);
        assertThat(document.id()).isEqualTo(2L);
    }

    @Test
    @WithMockUser(username = "readwrite", roles = "USER")
    void shouldAllowReadwriteUserWhenHasWritePermission() {
        grantPermission(3L, "readwrite", dpf.buildFromMask(3));
        Document document = documentService.getDocument(3L);
        assertThat(document.id()).isEqualTo(3L);
    }

    @Test
    @WithMockUser(username = "read", roles = "USER")
    void shouldNotReadAndDeleteWithReadOnly() {
        grantPermission(4L, "read", dpf.buildFromMask(1));
        assertThatThrownBy(() -> documentService.getAndDeleteDocument(4L));
    }

    @Test
    @WithMockUser(username = "read", roles = "USER")
    void shouldReadOnAddedAcePermissions() {
        grantPermission(5L, "read", dpf.buildFromMask(1));
        grantPermission(5L, "read", dpf.buildFromMask(4));
        documentService.getAndDeleteDocument(4L);
    }
}