package at.aclbug.demo.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.acls.domain.ConsoleAuditLogger;
import org.springframework.security.acls.domain.DefaultPermissionGrantingStrategy;
import org.springframework.security.acls.model.AccessControlEntry;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.acls.model.PermissionGrantingStrategy;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableMethodSecurity

public class AclConfigPermissionGrantingStrategy {
    @Bean
    @ConditionalOnProperty(name = "strategy", havingValue = "0", matchIfMissing = true)
    PermissionGrantingStrategy permissionGrantingStrategy0() {
        return new DefaultPermissionGrantingStrategy(new ConsoleAuditLogger());
    }

    @Bean
    @ConditionalOnProperty(name = "strategy", havingValue = "1")
    PermissionGrantingStrategy permissionGrantingStrategy1() {
        return new DefaultPermissionGrantingStrategy(new ConsoleAuditLogger()) {
            @Override
            protected boolean isGranted(AccessControlEntry ace, Permission p) {
                return (ace.getPermission().getMask() & p.getMask()) != 0;
            }
        };
    }

    @Bean
    @ConditionalOnProperty(name = "strategy", havingValue = "2")
    PermissionGrantingStrategy permissionGrantingStrategy2() {
        return new DefaultPermissionGrantingStrategy(new ConsoleAuditLogger()) {
            @Override
            protected boolean isGranted(AccessControlEntry ace, Permission p) {
                return (ace.getPermission().getMask() & p.getMask()) == p.getMask();
            }
        };
    }

}
