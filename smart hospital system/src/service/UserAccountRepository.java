package service;

import common.StorageException;
import domain.people.UserAccount;

import java.util.List;

public interface UserAccountRepository {
    List<UserAccount> findAll();

    void save(UserAccount account) throws StorageException;
}
