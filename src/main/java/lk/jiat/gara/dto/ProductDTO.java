package lk.jiat.gara.dto;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

public class ProductDTO implements Serializable {
    private int productId;
    private String title;
    private String description;

    // Relations (ID + name)
    private int categoryId;
    private String categoryName;

    private int conditionId;
    private String conditionName;

    private int karatId;
    private String karatValue;

    private int metalTypeId;
    private String metalTypeName;

    private int stoneTypeId;
    private String stoneTypeName;

    private int typeId;
    private String typeName;

    private double price;
    private int qty;
    private double weight;

    // Images
    private List<String> images;

    // Stock summary (optional)
    private Set<StockDTO> stocks;

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public int getConditionId() {
        return conditionId;
    }

    public void setConditionId(int conditionId) {
        this.conditionId = conditionId;
    }

    public String getConditionName() {
        return conditionName;
    }

    public void setConditionName(String conditionName) {
        this.conditionName = conditionName;
    }

    public int getKaratId() {
        return karatId;
    }

    public void setKaratId(int karatId) {
        this.karatId = karatId;
    }

    public String getKaratValue() {
        return karatValue;
    }

    public void setKaratValue(String karatValue) {
        this.karatValue = karatValue;
    }

    public int getMetalTypeId() {
        return metalTypeId;
    }

    public void setMetalTypeId(int metalTypeId) {
        this.metalTypeId = metalTypeId;
    }

    public String getMetalTypeName() {
        return metalTypeName;
    }

    public void setMetalTypeName(String metalTypeName) {
        this.metalTypeName = metalTypeName;
    }

    public int getStoneTypeId() {
        return stoneTypeId;
    }

    public void setStoneTypeId(int stoneTypeId) {
        this.stoneTypeId = stoneTypeId;
    }

    public String getStoneTypeName() {
        return stoneTypeName;
    }

    public void setStoneTypeName(String stoneTypeName) {
        this.stoneTypeName = stoneTypeName;
    }

    public int getTypeId() {
        return typeId;
    }

    public void setTypeId(int typeId) {
        this.typeId = typeId;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public Set<StockDTO> getStocks() {
        return stocks;
    }

    public void setStocks(Set<StockDTO> stocks) {
        this.stocks = stocks;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }
}
