package hr.tvz.java.entities;
/**
 * Implementacija PreferenceType za proizvode.
 */
public final class ProductPreference implements PreferenceType{
    private final Long productId;
    private final String productName;
    private final String category;

    public ProductPreference(Long productId, String productName, String category) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
    }

    @Override
    public String getTypeName() {
        return "PRODUCT";
    }

    @Override
    public Long getItemId() {
        return productId;
    }

    @Override
    public String getItemDescription() {
        return String.format("%s (Category: %s)", productName, category);
    }
}
