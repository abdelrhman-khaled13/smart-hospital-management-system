package data.codecs;

import data.Entity;
import domain.scheduling.Department;
import java.util.Arrays;
import java.util.List;

public final class DepartmentCodec implements RowCodec {
    private static final List<String> HEADER = Arrays.asList("id", "name", "description", "active");
    @Override public List<String> header() { return HEADER; }
    @Override public String[] toRow(Entity entity) {
        Department d = (Department) entity;
        return new String[]{d.getId(), d.getName(), d.getDescription(), RowCodec.write(d.isActive())};
    }
    @Override public Entity fromRow(String[] row) {
        RowCodec.requireColumns(row, HEADER.size());
        Department d = new Department();
        d.setId(RowCodec.text(row, 0)); d.setName(RowCodec.text(row, 1));
        d.setDescription(RowCodec.text(row, 2)); d.setActive(RowCodec.bool(row, 3));
        return d;
    }
}
