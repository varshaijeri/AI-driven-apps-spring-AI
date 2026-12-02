package com.varsha.demo.structure;

import java.util.List;

public record CourseSummary(
        String title,
        String level,
        List<String> objectives,
        int estimatedHrs) {
}
