package com.ktbg.health.model.dto;

import java.util.List;

public record MetricImportResult(int totalRows, int successCount, int failedCount,
                                 List<MetricImportIssue> issues) {
}
