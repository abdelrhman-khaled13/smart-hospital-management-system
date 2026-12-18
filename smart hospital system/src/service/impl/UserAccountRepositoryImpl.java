package service.impl;

import common.StorageException;
import data.Entity;
import data.Store;
import data.UnitOfWork;
import domain.people.UserAccount;
import service.UserAccountRepository;

import java.util.ArrayList;
import java.util.List;

public final class UserAccountRepositoryImpl implements UserAccountRepository {
    private final Store users;
    private final UnitOfWork unitOfWork;

    public UserAccountRepositoryImpl(Store users, UnitOfWork unitOfWork) {
        if (users == null || unitOfWork == null) {
            throw new IllegalArgumentException("User storage and transaction manager are required.");
        }
        this.users = users;
        this.unitOfWork = unitOfWork;
    }

    @Override
    public List<UserAccount> findAll() {
        List<UserAccount> accounts = new ArrayList<>();
        for (Entity entity : users.findAll()) {
            accounts.add((UserAccount) entity);
        }
        return accounts;
    }

    @Override
    public void save(UserAccount account) throws StorageException {
        unitOfWork.execute(() -> users.save(account));
    }
}
