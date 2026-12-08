package com.aixpertsoft.hogwarts.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A wizard's wand: an object attribute, stored as JSON in one column (jsonb). */
public record Wand(String wood, String core, BigDecimal lengthInches, LocalDate acquiredOn, Boolean broken) {
}
