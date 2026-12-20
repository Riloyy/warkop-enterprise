package com.warkop.security;

import com.warkop.entity.UserAccount;
import com.warkop.entity.enums.Role;
import com.warkop.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DefaultUserSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DefaultUserSeeder.class);

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedEnabled;
    private final String adminPassword;
    private final String kasirPassword;
    private final String dapurPassword;

    public DefaultUserSeeder(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            @Value("${warkop.security.seed-default-users:false}") boolean seedEnabled,
            @Value("${warkop.security.default-admin-password:}") String adminPassword,
            @Value("${warkop.security.default-kasir-password:}") String kasirPassword,
            @Value("${warkop.security.default-dapur-password:}") String dapurPassword) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedEnabled = seedEnabled;
        this.adminPassword = adminPassword;
        this.kasirPassword = kasirPassword;
        this.dapurPassword = dapurPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!seedEnabled || userAccountRepository.count() > 0) {
            return;
        }
        int created = 0;
        if (createUserIfPasswordProvided("admin", "Administrator Warkop", Role.ADMIN, adminPassword)) created++;
        if (createUserIfPasswordProvided("kasir", "Rina Kusuma (Kasir)", Role.KASIR, kasirPassword)) created++;
        if (createUserIfPasswordProvided("dapur", "Fajar Nugroho (Dapur)", Role.DAPUR, dapurPassword)) created++;

        if (created > 0) {
            log.info("Seeded {} initial RBAC user(s) from environment variables. Set WARKOP_SEED_USERS=false in production.", created);
        } else {
            log.warn("WARKOP_SEED_USERS=true tetapi WARKOP_DEV_*_PASSWORD belum diset; tidak ada akun awal yang dibuat.");
        }
    }

    private boolean createUserIfPasswordProvided(String username, String fullName, Role role, String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            return false;
        }
        UserAccount account = new UserAccount();
        account.setUsername(username);
        account.setFullName(fullName);
        account.setRole(role);
        account.setPasswordHash(passwordEncoder.encode(rawPassword));
        account.setActive(true);
        userAccountRepository.save(account);
        return true;
    }
}
