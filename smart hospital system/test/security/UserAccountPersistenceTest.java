package security;

import data.Store;
import data.UnitOfWork;
import data.codecs.UserAccountCodec;
import domain.people.UserAccount;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.impl.UserAccountRepositoryImpl;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserAccountPersistenceTest {
    @TempDir
    Path tempDir;

    @Test
    void persistsHashedPasswordsAndReloadsRolePermissions() throws Exception {
        Path usersFile = tempDir.resolve("users.csv");
        Path backupFile = tempDir.resolve("backup/users.csv.bak");
        Store store = new Store("users", usersFile, backupFile, new UserAccountCodec());
        AuthorizationGuard guard = new AuthorizationGuard();
        AuthService auth = new AuthService(guard, new UserAccountRepositoryImpl(store, new UnitOfWork(store)));

        assertTrue(auth.bootstrapFirstAccount(
                new UserAccount("USR-ADMIN", "admin", "Administrator", "", Role.ADMINISTRATOR),
                "admin-password").isSuccess());
        assertTrue(auth.login("admin", "admin-password").isSuccess());
        assertTrue(auth.registerAccount(
                new UserAccount("USR-DOCTOR", "doctor", "Doctor", "", Role.DOCTOR),
                "doctor-password").isSuccess());

        String csv = Files.readString(usersFile);
        assertTrue(csv.contains("PBKDF2_SHA256$"));
        assertFalse(csv.contains("admin-password"));
        assertFalse(csv.contains("doctor-password"));

        Store reloadedStore = new Store("users", usersFile, backupFile, new UserAccountCodec());
        AuthorizationGuard reloadedGuard = new AuthorizationGuard();
        AuthService reloadedAuth = new AuthService(reloadedGuard,
                new UserAccountRepositoryImpl(reloadedStore, new UnitOfWork(reloadedStore)));
        assertTrue(reloadedAuth.login("doctor", "doctor-password").isSuccess());
        assertTrue(reloadedGuard.allows(Permission.PATIENT_REGISTER));
        assertTrue(reloadedGuard.allows(Permission.CONSULTATION_RECORD));
        assertFalse(reloadedGuard.allows(Permission.USER_MANAGE));
    }

    @Test
    void administratorHasEveryPermission() {
        for (Permission permission : Permission.values()) {
            assertTrue(Role.ADMINISTRATOR.can(permission), permission.name());
        }
    }
}
