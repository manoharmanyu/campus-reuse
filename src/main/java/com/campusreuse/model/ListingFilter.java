package com.campusreuse.model;

import java.math.BigDecimal;

/**
 * Filter parameters for Marketplace search & discovery.
 */
public class ListingFilter {
    private String query;
    private Integer categoryId;
    private Enums.ListingType listingType;
    private Enums.ProductCondition condition;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String collegeName;
    private String campus;
    private String sortBy = "newest"; // newest, price_asc, price_desc
    private boolean includeUnavailable = false;
    private int limit = 24;
    private int offset = 0;

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public Enums.ListingType getListingType() { return listingType; }
    public void setListingType(Enums.ListingType listingType) { this.listingType = listingType; }
    public Enums.ProductCondition getCondition() { return condition; }
    public void setCondition(Enums.ProductCondition condition) { this.condition = condition; }
    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }
    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }
    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }
    public boolean isIncludeUnavailable() { return includeUnavailable; }
    public void setIncludeUnavailable(boolean includeUnavailable) { this.includeUnavailable = includeUnavailable; }
    public int getLimit() { return limit; }
    public void setLimit(int limit) { this.limit = limit; }
    public int getOffset() { return offset; }
    public void setOffset(int offset) { this.offset = offset; }
}
