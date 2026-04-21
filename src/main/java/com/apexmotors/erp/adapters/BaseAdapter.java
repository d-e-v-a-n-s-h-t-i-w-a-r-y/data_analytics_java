package com.apexmotors.erp.adapters;

import java.util.List;
import com.apexmotors.erp.models.InternalRecord;

public abstract class BaseAdapter {
    protected String dataSource;

    public BaseAdapter(String dataSource) {
        this.dataSource = dataSource;
    }

    public abstract List<InternalRecord> fetch();

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "(source='" + dataSource + "')";
    }
}
