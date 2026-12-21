package org.sku.jdbc;

import java.util.List;

public record SkuResponse(boolean ok, int rowsAffected, String message, List<SkuRow> rows) {}
