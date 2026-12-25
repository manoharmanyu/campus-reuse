package com.campusreuse.model;

public final class Enums {
    private Enums() {}

    public enum Role {
        STUDENT, ADMIN
    }

    public enum AccountStatus {
        PENDING_VERIFICATION("Pending Verification"),
        VERIFIED("Verified Student"),
        REJECTED("Verification Rejected"),
        SUSPENDED("Suspended");

        private final String label;
        AccountStatus(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum VerificationStatus {
        PENDING("Pending Review"),
        APPROVED("Approved"),
        REJECTED("Rejected"),
        PURGED("Document Purged");

        private final String label;
        VerificationStatus(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum ListingType {
        SELL("For Sale"),
        RENT("For Rent"),
        GIVEAWAY("Free Giveaway");

        private final String label;
        ListingType(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum ProductCondition {
        BRAND_NEW("Brand New"),
        LIKE_NEW("Like New"),
        GOOD("Good"),
        FAIR("Fair"),
        USED("Used");

        private final String label;
        ProductCondition(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum ListingStatus {
        AVAILABLE("Available"),
        RESERVED("Reserved"),
        SOLD("Sold"),
        RENTED("Rented"),
        GIVEN_AWAY("Given Away"),
        UNAVAILABLE("Unavailable"),
        REMOVED("Removed");

        private final String label;
        ListingStatus(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum RentalDurationType {
        DAILY("Per Day"),
        WEEKLY("Per Week"),
        MONTHLY("Per Month"),
        CUSTOM("Custom Duration");

        private final String label;
        RentalDurationType(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum RentalRequestStatus {
        PENDING("Pending"),
        APPROVED("Approved"),
        ACTIVE("Active Rental"),
        COMPLETED("Completed"),
        REJECTED("Rejected"),
        CANCELLED("Cancelled");

        private final String label;
        RentalRequestStatus(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum TransactionRequestType {
        BUY("Purchase Request"),
        GIVEAWAY_CLAIM("Giveaway Claim");

        private final String label;
        TransactionRequestType(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum TransactionRequestStatus {
        PENDING("Pending"),
        ACCEPTED("Reserved / Accepted"),
        COMPLETED("Completed"),
        REJECTED("Rejected"),
        CANCELLED("Cancelled"),
        EXPIRED("Expired");

        private final String label;
        TransactionRequestStatus(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum TransactionStatus {
        RESERVED("Reserved"),
        ACTIVE("Active"),
        COMPLETED("Completed"),
        CANCELLED("Cancelled");

        private final String label;
        TransactionStatus(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum ReportStatus {
        OPEN("Open"),
        UNDER_REVIEW("Under Review"),
        RESOLVED("Resolved"),
        DISMISSED("Dismissed");

        private final String label;
        ReportStatus(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum ContactMethod {
        IN_APP("In-App Messaging Only"),
        EMAIL("College Email"),
        PHONE("Mobile Number");

        private final String label;
        ContactMethod(String label) { this.label = label; }
        public String getLabel() { return label; }
    }
}
