package com.drivelogix.model;

/**
 * Rental duration tiers. Mathematical concept: discount applied as multiplier
 * (1 - discountRate). Sub-7-day rentals pay full price; longer rentals get a
 * tiered discount.
 */
public enum RentalTier {
    SHORT_TERM("Short term (< 7 days)", 0.0),
    LONG_TERM_WEEKLY("Weekly (7-29 days)", 0.10),
    LONG_TERM_30_PLUS("Monthly (30+ days)", 0.20);

    private final String label;
    private final double discountRate;

    RentalTier(String label, double discountRate) {
        this.label = label;
        this.discountRate = discountRate;
    }

    public String getLabel() {
        return label;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    /** Conditional logic mapping a day count to a tier. */
    public static RentalTier forDays(long days) {
        if (days < 7) {
            return SHORT_TERM;
        } else if (days < 30) {
            return LONG_TERM_WEEKLY;
        } else {
            return LONG_TERM_30_PLUS;
        }
    }
}
