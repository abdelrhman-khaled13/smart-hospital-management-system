package data.codecs;

import data.Entity;
import domain.people.UserAccount;
import security.Permission;
import security.Role;

import java.util.ArrayList;
import java.util.List;

public final class UserAccountCodec implements RowCodec {
    @Override
    public List<String> header() {
        return List.of("id", "username", "display_name", "phone", "role",
                "active", "password_hash", "permissions");
    }

    @Override
    public String[] toRow(Entity entity) {
        if (!(entity instanceof UserAccount)) {
            throw new IllegalArgumentException("UserAccountCodec can only encode user accounts.");
        }
        UserAccount account = (UserAccount) entity;
        Permission[] assigned = account.getPermissions();
        String[] permissions = new String[assigned.length];
        for (int i = 0; i < assigned.length; i++) {
            permissions[i] = assigned[i].name();
        }
        return new String[]{
                account.getId(),
                account.getUsername(),
                account.getDisplayName(),
                account.getPhone(),
                account.getRole().name(),
                RowCodec.write(account.isActive()),
                account.getPasswordHash(),
                String.join("|", permissions)
        };
    }

    @Override
    public Entity fromRow(String[] row) {
        RowCodec.requireColumns(row, 8);
        Role role = Role.valueOf(RowCodec.text(row, 4));
        UserAccount account = new UserAccount(
                RowCodec.text(row, 0),
                RowCodec.text(row, 1),
                RowCodec.text(row, 2),
                RowCodec.text(row, 3),
                role);
        account.setActive(RowCodec.bool(row, 5));
        account.setPasswordHash(RowCodec.text(row, 6));

        String savedPermissions = RowCodec.text(row, 7);
        if (savedPermissions.isBlank()) {
            account.setPermissions(role.permissions());
        } else {
            String[] names = savedPermissions.split("\\|", -1);
            List<Permission> permissions = new ArrayList<>(names.length);
            for (String name : names) {
                permissions.add(Permission.valueOf(name));
            }
            account.setPermissions(permissions.toArray(new Permission[0]));
        }
        return account;
    }
}
