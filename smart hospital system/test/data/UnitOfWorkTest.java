package data;

import common.StorageException;
import data.codecs.UserAccountCodec;
import domain.people.UserAccount;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import security.Role;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UnitOfWorkTest {
    @TempDir
    Path tempDir;

    @Test
    void restoresMemoryAndSkipsPersistenceWhenWorkFails() {
        Path usersFile = tempDir.resolve("users.csv");
        Store store = new Store("users", usersFile, tempDir.resolve("backup/users.csv.bak"),
                new UserAccountCodec());
        UnitOfWork unitOfWork = new UnitOfWork(store);

        assertThrows(StorageException.class, () -> unitOfWork.execute(() -> {
            store.save(new UserAccount("USR-1", "admin", "Administrator", "", Role.ADMINISTRATOR));
            throw new StorageException("simulated failure");
        }));

        assertEquals(0, store.count());
        assertFalse(Files.exists(usersFile));
    }
}
